package com.aibuddy.live

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.*
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Hardened Gemini Live WebSocket client with:
 * - Monotonic connection-generation guards so stale socket callbacks never collide with active calls
 * - explicitNulls = false JSON encoding (strict BidiGenerateContent schema compliance)
 * - Low-latency server VAD (silenceDurationMs = 450) + sliding-window context compression
 * - Proactive GoAway handling + exponential-backoff sessionResumption reconnect
 * - Send-queue backpressure guard so temporary 4G/5G stalls never pile up delayed audio
 */
@OptIn(ExperimentalSerializationApi::class)
class GeminiLiveClient(
    private val scope: CoroutineScope,
    private val onAudioReceived: (ByteArray) -> Unit,
    private val onInterrupted: () -> Unit
) {
    companion object {
        private const val TAG = "GeminiLive"
        private const val MAX_RECONNECT_ATTEMPTS = 5
        private const val MAX_WS_QUEUE_BYTES = 262_144L // 256 KB audio backpressure cap
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    @Volatile
    private var webSocket: WebSocket? = null
    private val activeGeneration = AtomicLong(0L)
    private val isConnected = AtomicBoolean(false)
    private val isConnectingOrConnected = AtomicBoolean(false)
    private val isReadyForAudio = AtomicBoolean(false)
    private val isManualDisconnect = AtomicBoolean(false)
    private val pendingGoAwayReconnect = AtomicBoolean(false)

    private var resumptionHandle: String? = null
    private var reconnectAttempts = 0
    private var reconnectJob: Job? = null
    private var currentApiKey: String = ""
    private var currentVoiceName: String = "Puck"
    private var currentSystemInstruction: String = com.aibuddy.data.prompt.BuddyPrompts.MASTER_LIVE_SYSTEM_INSTRUCTION
    private var currentGreetingPrompt: String? = null

    private val _sessionState = MutableStateFlow(AudioSessionState.IDLE)
    val sessionState: StateFlow<AudioSessionState> = _sessionState.asStateFlow()

    private val _metrics = MutableStateFlow(LiveSessionMetrics())
    val metrics: StateFlow<LiveSessionMetrics> = _metrics.asStateFlow()

    private val _transcripts = MutableStateFlow<List<LiveTranscriptEntry>>(emptyList())
    val transcripts: StateFlow<List<LiveTranscriptEntry>> = _transcripts.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var connectionStartTime = 0L
    private var lastUserTurnEndTimestamp = 0L
    private var isAwaitingFirstAudio = false

    // Sequential FIFO message pipeline bound to the active generation
    private var messageProcessingJob: Job? = null
    private var incomingMessageChannel = Channel<String>(Channel.UNLIMITED)

    private var isBuddyTurnActive = false
    private var isUserTurnActive = false

    fun isReady(): Boolean = isConnected.get() && isReadyForAudio.get()

    fun connect(
        apiKey: String,
        voiceName: String = "Puck",
        systemInstruction: String = com.aibuddy.data.prompt.BuddyPrompts.MASTER_LIVE_SYSTEM_INSTRUCTION,
        initialGreetingPrompt: String? = null
    ) {
        // Cancel any lingering reconnect or previous socket cleanly before opening a new session
        reconnectJob?.cancel()
        reconnectJob = null
        closeSocketQuietly()

        currentApiKey = apiKey.trim()
        currentVoiceName = voiceName
        currentSystemInstruction = systemInstruction
        currentGreetingPrompt = initialGreetingPrompt
        resumptionHandle = null
        pendingGoAwayReconnect.set(false)
        isManualDisconnect.set(false)
        reconnectAttempts = 0
        isConnected.set(false)
        isConnectingOrConnected.set(false)
        isReadyForAudio.set(false)

        connectInternal(currentApiKey, voiceName, isReconnect = false)
    }

    private fun closeSocketQuietly() {
        val old = webSocket
        webSocket = null
        if (old != null) {
            try {
                old.close(1000, "Replacing socket")
            } catch (_: Throwable) {
                try {
                    old.cancel()
                } catch (_: Throwable) {}
            }
        }
    }

    private fun connectInternal(apiKey: String, voiceName: String, isReconnect: Boolean) {
        if (apiKey.isBlank()) {
            _sessionState.value = AudioSessionState.ERROR
            _errorMessage.value = "Gemini API Key belum diatur. Tambahkan kunci Anda di Pengaturan."
            Log.e(TAG, "API Key is empty!")
            return
        }

        if (!isConnectingOrConnected.compareAndSet(false, true)) {
            Log.w(TAG, "connectInternal() ignored: already connecting or connected")
            return
        }

        val myGen = activeGeneration.incrementAndGet()
        _sessionState.value = if (isReconnect) AudioSessionState.RECONNECTING else AudioSessionState.CONNECTING
        if (!isReconnect) {
            _errorMessage.value = null
            _transcripts.value = emptyList()
        }
        isReadyForAudio.set(false)
        pendingGoAwayReconnect.set(false)
        connectionStartTime = System.currentTimeMillis()

        // Initialize fresh FIFO reader for this generation
        messageProcessingJob?.cancel()
        incomingMessageChannel = Channel(Channel.UNLIMITED)
        val genChannel = incomingMessageChannel
        isBuddyTurnActive = false
        isUserTurnActive = false

        messageProcessingJob = scope.launch(Dispatchers.Default) {
            for (text in genChannel) {
                if (!isActive || myGen != activeGeneration.get()) break
                handleServerMessage(text, isReconnect, myGen)
            }
        }

        val url = "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key=$apiKey"
        Log.d(TAG, "Opening WebSocket gen=$myGen (voice=$voiceName, isReconnect=$isReconnect)")
        val request = Request.Builder().url(url).build()

        val wsRef = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                if (myGen != activeGeneration.get()) {
                    ws.close(1000, "Stale generation")
                    return
                }
                isConnected.set(true)
                val connectDuration = System.currentTimeMillis() - connectionStartTime
                _metrics.value = _metrics.value.copy(connectionLatencyMs = connectDuration)
                Log.d(TAG, "WebSocket gen=$myGen opened in ${connectDuration}ms (voice=$voiceName)")

                val setupMessage = LiveClientSetup(
                    setup = LiveSetupConfig(
                        model = "models/gemini-3.8-live",
                        generationConfig = LiveGenerationConfig(
                            responseModalities = listOf("AUDIO"),
                            speechConfig = LiveSpeechConfig(
                                voiceConfig = LiveVoiceConfig(
                                    prebuiltVoiceConfig = LivePrebuiltVoiceConfig(voiceName = voiceName)
                                )
                            )
                        ),
                        inputAudioTranscription = LiveAudioTranscriptionConfig(),
                        outputAudioTranscription = LiveAudioTranscriptionConfig(),
                        realtimeInputConfig = LiveRealtimeInputConfig(
                            automaticActivityDetection = LiveAutomaticActivityDetection(
                                startOfSpeechSensitivity = "START_SENSITIVITY_HIGH",
                                prefixPaddingMs = 120,
                                endOfSpeechSensitivity = "END_SENSITIVITY_HIGH",
                                silenceDurationMs = 450
                            )
                        ),
                        contextWindowCompression = LiveContextWindowCompressionConfig(
                            slidingWindow = LiveSlidingWindow()
                        ),
                        sessionResumption = resumptionHandle?.let {
                            Log.d(TAG, "Resuming session with token")
                            LiveSessionResumptionConfig(handle = it)
                        } ?: LiveSessionResumptionConfig(),
                        systemInstruction = LiveContent(
                            parts = listOf(LiveTextPart(text = currentSystemInstruction))
                        )
                    )
                )

                val setupJson = json.encodeToString(setupMessage)
                ws.send(setupJson)
                Log.d(TAG, "Setup frame sent (gen=$myGen), awaiting setupComplete...")
            }

            override fun onMessage(ws: WebSocket, text: String) {
                if (myGen != activeGeneration.get()) return
                genChannel.trySend(text)
            }

            override fun onMessage(ws: WebSocket, bytes: okio.ByteString) {
                if (myGen != activeGeneration.get()) return
                genChannel.trySend(bytes.utf8())
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                if (myGen != activeGeneration.get()) return
                Log.d(TAG, "WebSocket gen=$myGen closing: code=$code, reason=$reason")
                isConnected.set(false)
                isConnectingOrConnected.set(false)
                isReadyForAudio.set(false)
                ws.close(1000, null)
                if (code != 1000 && !isManualDisconnect.get()) {
                    triggerAutoReconnect("Kode $code: $reason", myGen)
                } else if (!pendingGoAwayReconnect.get()) {
                    _sessionState.value = AudioSessionState.IDLE
                }
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                if (myGen != activeGeneration.get()) return
                Log.d(TAG, "WebSocket gen=$myGen closed: code=$code, reason=$reason")
                isConnected.set(false)
                isConnectingOrConnected.set(false)
                isReadyForAudio.set(false)
                if (code != 1000 && !isManualDisconnect.get()) {
                    triggerAutoReconnect("Koneksi ditutup ($code)", myGen)
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                if (myGen != activeGeneration.get()) return
                Log.e(TAG, "WebSocket gen=$myGen failure: ${t.message}", t)
                isConnected.set(false)
                isConnectingOrConnected.set(false)
                isReadyForAudio.set(false)
                val statusCode = response?.code
                if (statusCode == 400 || statusCode == 401 || statusCode == 403 || statusCode == 429) {
                    _sessionState.value = AudioSessionState.ERROR
                    _errorMessage.value = com.aibuddy.data.security.GeminiErrorFormatter.formatHttpError(
                        code = statusCode,
                        fallbackDetail = t.localizedMessage ?: "Gangguan autentikasi"
                    )
                    return
                }
                val httpDetail = response?.let { " (HTTP ${it.code}: ${it.message})" } ?: ""
                val errReason = "${t.localizedMessage ?: "Gangguan koneksi"}$httpDetail"
                if (!isManualDisconnect.get()) {
                    triggerAutoReconnect(errReason, myGen)
                } else {
                    _sessionState.value = AudioSessionState.ERROR
                    _errorMessage.value = "WebSocket error: $errReason"
                }
            }
        })
        webSocket = wsRef
    }

    private fun triggerAutoReconnect(reason: String, originGen: Long) {
        if (isManualDisconnect.get() || originGen != activeGeneration.get()) return
        if (reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
            _sessionState.value = AudioSessionState.ERROR
            _errorMessage.value = "Koneksi terputus ($reason). Ketuk tombol telepon untuk menyambung ulang."
            Log.e(TAG, "Max reconnect attempts reached ($MAX_RECONNECT_ATTEMPTS).")
            return
        }

        reconnectAttempts++
        _sessionState.value = AudioSessionState.RECONNECTING
        _errorMessage.value = "Menghubungkan ulang ($reconnectAttempts/$MAX_RECONNECT_ATTEMPTS)..."
        Log.w(TAG, "Auto-reconnect $reconnectAttempts/$MAX_RECONNECT_ATTEMPTS (cause: $reason)")

        reconnectJob?.cancel()
        reconnectJob = scope.launch(Dispatchers.IO) {
            val backoffMs = (750L * reconnectAttempts).coerceAtMost(3500L)
            delay(backoffMs)
            if (!isActive || isManualDisconnect.get() || originGen != activeGeneration.get()) return@launch

            closeSocketQuietly()
            isConnected.set(false)
            isConnectingOrConnected.set(false)
            isReadyForAudio.set(false)

            connectInternal(currentApiKey, currentVoiceName, isReconnect = true)
        }
    }

    private fun handleServerMessage(text: String, isReconnect: Boolean, myGen: Long) {
        if (myGen != activeGeneration.get()) return
        try {
            val message = json.decodeFromString<LiveServerMessage>(text)

            // 0. Proactive GoAway notice from Google server -> reconnect cleanly after turn
            if (message.goAway != null) {
                Log.w(TAG, "Received GoAway notice (timeLeft=${message.goAway.timeLeft ?: message.goAway.timeRemaining})")
                pendingGoAwayReconnect.set(true)
                if (!isBuddyTurnActive && !isUserTurnActive) {
                    performSeamlessGoAwayReconnect(myGen)
                }
                return
            }

            // Server error
            if (message.error != null) {
                val err = "Server error ${message.error.code ?: ""}: ${message.error.message ?: "Unknown"}"
                Log.e(TAG, err)
                if (!isManualDisconnect.get() && reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
                    triggerAutoReconnect(err, myGen)
                } else {
                    _errorMessage.value = err
                    _sessionState.value = AudioSessionState.ERROR
                }
                return
            }

            // Session resumption token update
            message.sessionResumptionUpdate?.let { update ->
                if (!update.newHandle.isNullOrBlank()) {
                    resumptionHandle = update.newHandle
                }
            }

            // Setup complete
            if (message.setupComplete != null) {
                Log.d(TAG, "setupComplete received (gen=$myGen). Ready for low-latency audio.")
                isReadyForAudio.set(true)
                _sessionState.value = AudioSessionState.LISTENING
                reconnectAttempts = 0
                _errorMessage.value = null

                if (!isReconnect) {
                    sendGreetingPrompt()
                } else {
                    Log.d(TAG, "Resumed session seamlessly without re-greeting.")
                }
                return
            }

            // Server VAD signals
            message.voiceActivity?.type?.let { type ->
                if (type == "ACTIVITY_START") {
                    if (_sessionState.value == AudioSessionState.BUDDY_SPEAKING) {
                        onInterrupted()
                        isBuddyTurnActive = false
                    }
                    _sessionState.value = AudioSessionState.USER_SPEAKING
                } else if (type == "ACTIVITY_END") {
                    _sessionState.value = AudioSessionState.PROCESSING
                    lastUserTurnEndTimestamp = System.currentTimeMillis()
                    isAwaitingFirstAudio = true
                    isUserTurnActive = false
                }
            }

            val content = message.serverContent ?: return

            // 1. Interruption handling (barge-in)
            if (content.interrupted == true) {
                _sessionState.value = AudioSessionState.INTERRUPTED
                isAwaitingFirstAudio = false
                isBuddyTurnActive = false
                isUserTurnActive = false
                val current = _transcripts.value.toMutableList()
                if (current.isNotEmpty() && !current.last().isFinal) {
                    val lastIdx = current.lastIndex
                    current[lastIdx] = current[lastIdx].copy(isFinal = true)
                    _transcripts.value = current
                }
                onInterrupted()
                return
            }

            // 2. Incoming audio output
            val parts = content.modelTurn?.parts
            if (!parts.isNullOrEmpty()) {
                for (part in parts) {
                    val base64Data = part.inlineData?.data
                    if (!base64Data.isNullOrBlank()) {
                        if (isAwaitingFirstAudio && lastUserTurnEndTimestamp > 0) {
                            val ttfa = System.currentTimeMillis() - lastUserTurnEndTimestamp
                            _metrics.value = _metrics.value.copy(timeToFirstAudioMs = ttfa)
                            Log.d(TAG, "TTFA: ${ttfa}ms")
                            isAwaitingFirstAudio = false
                        }

                        val pcmBytes = Base64.decode(base64Data, Base64.NO_WRAP)
                        _metrics.value = _metrics.value.copy(
                            chunksReceived = _metrics.value.chunksReceived + 1
                        )
                        _sessionState.value = AudioSessionState.BUDDY_SPEAKING
                        onAudioReceived(pcmBytes)
                    }
                }
            }

            // 3. Streaming transcriptions
            content.inputTranscription?.text?.let { userText ->
                if (userText.isNotBlank()) {
                    appendTranscript("You", userText)
                }
            }

            content.outputTranscription?.text?.let { buddyText ->
                if (buddyText.isNotBlank()) {
                    appendTranscript("Buddy", buddyText)
                }
            }

            // 4. Turn complete
            if (content.turnComplete == true) {
                _sessionState.value = AudioSessionState.LISTENING
                isAwaitingFirstAudio = false
                isBuddyTurnActive = false

                val current = _transcripts.value.toMutableList()
                if (current.isNotEmpty() && !current.last().isFinal) {
                    val lastIdx = current.lastIndex
                    current[lastIdx] = current[lastIdx].copy(isFinal = true)
                    _transcripts.value = current
                }

                if (pendingGoAwayReconnect.getAndSet(false)) {
                    performSeamlessGoAwayReconnect(myGen)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error parsing server message: ${e.message}", e)
        }
    }

    private fun performSeamlessGoAwayReconnect(originGen: Long) {
        if (isManualDisconnect.get() || originGen != activeGeneration.get()) return
        Log.d(TAG, "Performing proactive GoAway sessionResumption reconnect...")
        closeSocketQuietly()
        isConnected.set(false)
        isConnectingOrConnected.set(false)
        isReadyForAudio.set(false)
        connectInternal(currentApiKey, currentVoiceName, isReconnect = true)
    }

    fun sendTextMessage(text: String): Boolean {
        val trimmed = text.trim()
        val ws = webSocket
        if (trimmed.isBlank() || !isConnected.get() || !isReadyForAudio.get() || ws == null) {
            return false
        }

        return try {
            notifyAudioStreamEnd()
            val current = _transcripts.value.toMutableList()
            current.add(LiveTranscriptEntry(sender = "You", text = trimmed, isFinal = true))
            _transcripts.value = current
            isUserTurnActive = false
            isBuddyTurnActive = false

            val textMsg = LiveClientContentMessage(
                clientContent = LiveClientContent(
                    turns = listOf(
                        LiveClientTurn(
                            role = "user",
                            parts = listOf(LiveTextPart(text = trimmed))
                        )
                    ),
                    turnComplete = true
                )
            )
            val sent = ws.send(json.encodeToString(textMsg))
            if (sent) {
                _sessionState.value = AudioSessionState.PROCESSING
                lastUserTurnEndTimestamp = System.currentTimeMillis()
                isAwaitingFirstAudio = true
            }
            sent
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send text message", e)
            false
        }
    }

    fun sendSystemSteeringMessage(directive: String): Boolean {
        val ws = webSocket
        if (!isConnected.get() || !isReadyForAudio.get() || ws == null) return false

        return try {
            notifyAudioStreamEnd()
            val steeringMsg = LiveClientContentMessage(
                clientContent = LiveClientContent(
                    turns = listOf(
                        LiveClientTurn(
                            role = "user",
                            parts = listOf(LiveTextPart(text = "[SISTEM: $directive]"))
                        )
                    ),
                    turnComplete = true
                )
            )
            val sent = ws.send(json.encodeToString(steeringMsg))
            if (sent) {
                _sessionState.value = AudioSessionState.PROCESSING
                lastUserTurnEndTimestamp = System.currentTimeMillis()
                isAwaitingFirstAudio = true
            }
            sent
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send steering directive", e)
            false
        }
    }

    private fun sendGreetingPrompt() {
        val ws = webSocket
        if (!isConnected.get() || ws == null) return

        try {
            val promptText = currentGreetingPrompt
                ?: "[SISTEM: Sapa user dengan hangat, ramah, natural, dan SANGAT SINGKAT (1 kalimat santai saja, maksimal 6-8 kata), misalnya: 'Hey! Good to hear you, what's up today?' atau 'Halo! Mau ngobrol santai apa hari ini?'.]"
            val greetingMsg = LiveClientContentMessage(
                clientContent = LiveClientContent(
                    turns = listOf(
                        LiveClientTurn(
                            role = "user",
                            parts = listOf(LiveTextPart(text = promptText))
                        )
                    ),
                    turnComplete = true
                )
            )
            ws.send(json.encodeToString(greetingMsg))
            isAwaitingFirstAudio = true
            lastUserTurnEndTimestamp = System.currentTimeMillis()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send greeting prompt", e)
        }
    }

    private fun appendTranscript(sender: String, text: String) {
        val current = _transcripts.value.toMutableList()
        val isSameTurn = if (sender == "Buddy") isBuddyTurnActive else isUserTurnActive

        if (isSameTurn && current.isNotEmpty() && current.last().sender == sender) {
            val lastIndex = current.lastIndex
            val updatedText = current[lastIndex].text + text
            current[lastIndex] = current[lastIndex].copy(text = updatedText, isFinal = false)
        } else {
            if (sender == "Buddy") {
                val lastUserIndex = current.indexOfLast { it.sender == "You" }
                if (lastUserIndex != -1 && !current[lastUserIndex].isFinal) {
                    current[lastUserIndex] = current[lastUserIndex].copy(isFinal = true)
                }
                isBuddyTurnActive = true
                isUserTurnActive = false
            } else {
                isUserTurnActive = true
                isBuddyTurnActive = false
            }
            current.add(LiveTranscriptEntry(sender = sender, text = text, isFinal = false))
        }
        _transcripts.value = current
    }

    fun onSpeechStateChanged(isSpeaking: Boolean) {
        if (!isConnected.get() || !isReadyForAudio.get()) return

        if (isSpeaking) {
            if (_sessionState.value == AudioSessionState.LISTENING || _sessionState.value == AudioSessionState.INTERRUPTED) {
                _sessionState.value = AudioSessionState.USER_SPEAKING
            }
        } else {
            if (_sessionState.value == AudioSessionState.USER_SPEAKING) {
                _sessionState.value = AudioSessionState.PROCESSING
                lastUserTurnEndTimestamp = System.currentTimeMillis()
                isAwaitingFirstAudio = true
                isUserTurnActive = false
                notifyAudioStreamEnd()
            }
        }
    }

    fun notifyAudioStreamEnd() {
        val ws = webSocket
        if (!isConnected.get() || !isReadyForAudio.get() || ws == null) return

        try {
            val streamEndInput = LiveRealtimeInput(
                realtimeInput = LiveRealtimeInputPayload(audioStreamEnd = true)
            )
            ws.send(json.encodeToString(streamEndInput))
        } catch (e: Exception) {
            Log.w(TAG, "Failed to send audioStreamEnd", e)
        }
    }

    fun sendAudioChunk(pcmChunk: ByteArray) {
        val ws = webSocket
        if (!isConnected.get() || !isReadyForAudio.get() || ws == null) return
        // Backpressure protection: drop frame instead of queuing stale audio during brief network hiccups
        if (ws.queueSize() > MAX_WS_QUEUE_BYTES) return

        val base64 = Base64.encodeToString(pcmChunk, Base64.NO_WRAP)
        val realtimeInput = LiveRealtimeInput(
            realtimeInput = LiveRealtimeInputPayload(audio = LiveBlob(data = base64))
        )
        if (ws.send(json.encodeToString(realtimeInput))) {
            _metrics.value = _metrics.value.copy(chunksSent = _metrics.value.chunksSent + 1)
        }
    }

    fun manualBargeIn() {
        isBuddyTurnActive = false
        isUserTurnActive = false
        val current = _transcripts.value.toMutableList()
        if (current.isNotEmpty() && !current.last().isFinal) {
            val lastIdx = current.lastIndex
            current[lastIdx] = current[lastIdx].copy(isFinal = true)
            _transcripts.value = current
        }
        onInterrupted()
        _sessionState.value = AudioSessionState.INTERRUPTED
    }

    fun disconnect() {
        activeGeneration.incrementAndGet()
        isManualDisconnect.set(true)
        pendingGoAwayReconnect.set(false)
        reconnectJob?.cancel()
        reconnectJob = null
        resumptionHandle = null
        reconnectAttempts = 0
        isConnected.set(false)
        isConnectingOrConnected.set(false)
        isReadyForAudio.set(false)
        messageProcessingJob?.cancel()
        messageProcessingJob = null
        while (incomingMessageChannel.tryReceive().isSuccess) {}
        closeSocketQuietly()
        _sessionState.value = AudioSessionState.IDLE
        _errorMessage.value = null
        Log.d(TAG, "Session cleanly disconnected")
    }
}
