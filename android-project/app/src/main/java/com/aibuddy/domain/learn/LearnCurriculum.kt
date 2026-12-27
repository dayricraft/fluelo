package com.aibuddy.domain.learn

import com.aibuddy.data.mode.RoleplayScenario
import com.aibuddy.ui.components.TutorCharacter

enum class ActivityType {
    READING,
    GRAMMAR,
    ROLEPLAY
}

data class ReadingSentenceItem(
    val sentence: String,
    val focusWord: String,
    val phoneticHint: String,
    val translationId: String
)

data class GrammarQuestionItem(
    val promptBeforeBlank: String,
    val promptAfterBlank: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationId: String,
    val explanationEn: String
)

data class UnitActivity(
    val id: String,
    val unitNumber: Int,
    val type: ActivityType,
    val tutor: TutorCharacter,
    val titleId: String,
    val titleEn: String,
    val readingItems: List<ReadingSentenceItem> = emptyList(),
    val grammarItems: List<GrammarQuestionItem> = emptyList(),
    val roleplayScenario: RoleplayScenario? = null,
    val roleplayOpeningEn: String = ""
)

data class LearnUnit(
    val number: Int,
    val tutor: TutorCharacter,
    val headerId: String,
    val headerEn: String,
    val heroTitleId: String,
    val heroTitleEn: String,
    val activities: List<UnitActivity>
)

object LearnCurriculum {

    val units: List<LearnUnit> = listOf(
        // =====================================================================
        // UNIT 1: SELF INTRODUCTION (Tutor: Shafia)
        // =====================================================================
        LearnUnit(
            number = 1,
            tutor = TutorCharacter.SHAFIA,
            headerId = "Unit 1 | Perkenalan Diri",
            headerEn = "Unit 1 | Self Introduction",
            heroTitleId = "Perkenalan Dasar",
            heroTitleEn = "Introduction",
            activities = listOf(
                UnitActivity(
                    id = "u1_reading",
                    unitNumber = 1,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "I will practice English every day",
                            focusWord = "practice",
                            phoneticHint = "/ˈpræk.tɪs/",
                            translationId = "Saya akan berlatih bahasa Inggris setiap hari"
                        ),
                        ReadingSentenceItem(
                            sentence = "Hello, it is nice to meet you",
                            focusWord = "meet",
                            phoneticHint = "/miːt/",
                            translationId = "Halo, senang bertemu denganmu"
                        ),
                        ReadingSentenceItem(
                            sentence = "I enjoy learning new things together",
                            focusWord = "together",
                            phoneticHint = "/təˈɡeð.ər/",
                            translationId = "Saya suka belajar hal baru bersama"
                        )
                    )
                ),
                UnitActivity(
                    id = "u1_grammar",
                    unitNumber = 1,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Grammar Builder",
                    titleEn = "Grammar Builder",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "Hi! I",
                            promptAfterBlank = "excited to learn English.",
                            options = listOf("am", "is", "are"),
                            correctIndex = 0,
                            explanationId = "Subjek 'I' selalu berpasangan dengan 'am'.",
                            explanationEn = "Subject 'I' always pairs with 'am'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "She",
                            promptAfterBlank = "my new friend from Jakarta.",
                            options = listOf("am", "is", "are"),
                            correctIndex = 1,
                            explanationId = "Subjek tunggal orang ketiga (He, She, It) memakai 'is'.",
                            explanationEn = "Singular third-person subjects (He, She, It) use 'is'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "We",
                            promptAfterBlank = "ready to start the lesson.",
                            options = listOf("is", "am", "are"),
                            correctIndex = 2,
                            explanationId = "Subjek jamak (You, We, They) selalu memakai 'are'.",
                            explanationEn = "Plural subjects (You, We, They) use 'are'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "Where",
                            promptAfterBlank = "you from?",
                            options = listOf("is", "are", "am"),
                            correctIndex = 1,
                            explanationId = "Untuk menanyakan asal kepada 'you', gunakan 'are'.",
                            explanationEn = "Always pair 'you' with 'are'."
                        )
                    )
                ),
                UnitActivity(
                    id = "u1_roleplay",
                    unitNumber = 1,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Roleplay: Perkenalan",
                    titleEn = "Roleplay: Self Intro",
                    roleplayScenario = RoleplayScenario(
                        title = "Self Introduction with Shafia",
                        userRole = "Yourself",
                        buddyRole = "Shafia, a warm new friend",
                        contextDescription = "Unit 1 self-introduction practice. Guide the learner to introduce their name, city, and one favorite hobby naturally.",
                        tutorId = TutorCharacter.SHAFIA.id
                    ),
                    roleplayOpeningEn = "Hi! I am Shafia. Nice to meet you! What is your name and where are you from?"
                )
            )
        ),

        // =====================================================================
        // UNIT 2: YOUR IDENTITY & CAREER (Tutor: Kevin)
        // =====================================================================
        LearnUnit(
            number = 2,
            tutor = TutorCharacter.KEVIN,
            headerId = "Unit 2 | Identitas & Karier",
            headerEn = "Unit 2 | Your Identity",
            heroTitleId = "Kehidupan Profesional",
            heroTitleEn = "Professional Life",
            activities = listOf(
                UnitActivity(
                    id = "u2_reading",
                    unitNumber = 2,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "I work on creative projects with my team",
                            focusWord = "creative",
                            phoneticHint = "/kriˈeɪ.tɪv/",
                            translationId = "Saya mengerjakan proyek kreatif bersama tim"
                        ),
                        ReadingSentenceItem(
                            sentence = "Clear communication builds strong trust",
                            focusWord = "communication",
                            phoneticHint = "/kəˌmjuː.nɪˈkeɪ.ʃən/",
                            translationId = "Komunikasi yang jelas membangun kepercayaan kuat"
                        ),
                        ReadingSentenceItem(
                            sentence = "My schedule is busy every Monday morning",
                            focusWord = "schedule",
                            phoneticHint = "/ˈskedʒ.uːl/",
                            translationId = "Jadwal saya padat setiap Senin pagi"
                        )
                    )
                ),
                UnitActivity(
                    id = "u2_grammar",
                    unitNumber = 2,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Pronoun & Verb Practice",
                    titleEn = "Pronoun Practice",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "Kevin",
                            promptAfterBlank = "in a design studio.",
                            options = listOf("work", "works", "working"),
                            correctIndex = 1,
                            explanationId = "Present Simple untuk He/She/Nama tunggal menambahkan akhiran -s ('works').",
                            explanationEn = "Add -s in Present Simple for singular third-person subjects."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "They usually",
                            promptAfterBlank = "coffee before the meeting.",
                            options = listOf("drinks", "drink", "drinking"),
                            correctIndex = 1,
                            explanationId = "Untuk subjek 'They', kata kerja Present Simple tetap bentuk dasar ('drink').",
                            explanationEn = "Use the base verb 'drink' with 'They'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "Can you send the report to",
                            promptAfterBlank = "today?",
                            options = listOf("I", "my", "me"),
                            correctIndex = 2,
                            explanationId = "Setelah preposisi 'to', gunakan kata ganti objek 'me' (bukan 'I').",
                            explanationEn = "Use the object pronoun 'me' after prepositions like 'to'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "Does she",
                            promptAfterBlank = "English at work?",
                            options = listOf("use", "uses", "used"),
                            correctIndex = 0,
                            explanationId = "Setelah 'Does', kata kerja kembali ke bentuk dasar tanpa -s ('use').",
                            explanationEn = "After 'Does', return the main verb to its base form ('use')."
                        )
                    )
                ),
                UnitActivity(
                    id = "u2_roleplay",
                    unitNumber = 2,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Roleplay: Karier",
                    titleEn = "Roleplay: Career Talk",
                    roleplayScenario = RoleplayScenario(
                        title = "Professional Life with Kevin",
                        userRole = "Professional / Student",
                        buddyRole = "Kevin, a friendly colleague",
                        contextDescription = "Unit 2 career & identity roleplay. Ask about what the learner does, what skills they enjoy, and their career goals.",
                        tutorId = TutorCharacter.KEVIN.id
                    ),
                    roleplayOpeningEn = "Hey, I am Kevin! Tell me about what you do or study right now. What part of it do you enjoy most?"
                )
            )
        ),

        // =====================================================================
        // UNIT 3: DAILY HABITS & SOCIAL LIFE (Tutor: Olive)
        // =====================================================================
        LearnUnit(
            number = 3,
            tutor = TutorCharacter.OLIVE,
            headerId = "Unit 3 | Cerita & Pertemanan",
            headerEn = "Unit 3 | Social & Stories",
            heroTitleId = "Teman Baru & Cerita",
            heroTitleEn = "Making a New Friend",
            activities = listOf(
                UnitActivity(
                    id = "u3_reading",
                    unitNumber = 3,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "Yesterday we went to a cozy restaurant",
                            focusWord = "restaurant",
                            phoneticHint = "/ˈres.tər.ɑːnt/",
                            translationId = "Kemarin kami pergi ke restoran yang nyaman"
                        ),
                        ReadingSentenceItem(
                            sentence = "The atmosphere there felt really comfortable",
                            focusWord = "comfortable",
                            phoneticHint = "/ˈkʌmf.tə.bəl/",
                            translationId = "Suasana di sana terasa sangat nyaman"
                        ),
                        ReadingSentenceItem(
                            sentence = "We laughed and shared stories all evening",
                            focusWord = "evening",
                            phoneticHint = "/ˈiːv.nɪŋ/",
                            translationId = "Kami tertawa dan berbagi cerita sepanjang malam"
                        )
                    )
                ),
                UnitActivity(
                    id = "u3_grammar",
                    unitNumber = 3,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Past Tense Builder",
                    titleEn = "Past Tense Builder",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "Yesterday I",
                            promptAfterBlank = "to the park with my friends.",
                            options = listOf("go", "went", "gone"),
                            correctIndex = 1,
                            explanationId = "'Yesterday' menandakan masa lampau (Past Simple), jadi pakai bentuk V2 'went'.",
                            explanationEn = "Use Past Simple V2 'went' for finished past events like 'yesterday'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "Did you",
                            promptAfterBlank = "that new movie last night?",
                            options = listOf("watch", "watched", "watching"),
                            correctIndex = 0,
                            explanationId = "Dalam pertanyaan dengan 'Did', kata kerja kembali ke V1 ('watch').",
                            explanationEn = "After 'Did', always use the base verb V1 ('watch')."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "She",
                            promptAfterBlank = "an old friend at the coffee shop.",
                            options = listOf("meet", "met", "meeting"),
                            correctIndex = 1,
                            explanationId = "Bentuk lampau (V2) dari 'meet' adalah 'met'.",
                            explanationEn = "The irregular past form of 'meet' is 'met'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "We didn't",
                            promptAfterBlank = "enough time to stay longer.",
                            options = listOf("had", "has", "have"),
                            correctIndex = 2,
                            explanationId = "Setelah 'didn't', gunakan bentuk dasar 'have'.",
                            explanationEn = "After 'didn't', use the base verb 'have'."
                        )
                    )
                ),
                UnitActivity(
                    id = "u3_roleplay",
                    unitNumber = 3,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Roleplay: Teman Baru",
                    titleEn = "Roleplay: New Friend",
                    roleplayScenario = RoleplayScenario(
                        title = "Making a New Friend with Olive",
                        userRole = "New friend",
                        buddyRole = "Olive, an expressive outgoing friend",
                        contextDescription = "Unit 3 storytelling & friendship roleplay. Chat about a fun weekend or recent hangout using past tense naturally.",
                        tutorId = TutorCharacter.OLIVE.id
                    ),
                    roleplayOpeningEn = "Hey! I am Olive. So glad we finally met! Tell me, what fun thing did you do last weekend?"
                )
            )
        ),

        // =====================================================================
        // UNIT 4: TRAVEL & REAL CONVERSATIONS (Tutor: Kevin)
        // =====================================================================
        LearnUnit(
            number = 4,
            tutor = TutorCharacter.KEVIN,
            headerId = "Unit 4 | Perjalanan & Kafe",
            headerEn = "Unit 4 | Travel & Everyday",
            heroTitleId = "Pesan & Bepergian",
            heroTitleEn = "Ordering & Travel",
            activities = listOf(
                UnitActivity(
                    id = "u4_reading",
                    unitNumber = 4,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "Could I have a table near the window please",
                            focusWord = "window",
                            phoneticHint = "/ˈwɪn.doʊ/",
                            translationId = "Bolehkah saya dapat meja dekat jendela?"
                        ),
                        ReadingSentenceItem(
                            sentence = "Excuse me, where is the departure gate",
                            focusWord = "departure",
                            phoneticHint = "/dɪˈpɑːr.tʃər/",
                            translationId = "Permisi, di mana gerbang keberangkatannya?"
                        ),
                        ReadingSentenceItem(
                            sentence = "I would like to check in for two nights",
                            focusWord = "nights",
                            phoneticHint = "/naɪts/",
                            translationId = "Saya ingin check-in untuk dua malam"
                        )
                    )
                ),
                UnitActivity(
                    id = "u4_grammar",
                    unitNumber = 4,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Polite Requests",
                    titleEn = "Polite Requests",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "Excuse me,",
                            promptAfterBlank = "you help me find the station?",
                            options = listOf("could", "are", "does"),
                            correctIndex = 0,
                            explanationId = "'Could you...' adalah cara sopan dan natural untuk meminta bantuan.",
                            explanationEn = "'Could you...' is a polite, natural way to ask for help."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "I",
                            promptAfterBlank = "like an iced latte, please.",
                            options = listOf("want", "would", "am"),
                            correctIndex = 1,
                            explanationId = "'I would like...' terdengar jauh lebih sopan dibanding 'I want' saat memesan.",
                            explanationEn = "'I would like...' sounds much more polite when ordering."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "How",
                            promptAfterBlank = "is a ticket to the city center?",
                            options = listOf("many", "much", "often"),
                            correctIndex = 1,
                            explanationId = "Untuk menanyakan harga, selalu gunakan 'How much'.",
                            explanationEn = "Always use 'How much' when asking about prices."
                        )
                    )
                ),
                UnitActivity(
                    id = "u4_roleplay",
                    unitNumber = 4,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Roleplay: Kafe & Travel",
                    titleEn = "Roleplay: Cafe & Travel",
                    roleplayScenario = RoleplayScenario(
                        title = "Cafe & Travel with Kevin",
                        userRole = "Traveler",
                        buddyRole = "Kevin, a friendly cafe barista & local guide",
                        contextDescription = "Unit 4 practical travel roleplay. Help the learner order a drink politely and ask for directions around the city.",
                        tutorId = TutorCharacter.KEVIN.id
                    ),
                    roleplayOpeningEn = "Welcome in! I am Kevin. What can I get started for you today, and are you visiting the city?"
                )
            )
        ),

        // =====================================================================
        // UNIT 5: DAILY ROUTINES & TIME (Tutor: Shafia)
        // =====================================================================
        LearnUnit(
            number = 5,
            tutor = TutorCharacter.SHAFIA,
            headerId = "Unit 5 | Rutinitas & Waktu",
            headerEn = "Unit 5 | Daily Routines",
            heroTitleId = "Aktivitas Harian",
            heroTitleEn = "Daily Habits",
            activities = listOf(
                UnitActivity(
                    id = "u5_reading",
                    unitNumber = 5,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "I usually wake up at six in the morning",
                            focusWord = "usually",
                            phoneticHint = "/ˈjuː.ʒu.ə.li/",
                            translationId = "Saya biasanya bangun pukul enam pagi"
                        ),
                        ReadingSentenceItem(
                            sentence = "My morning routine starts with fresh coffee",
                            focusWord = "routine",
                            phoneticHint = "/ruːˈtiːn/",
                            translationId = "Rutinitas pagi saya dimulai dengan kopi segar"
                        ),
                        ReadingSentenceItem(
                            sentence = "The commute to the office takes thirty minutes",
                            focusWord = "commute",
                            phoneticHint = "/kəˈmjuːt/",
                            translationId = "Perjalanan ke kantor memakan waktu tiga puluh menit"
                        )
                    )
                ),
                UnitActivity(
                    id = "u5_grammar",
                    unitNumber = 5,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Time Prepositions",
                    titleEn = "Time Prepositions",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "Our team meets",
                            promptAfterBlank = "nine o'clock every morning.",
                            options = listOf("at", "on", "in"),
                            correctIndex = 0,
                            explanationId = "Gunakan 'at' untuk jam spesifik seperti 'at nine o'clock'.",
                            explanationEn = "Use 'at' for specific clock times like 'at nine o'clock'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "I go to the gym",
                            promptAfterBlank = "Mondays and Thursdays.",
                            options = listOf("in", "at", "on"),
                            correctIndex = 2,
                            explanationId = "Gunakan 'on' untuk nama hari dan tanggal.",
                            explanationEn = "Use 'on' for days of the week and dates."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "She",
                            promptAfterBlank = "reads for twenty minutes before bed.",
                            options = listOf("always", "never is", "does always"),
                            correctIndex = 0,
                            explanationId = "Kata keterangan frekuensi seperti 'always' diletakkan sebelum kata kerja utama.",
                            explanationEn = "Frequency adverbs like 'always' go directly before the main verb."
                        )
                    )
                ),
                UnitActivity(
                    id = "u5_roleplay",
                    unitNumber = 5,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Roleplay: Rutinitas Harian",
                    titleEn = "Roleplay: Daily Routine",
                    roleplayScenario = RoleplayScenario(
                        title = "Daily Routine with Shafia",
                        userRole = "Yourself",
                        buddyRole = "Shafia, a friendly productivity buddy",
                        contextDescription = "Unit 5 daily habits roleplay. Ask the learner about their typical morning, work/study rhythm, and evening wind-down using time expressions.",
                        tutorId = TutorCharacter.SHAFIA.id
                    ),
                    roleplayOpeningEn = "Good morning! I am Shafia. Walk me through a normal weekday for you. What time do you usually start your day?"
                )
            )
        ),

        // =====================================================================
        // UNIT 6: FOOD, CAFE & SHOPPING (Tutor: Olive)
        // =====================================================================
        LearnUnit(
            number = 6,
            tutor = TutorCharacter.OLIVE,
            headerId = "Unit 6 | Kuliner & Belanja",
            headerEn = "Unit 6 | Food & Shopping",
            heroTitleId = "Pesan & Belanja",
            heroTitleEn = "Dining & Shopping",
            activities = listOf(
                UnitActivity(
                    id = "u6_reading",
                    unitNumber = 6,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "What dish would you recommend for dinner",
                            focusWord = "recommend",
                            phoneticHint = "/ˌrek.əˈmend/",
                            translationId = "Hidangan apa yang kamu rekomendasikan untuk makan malam?"
                        ),
                        ReadingSentenceItem(
                            sentence = "Could I have the receipt by email please",
                            focusWord = "receipt",
                            phoneticHint = "/rɪˈsiːt/",
                            translationId = "Bolehkah saya minta struknya lewat email?"
                        ),
                        ReadingSentenceItem(
                            sentence = "The spicy noodles taste really delicious",
                            focusWord = "delicious",
                            phoneticHint = "/dɪˈlɪʃ.əs/",
                            translationId = "Mie pedas ini rasanya sangat lezat"
                        )
                    )
                ),
                UnitActivity(
                    id = "u6_grammar",
                    unitNumber = 6,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Countable & Requests",
                    titleEn = "Countable & Requests",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "Do you have",
                            promptAfterBlank = "vegetarian options on the menu?",
                            options = listOf("any", "a", "much"),
                            correctIndex = 0,
                            explanationId = "Gunakan 'any' pada kalimat tanya untuk benda jamak atau tak terhitung.",
                            explanationEn = "Use 'any' in questions with plural or uncountable nouns."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "Could we get",
                            promptAfterBlank = "extra napkins for our table?",
                            options = listOf("much", "some", "an"),
                            correctIndex = 1,
                            explanationId = "Dalam permintaan sopan ('Could we get...'), gunakan 'some'.",
                            explanationEn = "In polite requests ('Could we get...'), use 'some'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "This jacket is",
                            promptAfterBlank = "comfortable than the blue one.",
                            options = listOf("more", "most", "much"),
                            correctIndex = 0,
                            explanationId = "Untuk kata sifat panjang seperti 'comfortable', gunakan 'more ... than'.",
                            explanationEn = "For longer adjectives like 'comfortable', use 'more ... than'."
                        )
                    )
                ),
                UnitActivity(
                    id = "u6_roleplay",
                    unitNumber = 6,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Roleplay: Restoran & Toko",
                    titleEn = "Roleplay: Restaurant & Store",
                    roleplayScenario = RoleplayScenario(
                        title = "Dining & Shopping with Olive",
                        userRole = "Customer",
                        buddyRole = "Olive, a cheerful restaurant host & stylist",
                        contextDescription = "Unit 6 dining and shopping roleplay. Guide the learner to ask for recommendations, customize an order politely, and ask about price or size.",
                        tutorId = TutorCharacter.OLIVE.id
                    ),
                    roleplayOpeningEn = "Hey, welcome! I am Olive. Are you ready to order, or would you like me to recommend tonight's specials?"
                )
            )
        ),

        // =====================================================================
        // UNIT 7: PAST STORIES & MEMORIES (Tutor: Shafia)
        // =====================================================================
        LearnUnit(
            number = 7,
            tutor = TutorCharacter.SHAFIA,
            headerId = "Unit 7 | Cerita Masa Lalu",
            headerEn = "Unit 7 | Past Experiences",
            heroTitleId = "Berbagi Pengalaman",
            heroTitleEn = "Past Stories",
            activities = listOf(
                UnitActivity(
                    id = "u7_reading",
                    unitNumber = 7,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "We decided to visit the mountains last weekend",
                            focusWord = "decided",
                            phoneticHint = "/dɪˈsaɪ.dɪd/",
                            translationId = "Kami memutuskan berkunjung ke pegunungan akhir pekan lalu"
                        ),
                        ReadingSentenceItem(
                            sentence = "That sunset became a truly memorable moment",
                            focusWord = "memorable",
                            phoneticHint = "/ˈmem.ər.ə.bəl/",
                            translationId = "Matahari terbenam itu menjadi momen yang sangat berkesan"
                        ),
                        ReadingSentenceItem(
                            sentence = "I have already tried street food in Bandung",
                            focusWord = "already",
                            phoneticHint = "/ɔːlˈred.i/",
                            translationId = "Saya sudah pernah mencoba jajanan kaki lima di Bandung"
                        )
                    )
                ),
                UnitActivity(
                    id = "u7_grammar",
                    unitNumber = 7,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Past Simple & Perfect",
                    titleEn = "Past Simple & Perfect",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "Last Sunday, we",
                            promptAfterBlank = "a great documentary together.",
                            options = listOf("watch", "watched", "watching"),
                            correctIndex = 1,
                            explanationId = "Keterangan waktu lampau spesifik ('Last Sunday') memakai Past Simple ('watched').",
                            explanationEn = "Specific past time markers ('Last Sunday') take the Past Simple ('watched')."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "I",
                            promptAfterBlank = "never visited Japan, but I want to go.",
                            options = listOf("have", "did", "was"),
                            correctIndex = 0,
                            explanationId = "Untuk pengalaman hidup tanpa waktu spesifik, gunakan Present Perfect ('have never visited').",
                            explanationEn = "For life experiences without a specific date, use Present Perfect ('have never visited')."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "While I",
                            promptAfterBlank = "home, it suddenly started to rain.",
                            options = listOf("walk", "was walking", "walked"),
                            correctIndex = 1,
                            explanationId = "Gunakan Past Continuous ('was walking') untuk aksi yang sedang berlangsung saat kejadian lain menyela.",
                            explanationEn = "Use Past Continuous ('was walking') for an ongoing action interrupted by another event."
                        )
                    )
                ),
                UnitActivity(
                    id = "u7_roleplay",
                    unitNumber = 7,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.SHAFIA,
                    titleId = "Roleplay: Cerita Pengalaman",
                    titleEn = "Roleplay: Share a Memory",
                    roleplayScenario = RoleplayScenario(
                        title = "Past Stories with Shafia",
                        userRole = "Storyteller",
                        buddyRole = "Shafia, a warm listener catching up over tea",
                        contextDescription = "Unit 7 storytelling roleplay. Encourage the learner to describe a memorable trip, weekend, or personal milestone using past tenses naturally.",
                        tutorId = TutorCharacter.SHAFIA.id
                    ),
                    roleplayOpeningEn = "It is so nice to catch up! Tell me about a fun trip or a memorable weekend you had recently. What happened?"
                )
            )
        ),

        // =====================================================================
        // UNIT 8: WORK, MEETINGS & TEAMWORK (Tutor: Kevin)
        // =====================================================================
        LearnUnit(
            number = 8,
            tutor = TutorCharacter.KEVIN,
            headerId = "Unit 8 | Kerja & Meeting",
            headerEn = "Unit 8 | Work & Meetings",
            heroTitleId = "Komunikasi Kantor",
            heroTitleEn = "Workplace Flow",
            activities = listOf(
                UnitActivity(
                    id = "u8_reading",
                    unitNumber = 8,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "Let us review the deadline for this milestone",
                            focusWord = "deadline",
                            phoneticHint = "/ˈded.laɪn/",
                            translationId = "Mari kita tinjau tenggat waktu untuk target ini"
                        ),
                        ReadingSentenceItem(
                            sentence = "Our design and engineering teams collaborate closely",
                            focusWord = "collaborate",
                            phoneticHint = "/kəˈlæb.ə.reɪt/",
                            translationId = "Tim desain dan engineering kami berkolaborasi erat"
                        ),
                        ReadingSentenceItem(
                            sentence = "Fixing the login issue is our top priority",
                            focusWord = "priority",
                            phoneticHint = "/praɪˈɒr.ə.ti/",
                            translationId = "Memperbaiki masalah login adalah prioritas utama kami"
                        )
                    )
                ),
                UnitActivity(
                    id = "u8_grammar",
                    unitNumber = 8,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Workplace Modals",
                    titleEn = "Workplace Modals",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "We",
                            promptAfterBlank = "send the summary before Friday afternoon.",
                            options = listOf("should", "should to", "shoulding"),
                            correctIndex = 0,
                            explanationId = "Modal verb seperti 'should' selalu diikuti kata kerja dasar tanpa 'to'.",
                            explanationEn = "Modal verbs like 'should' are always followed by the base verb without 'to'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "Could you please",
                            promptAfterBlank = "me updated on the client feedback?",
                            options = listOf("keeping", "keep", "kept"),
                            correctIndex = 1,
                            explanationId = "'Could you please + verb 1' digunakan untuk permintaan kerja yang profesional.",
                            explanationEn = "'Could you please + base verb' is standard for polite workplace requests."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "If we finish early, we",
                            promptAfterBlank = "test the release today.",
                            options = listOf("can", "able", "must to"),
                            correctIndex = 0,
                            explanationId = "'Can' menyatakan kemungkinan atau kemampuan dengan struktur yang ringkas.",
                            explanationEn = "'Can' expresses possibility cleanly without extra prepositions."
                        )
                    )
                ),
                UnitActivity(
                    id = "u8_roleplay",
                    unitNumber = 8,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Roleplay: Standup Meeting",
                    titleEn = "Roleplay: Team Standup",
                    roleplayScenario = RoleplayScenario(
                        title = "Team Standup with Kevin",
                        userRole = "Team Member",
                        buddyRole = "Kevin, a supportive product lead running a quick standup",
                        contextDescription = "Unit 8 workplace roleplay. Practice giving a concise status update: what you finished, what you are working on next, and any blockers.",
                        tutorId = TutorCharacter.KEVIN.id
                    ),
                    roleplayOpeningEn = "Morning! Thanks for hopping on our quick standup. What did you wrap up yesterday, and what is your main focus today?"
                )
            )
        ),

        // =====================================================================
        // UNIT 9: OPINIONS & PERSUASION (Tutor: Olive)
        // =====================================================================
        LearnUnit(
            number = 9,
            tutor = TutorCharacter.OLIVE,
            headerId = "Unit 9 | Opini & Diskusi",
            headerEn = "Unit 9 | Opinions & Debate",
            heroTitleId = "Sampaikan Pendapat",
            heroTitleEn = "Share Your View",
            activities = listOf(
                UnitActivity(
                    id = "u9_reading",
                    unitNumber = 9,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "From my perspective remote work improves focus",
                            focusWord = "perspective",
                            phoneticHint = "/pəˈspek.tɪv/",
                            translationId = "Dari sudut pandang saya, kerja jarak jauh meningkatkan fokus"
                        ),
                        ReadingSentenceItem(
                            sentence = "I understand your point, however we need more data",
                            focusWord = "however",
                            phoneticHint = "/haʊˈev.ər/",
                            translationId = "Saya paham maksudmu, namun kita butuh lebih banyak data"
                        ),
                        ReadingSentenceItem(
                            sentence = "That sounds like a fair and reasonable solution",
                            focusWord = "reasonable",
                            phoneticHint = "/ˈriː.zən.ə.bəl/",
                            translationId = "Itu terdengar seperti solusi yang adil dan masuk akal"
                        )
                    )
                ),
                UnitActivity(
                    id = "u9_grammar",
                    unitNumber = 9,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Connectors & Conditionals",
                    titleEn = "Connectors & Conditionals",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "",
                            promptAfterBlank = "the plan is ambitious, I think we can achieve it.",
                            options = listOf("Although", "Because", "Despite of"),
                            correctIndex = 0,
                            explanationId = "'Although' menghubungkan dua klausa yang berlawanan secara halus.",
                            explanationEn = "'Although' introduces a contrasting clause smoothly."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "If I had more free time, I",
                            promptAfterBlank = "learn a third language.",
                            options = listOf("will", "would", "am"),
                            correctIndex = 1,
                            explanationId = "Pengandaian Second Conditional ('If + Past Simple') berpasangan dengan 'would'.",
                            explanationEn = "Second Conditional ('If + Past Simple') pairs with 'would'."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "We cannot launch",
                            promptAfterBlank = "everyone approves the final checklist.",
                            options = listOf("unless", "if not", "without"),
                            correctIndex = 0,
                            explanationId = "'Unless' berarti 'kecuali jika' dan diikuti kalimat positif.",
                            explanationEn = "'Unless' means 'except if' and takes an affirmative clause."
                        )
                    )
                ),
                UnitActivity(
                    id = "u9_roleplay",
                    unitNumber = 9,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.OLIVE,
                    titleId = "Roleplay: Diskusi Ide",
                    titleEn = "Roleplay: Friendly Debate",
                    roleplayScenario = RoleplayScenario(
                        title = "Opinion Exchange with Olive",
                        userRole = "Discussion Partner",
                        buddyRole = "Olive, an engaging podcast host exploring modern topics",
                        contextDescription = "Unit 9 opinion roleplay. Invite the learner to take a stance on a fun real-life topic (remote work, AI tools, or city vs nature), give reasons, and politely counter one point.",
                        tutorId = TutorCharacter.OLIVE.id
                    ),
                    roleplayOpeningEn = "Welcome to our mini debate! Here is today's question: do you think working remotely is better than working in an office? Give me your honest take!"
                )
            )
        ),

        // =====================================================================
        // UNIT 10: INTERVIEWS & LEADERSHIP (Tutor: Kevin)
        // =====================================================================
        LearnUnit(
            number = 10,
            tutor = TutorCharacter.KEVIN,
            headerId = "Unit 10 | Karier & Interview",
            headerEn = "Unit 10 | Interviews & Leadership",
            heroTitleId = "Wawancara & Presentasi",
            heroTitleEn = "Career Mastery",
            activities = listOf(
                UnitActivity(
                    id = "u10_reading",
                    unitNumber = 10,
                    type = ActivityType.READING,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Reading Exercise",
                    titleEn = "Reading Exercise",
                    readingItems = listOf(
                        ReadingSentenceItem(
                            sentence = "My proudest achievement was launching the mobile app",
                            focusWord = "achievement",
                            phoneticHint = "/əˈtʃiːv.mənt/",
                            translationId = "Pencapaian paling membanggakan saya adalah meluncurkan aplikasi mobile"
                        ),
                        ReadingSentenceItem(
                            sentence = "We built a clear strategy to grow user retention",
                            focusWord = "strategy",
                            phoneticHint = "/ˈstræt.ə.dʒi/",
                            translationId = "Kami menyusun strategi yang jelas untuk meningkatkan retensi pengguna"
                        ),
                        ReadingSentenceItem(
                            sentence = "I feel confident leading cross functional projects",
                            focusWord = "confident",
                            phoneticHint = "/ˈkɒn.fɪ.dənt/",
                            translationId = "Saya merasa percaya diri memimpin proyek lintas tim"
                        )
                    )
                ),
                UnitActivity(
                    id = "u10_grammar",
                    unitNumber = 10,
                    type = ActivityType.GRAMMAR,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Interview Phrasing",
                    titleEn = "Interview Phrasing",
                    grammarItems = listOf(
                        GrammarQuestionItem(
                            promptBeforeBlank = "I am looking forward to",
                            promptAfterBlank = "with your engineering team.",
                            options = listOf("work", "working", "worked"),
                            correctIndex = 1,
                            explanationId = "Ungkapan 'looking forward to' selalu diikuti kata kerja bentuk -ing (gerund).",
                            explanationEn = "'Looking forward to' is always followed by a gerund (-ing form)."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "We redesigned the onboarding flow,",
                            promptAfterBlank = "in a forty percent faster setup.",
                            options = listOf("result", "resulting", "resulted"),
                            correctIndex = 1,
                            explanationId = "Gunakan 'resulting in...' untuk menjelaskan dampak langsung secara ringkas dan profesional.",
                            explanationEn = "Use 'resulting in...' to highlight impact concisely in interviews."
                        ),
                        GrammarQuestionItem(
                            promptBeforeBlank = "Over the past three years, I",
                            promptAfterBlank = "several Android features from scratch.",
                            options = listOf("have built", "am building", "build"),
                            correctIndex = 0,
                            explanationId = "'Over the past three years' berpasangan dengan Present Perfect ('have built').",
                            explanationEn = "'Over the past three years' pairs naturally with Present Perfect ('have built')."
                        )
                    )
                ),
                UnitActivity(
                    id = "u10_roleplay",
                    unitNumber = 10,
                    type = ActivityType.ROLEPLAY,
                    tutor = TutorCharacter.KEVIN,
                    titleId = "Roleplay: Mock Interview",
                    titleEn = "Roleplay: Mock Interview",
                    roleplayScenario = RoleplayScenario(
                        title = "Mock Interview with Kevin",
                        userRole = "Job Candidate",
                        buddyRole = "Kevin, a friendly hiring manager conducting a structured interview",
                        contextDescription = "Unit 10 capstone interview roleplay. Ask 2-3 clear behavioral questions (tell me about yourself, a challenge you solved using STAR method, and why this role) with encouraging coaching.",
                        tutorId = TutorCharacter.KEVIN.id
                    ),
                    roleplayOpeningEn = "Hi, great to meet you! I am Kevin, and I will be interviewing you today. Let us start simple: could you tell me about yourself and one project you are proud of?"
                )
            )
        )
    )

    val allActivitiesOrdered: List<UnitActivity> = units.flatMap { it.activities }

    fun findActivity(activityId: String): UnitActivity? =
        allActivitiesOrdered.firstOrNull { it.id == activityId }

    fun isActivityUnlocked(activityId: String, completedIds: Set<String>): Boolean {
        val idx = allActivitiesOrdered.indexOfFirst { it.id == activityId }
        if (idx <= 0) return idx == 0
        val previousId = allActivitiesOrdered[idx - 1].id
        return previousId in completedIds
    }

    fun isUnitUnlocked(unitNumber: Int, completedIds: Set<String>): Boolean {
        val unit = units.firstOrNull { it.number == unitNumber } ?: return false
        val firstActivity = unit.activities.firstOrNull() ?: return false
        return isActivityUnlocked(firstActivity.id, completedIds)
    }

    fun isUnitCompleted(unit: LearnUnit, completedIds: Set<String>): Boolean {
        return unit.activities.all { it.id in completedIds }
    }

    fun nextActivityForUnit(unit: LearnUnit, completedIds: Set<String>): UnitActivity {
        return unit.activities.firstOrNull { it.id !in completedIds && isActivityUnlocked(it.id, completedIds) }
            ?: unit.activities.first()
    }
}
