# Fluelo

**Fluelo** is a native Android English speaking & learning companion built with **Kotlin + Jetpack Compose** and powered by **Gemini Live API** (real-time bidirectional voice) and **Gemini Flash** (text chat & grammar feedback) using a privacy-first **BYOK (Bring Your Own Key)** model.

Practice English naturally with bilingual Indonesian/English support, structured progressive lessons, real-life roleplay scenarios, offline vocabulary flashcards, and live voice conversations directly on your Android phone with no subscriptions or login walls.

---

## App Preview

<table>
  <tr>
    <td align="center"><img src="assets/screenshots/01-learn.jpg" width="210" alt="Learn Tab" /><br /><sub><b>Learn</b> (10 Progressive Units)</sub></td>
    <td align="center"><img src="assets/screenshots/02-practice.jpg" width="210" alt="Practice Tab" /><br /><sub><b>Practice</b> (21 Roleplay Scenarios)</sub></td>
    <td align="center"><img src="assets/screenshots/03-call.jpg" width="210" alt="Call Tab" /><br /><sub><b>Call</b> (Live Voice with Buddy)</sub></td>
    <td align="center"><img src="assets/screenshots/04-profile.jpg" width="210" alt="Profile Tab" /><br /><sub><b>Profile</b> (Streak & Calendar)</sub></td>
  </tr>
</table>

---

## Key Features

- **10 Progressive Learning Units (30 Activities):** Structured path from Self Introduction to Career Interviews, combining instant **Reading Exercises** (native Android speech recognition + real-time pronunciation scoring), **Grammar Builder**, and **Voice/Chat Roleplay**.
- **3 Distinct Editorial Tutors + Buddy:** Learn with **Shafia** (`Aoede`), **Olive** (`Leda`), and **Kevin** (`Puck`) across curriculum units and 21 real-life practice topics, or talk freely anytime with **Buddy** in free Call and Buddy Chat.
- **Low-Latency Bidirectional Voice:** Native WebSocket pipeline to `gemini-3.8-live` with 40ms PCM capture, hardware echo cancellation & noise suppression, server-side VAD, natural barge-in, smart Bluetooth/headset routing, and seamless session resumption.
- **Bilingual Indonesian & English Support:** Switch spontaneously between Indonesian and English in voice or text with selective end-of-turn grammar tips.
- **Interactive Flashcards:** Offline vocabulary deck with 3D flip animation, US English TTS pronunciation, bookmarks, and explore/review modes.
- **Real Local Streak & History:** Tracks completed exercises, voice sessions, and chat sessions locally with Room + DataStore and a monthly Streak Calendar.
- **Multi-User BYOK Privacy:** Your Gemini API key is encrypted locally via Android Keystore (`AES-256-GCM`) and never leaves your device except to call Google's Gemini API directly. Zero backend, zero accounts, zero tracking.
- **In-App Updates:** Built-in GitHub Releases update checker for seamless in-place APK upgrades.

---

## Download & Getting Started (Android APK)

1. Download the latest signed release APK from [**GitHub Releases**](https://github.com/dayricraft/fluelo/releases/latest) (Android 8.0 / API 26+).
2. Install the APK and complete the quick 3-step onboarding.
3. Get your own Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey), paste it in **Onboarding** or **Profile -> Settings -> Manage API Key**, and tap **Test & Save**.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Custom Compose Canvas vector mascots & tutors
- **AI & Audio:** Gemini Live WebSocket API (`BidiGenerateContent`), Gemini Flash REST API, OkHttp, Android `AudioRecord` / `AudioTrack` (`PERFORMANCE_MODE_LOW_LATENCY`), `SpeechRecognizer`, `TextToSpeech`, `SoundPool`
- **Storage & Security:** Room Database, Jetpack DataStore, Android Keystore (`AES-256-GCM`), Kotlinx Serialization
- **Build & Packaging:** Gradle Kotlin DSL, KSP, R8 minification & resource shrinking (`~2.7 MB` release APK)

---

## Build Locally

```bash
cd android-project
./gradlew testDebugUnitTest assembleDebug
```

For signed release builds, create `android-project/keystore.properties` (gitignored):

```properties
storeFile=fluelo-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=fluelo-release
keyPassword=YOUR_KEY_PASSWORD
```

Then run:

```bash
./gradlew assembleRelease
```

---

## Contact

- **Website:** [hariri-portfolio.vercel.app](https://hariri-portfolio.vercel.app/)
- **Instagram:** [@hrrrl_](https://www.instagram.com/hrrrl_/?hl=en)
- **WhatsApp:** [Chat via WhatsApp](https://wa.me/6281319670828)
