package com.aibuddy.domain.practice

import com.aibuddy.data.mode.RoleplayScenario
import com.aibuddy.ui.components.TutorCharacter

enum class PracticeCategory(
    val labelId: String,
    val labelEn: String
) {
    INTRODUCTION("Perkenalan", "Introduction"),
    FREE_TOPICS("Topik Bebas", "Free Topics"),
    MAKING_FRIENDS("Teman Baru", "Making New Friends"),
    STRANGERS("Obrolan Kasual", "Chat with Strangers"),
    HANGOUTS("Nongkrong", "Group Hangouts"),
    CAREER_TRAVEL("Karier & Travel", "Career & Travel")
}

data class PracticeScenarioItem(
    val id: String,
    val category: PracticeCategory,
    val tutor: TutorCharacter,
    val titleId: String,
    val titleEn: String,
    val userRoleId: String,
    val userRoleEn: String,
    val buddyRoleId: String,
    val buddyRoleEn: String,
    val contextPrompt: String,
    val openingLineEn: String
) {
    fun toRoleplayScenario(isIndonesian: Boolean): RoleplayScenario {
        return RoleplayScenario(
            title = if (isIndonesian) titleId else titleEn,
            userRole = if (isIndonesian) userRoleId else userRoleEn,
            buddyRole = if (isIndonesian) buddyRoleId else buddyRoleEn,
            contextDescription = contextPrompt,
            tutorId = tutor.id
        )
    }
}

object PracticeCatalog {

    val allScenarios: List<PracticeScenarioItem> = listOf(
        // 1. Introduction
        PracticeScenarioItem(
            id = "intro_about_you",
            category = PracticeCategory.INTRODUCTION,
            tutor = TutorCharacter.SHAFIA,
            titleId = "Perkenalan: Ceritakan tentang dirimu",
            titleEn = "Introduction: Let's know about you",
            userRoleId = "Dirimu sendiri",
            userRoleEn = "Yourself",
            buddyRoleId = "Teman baru",
            buddyRoleEn = "New friend",
            contextPrompt = "A warm first-time self-introduction conversation. Ask about the user's background, interests, and daily life one question at a time.",
            openingLineEn = "Hi! Nice to meet you. Tell me a little bit about yourself, what do you usually do every day?"
        ),

        // 2. Free Topics
        PracticeScenarioItem(
            id = "free_hobbies",
            category = PracticeCategory.FREE_TOPICS,
            tutor = TutorCharacter.SHAFIA,
            titleId = "Hobi & Waktu Luang",
            titleEn = "Hobbies",
            userRoleId = "Pencerita hobi",
            userRoleEn = "Hobby enthusiast",
            buddyRoleId = "Teman ngobrol",
            buddyRoleEn = "Curious friend",
            contextPrompt = "Relaxed chat about favorite hobbies, weekend activities, and skills the user enjoys or wants to learn.",
            openingLineEn = "Hey! What do you love doing in your free time lately?"
        ),
        PracticeScenarioItem(
            id = "free_movies",
            category = PracticeCategory.FREE_TOPICS,
            tutor = TutorCharacter.OLIVE,
            titleId = "Film & Serial",
            titleEn = "Movies & Shows",
            userRoleId = "Penonton film",
            userRoleEn = "Movie fan",
            buddyRoleId = "Teman diskusi film",
            buddyRoleEn = "Film buddy",
            contextPrompt = "Casual discussion about favorite movies, series, genres, and why certain stories stand out.",
            openingLineEn = "Watched anything good recently? Tell me about a movie or series you really liked."
        ),
        PracticeScenarioItem(
            id = "free_friends",
            category = PracticeCategory.FREE_TOPICS,
            tutor = TutorCharacter.KEVIN,
            titleId = "Teman & Pertemanan",
            titleEn = "Friends",
            userRoleId = "Dirimu sendiri",
            userRoleEn = "Yourself",
            buddyRoleId = "Sahabat akrab",
            buddyRoleEn = "Close friend",
            contextPrompt = "Friendly conversation about close friends, memorable moments together, and what makes a good friendship.",
            openingLineEn = "Who is someone you always enjoy hanging out with, and how did you two meet?"
        ),
        PracticeScenarioItem(
            id = "free_daily_routine",
            category = PracticeCategory.FREE_TOPICS,
            tutor = TutorCharacter.SHAFIA,
            titleId = "Rutinitas Harian",
            titleEn = "Daily Routine",
            userRoleId = "Dirimu sendiri",
            userRoleEn = "Yourself",
            buddyRoleId = "Teman pagi",
            buddyRoleEn = "Morning buddy",
            contextPrompt = "Everyday conversation about morning habits, work or study schedules, and evening wind-down routines.",
            openingLineEn = "Walk me through your typical day. Are you more of a morning person or a night owl?"
        ),

        // 3. Making New Friends
        PracticeScenarioItem(
            id = "friends_community",
            category = PracticeCategory.MAKING_FRIENDS,
            tutor = TutorCharacter.SHAFIA,
            titleId = "Kenalan di acara komunitas",
            titleEn = "Meeting someone at a community event",
            userRoleId = "Peserta acara",
            userRoleEn = "Event attendee",
            buddyRoleId = "Peserta ramah",
            buddyRoleEn = "Friendly attendee",
            contextPrompt = "You just met at a local community meetup or workshop during the break. Start warm small talk and find shared interests.",
            openingLineEn = "Hi there! Are you enjoying the event so far? It is my first time joining this community."
        ),
        PracticeScenarioItem(
            id = "friends_gym",
            category = PracticeCategory.MAKING_FRIENDS,
            tutor = TutorCharacter.KEVIN,
            titleId = "Ngobrol pertama di gym",
            titleEn = "Making a first move at the gym",
            userRoleId = "Member gym",
            userRoleEn = "Gym member",
            buddyRoleId = "Partner latihan",
            buddyRoleEn = "Workout regular",
            contextPrompt = "Casual friendly chat near the water station at a gym between workout sets. Discuss fitness goals and routines.",
            openingLineEn = "Hey! Great workout today. Do you usually train here around this time?"
        ),
        PracticeScenarioItem(
            id = "friends_neighbor",
            category = PracticeCategory.MAKING_FRIENDS,
            tutor = TutorCharacter.KEVIN,
            titleId = "Ngobrol dengan tetangga baru",
            titleEn = "Striking up chat with a neighbor",
            userRoleId = "Tetangga baru",
            userRoleEn = "New neighbor",
            buddyRoleId = "Tetangga sebelah",
            buddyRoleEn = "Next-door neighbor",
            contextPrompt = "You bump into your neighbor in the hallway or front yard. Exchange greetings and ask about the neighborhood.",
            openingLineEn = "Oh hey! You just moved in next door, right? Welcome to the neighborhood!"
        ),
        PracticeScenarioItem(
            id = "friends_after_trip",
            category = PracticeCategory.MAKING_FRIENDS,
            tutor = TutorCharacter.OLIVE,
            titleId = "Sapa lagi setelah liburan",
            titleEn = "Following up after a trip",
            userRoleId = "Teman perjalanan",
            userRoleEn = "Travel companion",
            buddyRoleId = "Teman baru dari trip",
            buddyRoleEn = "Trip friend",
            contextPrompt = "Catching up a week after returning from a group trip. Share favorite highlights, food, and photos.",
            openingLineEn = "Hey! It was so fun traveling together last week. What was your favorite moment from the trip?"
        ),

        // 4. Chat with Strangers
        PracticeScenarioItem(
            id = "strangers_cafe",
            category = PracticeCategory.STRANGERS,
            tutor = TutorCharacter.OLIVE,
            titleId = "Ngobrol santai di kafe",
            titleEn = "Chatting with a stranger at a cafe",
            userRoleId = "Pengunjung kafe",
            userRoleEn = "Cafe visitor",
            buddyRoleId = "Pengunjung meja sebelah",
            buddyRoleEn = "Fellow cafe regular",
            contextPrompt = "Polite, natural small talk at a cozy neighborhood cafe about coffee recommendations or a book/laptop nearby.",
            openingLineEn = "Excuse me, that iced coffee looks really good! What did you order?"
        ),
        PracticeScenarioItem(
            id = "strangers_park",
            category = PracticeCategory.STRANGERS,
            tutor = TutorCharacter.SHAFIA,
            titleId = "Jalan santai di taman",
            titleEn = "Taking a walk in the park",
            userRoleId = "Pejalan kaki",
            userRoleEn = "Park walker",
            buddyRoleId = "Pengunjung taman",
            buddyRoleEn = "Friendly passerby",
            contextPrompt = "Light outdoor conversation on a sunny afternoon in a city park about weather, jogging, or relaxing spots.",
            openingLineEn = "What a lovely afternoon for a walk! Do you come to this park often?"
        ),
        PracticeScenarioItem(
            id = "strangers_coffee_line",
            category = PracticeCategory.STRANGERS,
            tutor = TutorCharacter.OLIVE,
            titleId = "Antre di kedai kopi ramai",
            titleEn = "Waiting in line at a busy coffee shop",
            userRoleId = "Pembeli di antrean",
            userRoleEn = "Customer in line",
            buddyRoleId = "Orang di depan antrean",
            buddyRoleEn = "Person in line",
            contextPrompt = "Short, witty small talk while waiting in a long morning coffee queue.",
            openingLineEn = "Whoa, this line is huge today! Is their signature latte really worth the wait?"
        ),
        PracticeScenarioItem(
            id = "strangers_rideshare",
            category = PracticeCategory.STRANGERS,
            tutor = TutorCharacter.KEVIN,
            titleId = "Ngobrol dengan driver ojol/taksi",
            titleEn = "Chatting with a rideshare driver",
            userRoleId = "Penumpang",
            userRoleEn = "Passenger",
            buddyRoleId = "Pengemudi ramah",
            buddyRoleEn = "Friendly driver",
            contextPrompt = "Everyday small talk during a ride across town about traffic, local food spots, and destination.",
            openingLineEn = "Hop in! Traffic looks pretty light right now. Heading to work or meeting friends?"
        ),

        // 5. Group Hangouts
        PracticeScenarioItem(
            id = "hangout_lifestyle",
            category = PracticeCategory.HANGOUTS,
            tutor = TutorCharacter.KEVIN,
            titleId = "Gaya Hidup & Kebiasaan",
            titleEn = "Lifestyle",
            userRoleId = "Teman diskusi",
            userRoleEn = "Friend",
            buddyRoleId = "Teman nongkrong",
            buddyRoleEn = "Hangout friend",
            contextPrompt = "Discussing work-life balance, sleep habits, productivity, and healthy routines over drinks with friends.",
            openingLineEn = "I have been trying to build healthier habits lately. How do you usually balance work and rest?"
        ),
        PracticeScenarioItem(
            id = "hangout_dinner",
            category = PracticeCategory.HANGOUTS,
            tutor = TutorCharacter.OLIVE,
            titleId = "Makan malam bareng teman",
            titleEn = "Dinner out with friends",
            userRoleId = "Tamu makan malam",
            userRoleEn = "Dinner guest",
            buddyRoleId = "Teman satu meja",
            buddyRoleEn = "Friend at dinner",
            contextPrompt = "Lively dinner table conversation ordering dishes to share, commenting on flavors, and catching up.",
            openingLineEn = "Everything on this menu sounds amazing! Should we order a few dishes to share?"
        ),
        PracticeScenarioItem(
            id = "hangout_restaurant",
            category = PracticeCategory.HANGOUTS,
            tutor = TutorCharacter.OLIVE,
            titleId = "Memilih restoran bareng",
            titleEn = "Deciding which restaurant to go to",
            userRoleId = "Teman diskusi",
            userRoleEn = "Friend",
            buddyRoleId = "Teman yang lagi lapar",
            buddyRoleEn = "Hungry friend",
            contextPrompt = "Negotiating politely with a friend to decide between Indonesian, Japanese, or Italian food for dinner.",
            openingLineEn = "I am starving! Are you in the mood for ramen, pizza, or something spicy tonight?"
        ),
        PracticeScenarioItem(
            id = "hangout_getaway",
            category = PracticeCategory.HANGOUTS,
            tutor = TutorCharacter.OLIVE,
            titleId = "Rencana liburan akhir pekan",
            titleEn = "Planning a weekend getaway",
            userRoleId = "Perencana trip",
            userRoleEn = "Trip planner",
            buddyRoleId = "Teman liburan",
            buddyRoleEn = "Travel buddy",
            contextPrompt = "Planning a short weekend escape together: deciding destination (beach vs mountains), budget, and itinerary.",
            openingLineEn = "We really need a weekend break! Would you rather head to the beach or stay in the cool mountains?"
        ),

        // 6. Career & Travel
        PracticeScenarioItem(
            id = "career_interview",
            category = PracticeCategory.CAREER_TRAVEL,
            tutor = TutorCharacter.KEVIN,
            titleId = "Wawancara Kerja",
            titleEn = "Job Interview",
            userRoleId = "Kandidat pelamar",
            userRoleEn = "Job candidate",
            buddyRoleId = "Pewawancara HR",
            buddyRoleEn = "Hiring manager",
            contextPrompt = "Realistic yet supportive job interview practice. Ask one standard interview question at a time and follow up naturally.",
            openingLineEn = "Thanks for coming in today! To start off, could you tell me a bit about yourself and your strengths?"
        ),
        PracticeScenarioItem(
            id = "career_office_talk",
            category = PracticeCategory.CAREER_TRAVEL,
            tutor = TutorCharacter.SHAFIA,
            titleId = "Obrolan Santai di Kantor",
            titleEn = "Office Small Talk",
            userRoleId = "Rekan kerja",
            userRoleEn = "Colleague",
            buddyRoleId = "Teman satu tim",
            buddyRoleEn = "Teammate",
            contextPrompt = "Friendly Monday morning small talk at the office pantry before a meeting starts.",
            openingLineEn = "Good morning! How was your weekend? Ready for the big week ahead?"
        ),
        PracticeScenarioItem(
            id = "travel_hotel",
            category = PracticeCategory.CAREER_TRAVEL,
            tutor = TutorCharacter.OLIVE,
            titleId = "Check-in Hotel",
            titleEn = "Hotel Check-in",
            userRoleId = "Tamu hotel",
            userRoleEn = "Hotel guest",
            buddyRoleId = "Resepsionis hotel",
            buddyRoleEn = "Hotel receptionist",
            contextPrompt = "Polite hotel front-desk check-in simulation covering reservation details, breakfast hours, Wi-Fi, and room requests.",
            openingLineEn = "Good evening and welcome to Horizon Hotel! Do you have a reservation under your name?"
        ),
        PracticeScenarioItem(
            id = "travel_airport",
            category = PracticeCategory.CAREER_TRAVEL,
            tutor = TutorCharacter.KEVIN,
            titleId = "Imigrasi Bandara",
            titleEn = "Airport Immigration",
            userRoleId = "Wisatawan",
            userRoleEn = "Traveler",
            buddyRoleId = "Petugas imigrasi",
            buddyRoleEn = "Immigration officer",
            contextPrompt = "Clear, realistic airport passport control conversation about purpose of visit, length of stay, and accommodation.",
            openingLineEn = "Hello, passport please. What is the purpose of your visit, and how long will you be staying?"
        )
    )

    fun byCategory(category: PracticeCategory?): List<PracticeScenarioItem> {
        if (category == null) return allScenarios
        return allScenarios.filter { it.category == category }
    }

    fun groupedByCategory(): Map<PracticeCategory, List<PracticeScenarioItem>> {
        return PracticeCategory.entries.associateWith { cat ->
            allScenarios.filter { it.category == cat }
        }
    }

    fun findById(id: String?): PracticeScenarioItem? {
        if (id.isNullOrBlank()) return null
        return allScenarios.firstOrNull { it.id == id }
    }
}
