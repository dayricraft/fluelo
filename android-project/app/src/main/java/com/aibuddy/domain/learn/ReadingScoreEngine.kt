package com.aibuddy.domain.learn

import com.aibuddy.data.learn.PronunciationFeedback
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Deterministic, sub-millisecond reading & pronunciation scorer powered by
 * Android SpeechRecognizer transcripts. Zero network stall, zero HTTP 503, zero API quota cost.
 */
object ReadingScoreEngine {

    fun score(
        expectedSentence: String,
        focusWord: String,
        phoneticHint: String,
        recognizedText: String,
        confidence: Float = -1f,
        isIndonesian: Boolean = true
    ): PronunciationFeedback {
        val expectedWords = tokenize(expectedSentence)
        val heardWords = tokenize(recognizedText)

        if (heardWords.isEmpty()) {
            return PronunciationFeedback(
                score = 0,
                heardText = "",
                focusWordClear = false,
                tip = if (isIndonesian) {
                    "Suara belum tertangkap. Coba ucapkan kalimatnya dengan jelas."
                } else {
                    "No speech captured. Try speaking clearly into the microphone."
                }
            )
        }

        val normalizedFocus = normalizeWord(focusWord)
        val focusExact = heardWords.any { it == normalizedFocus }
        val focusClose = focusExact || heardWords.any { wordSimilarity(it, normalizedFocus) >= 0.78f }

        // Word-by-word best match score across the sentence
        var matchedWeight = 0f
        expectedWords.forEach { target ->
            val best = heardWords.maxOfOrNull { wordSimilarity(it, target) } ?: 0f
            matchedWeight += when {
                best >= 0.92f -> 1.0f
                best >= 0.75f -> 0.7f
                else -> 0f
            }
        }

        val sentenceCoverage = if (expectedWords.isNotEmpty()) {
            (matchedWeight / expectedWords.size).coerceIn(0f, 1f)
        } else {
            0f
        }

        // Combine sentence accuracy (65%), focus word clarity (25%), and recognizer confidence (10%)
        val focusComponent = when {
            focusExact -> 1.0f
            focusClose -> 0.65f
            else -> 0.1f
        }
        val confidenceComponent = if (confidence in 0f..1f) confidence else sentenceCoverage

        val rawScore = (sentenceCoverage * 65f + focusComponent * 25f + confidenceComponent * 10f).roundToInt()
        val finalScore = rawScore.coerceIn(15, 100)

        val tip = when {
            finalScore >= 85 && focusExact -> if (isIndonesian) {
                "Mantap! Kata '$focusWord' dan seluruh kalimat terdengar sangat jelas."
            } else {
                "Great job! '$focusWord' and the full sentence sounded super clear."
            }
            !focusExact -> if (isIndonesian) {
                "Perjelas pelafalan '$focusWord' ($phoneticHint), lalu coba sekali lagi."
            } else {
                "Focus on pronouncing '$focusWord' ($phoneticHint) clearly and try again."
            }
            finalScore >= 70 -> if (isIndonesian) {
                "Bagus! Kata '$focusWord' sudah pas, pertahankan tempo yang stabil."
            } else {
                "Nice work! '$focusWord' was clear, keep a steady pace."
            }
            else -> if (isIndonesian) {
                "Coba dengarkan contoh suaranya dulu, lalu ucapkan perlahan per kata."
            } else {
                "Listen to the audio sample once, then read the sentence steadily."
            }
        }

        return PronunciationFeedback(
            score = finalScore,
            heardText = recognizedText.trim(),
            focusWordClear = focusExact,
            tip = tip
        )
    }

    private fun tokenize(text: String): List<String> {
        return text.lowercase()
            .replace(Regex("[^a-z0-9'\\s]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim('\'') }
            .filter { it.isNotBlank() }
    }

    private fun normalizeWord(word: String): String {
        return word.lowercase().replace(Regex("[^a-z0-9']"), "").trim('\'')
    }

    internal fun wordSimilarity(a: String, b: String): Float {
        if (a == b) return 1f
        if (a.isEmpty() || b.isEmpty()) return 0f
        val dist = levenshtein(a, b)
        val maxLen = max(a.length, b.length)
        return (1f - dist.toFloat() / maxLen.toFloat()).coerceIn(0f, 1f)
    }

    private fun levenshtein(a: String, b: String): Int {
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            System.arraycopy(curr, 0, prev, 0, prev.size)
        }
        return prev[b.length]
    }
}
