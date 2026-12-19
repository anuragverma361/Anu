package com.example.data

object CuratedCatalog {

    // Authorized / open-license HTTPS sample streams (Blender Foundation Creative Commons)
    private const val STREAM_BIG_BUCK_BUNNY =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    private const val STREAM_SINTEL =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
    private const val STREAM_TEARS_OF_STEEL =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
    private const val STREAM_ELEPHANTS_DREAM =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    private const val STREAM_SUBARU =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4"
    private const val STREAM_ESCAPES =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"

    const val DEMO_PROMO_CODE = "WELCOME50"

    val supportedLanguages = listOf(
        "All", "Hindi", "English", "Tamil", "Telugu", "Punjabi", "Marathi"
    )

    val defaultCategories: List<MediaCategory> = listOf(
        MediaCategory(id = "cat_trending", name = "Trending", kind = "ALL", sortOrder = 0),
        MediaCategory(id = "cat_scifi", name = "Sci-Fi", kind = "MOVIE", sortOrder = 1),
        MediaCategory(id = "cat_thriller", name = "Thriller", kind = "MOVIE", sortOrder = 2),
        MediaCategory(id = "cat_adventure", name = "Adventure", kind = "ALL", sortOrder = 3),
        MediaCategory(id = "cat_drama", name = "Drama", kind = "SERIES", sortOrder = 4),
        MediaCategory(id = "cat_kids", name = "Kids & Family", kind = "MOVIE", sortOrder = 5),
        MediaCategory(id = "cat_news", name = "Live & News", kind = "LIVE_TV", sortOrder = 6),
        MediaCategory(id = "cat_action", name = "Action", kind = "ALL", sortOrder = 7)
    )

    val defaultBanners: List<HeroBanner> = listOf(
        HeroBanner(
            id = "ban_orbit",
            title = "ORBIT DAWN",
            subtitle = "An Indian crew intercepts a mystery signal above Earth's horizon. 4K HDR • Hindi & English.",
            badge = "ANUFLIX ORIGINAL",
            ctaLabel = "Watch Now",
            contentId = "mov_orbit_dawn",
            posterKey = "hero_cosmos",
            sortOrder = 0
        ),
        HeroBanner(
            id = "ban_monsoon",
            title = "MONSOON NOIR",
            subtitle = "One rain-drenched night in Mumbai connects three detectives chasing a vanishing key.",
            badge = "TRENDING #1",
            ctaLabel = "Play Movie",
            contentId = "mov_monsoon_noir",
            posterKey = "poster_monsoon",
            sortOrder = 1
        ),
        HeroBanner(
            id = "ban_cyber",
            title = "NEON PROTOCOL",
            subtitle = "Season 2 is streaming now. Every corridor hides an encrypted memory.",
            badge = "WEB SERIES",
            ctaLabel = "Stream S2",
            contentId = "ser_neon_protocol",
            posterKey = "poster_cyber",
            sortOrder = 2
        )
    )

    val ottPlatforms: List<OttPlatform> = listOf(
        OttPlatform(
            id = "ott_netflix",
            name = "Netflix",
            tagline = "Global Originals & Hindi Hits",
            officialUrl = "https://www.netflix.com/in/",
            packageName = "com.netflix.mediaclient",
            accentHex = 0xFFE50914L,
            languages = "Hindi • English • Regional"
        ),
        OttPlatform(
            id = "ott_hotstar",
            name = "JioHotstar",
            tagline = "Live Cricket, Shows & Cinema",
            officialUrl = "https://www.hotstar.com/in",
            packageName = "in.startv.hotstar",
            accentHex = 0xFF1D4ED8L,
            languages = "Hindi • Tamil • Telugu • English"
        ),
        OttPlatform(
            id = "ott_prime",
            name = "Prime Video",
            tagline = "Blockbusters & Award Series",
            officialUrl = "https://www.primevideo.com/",
            packageName = "com.amazon.avod.thirdpartyclient",
            accentHex = 0xFF00A8E1L,
            languages = "Hindi • English • Multi-audio"
        ),
        OttPlatform(
            id = "ott_sonyliv",
            name = "SonyLIV",
            tagline = "Originals & Live Sports",
            officialUrl = "https://www.sonyliv.com/",
            packageName = "com.sonyliv",
            accentHex = 0xFFF59E0BL,
            languages = "Hindi • Marathi • Tamil"
        ),
        OttPlatform(
            id = "ott_zee5",
            name = "ZEE5",
            tagline = "Regional Cinema & Live TV",
            officialUrl = "https://www.zee5.com/",
            packageName = "com.graymatrix.did",
            accentHex = 0xFF9333EAL,
            languages = "Hindi • Punjabi • Bengali • Marathi"
        ),
        OttPlatform(
            id = "ott_youtube",
            name = "YouTube",
            tagline = "Free News, Trailers & Live",
            officialUrl = "https://www.youtube.com/",
            packageName = "com.google.android.youtube",
            accentHex = 0xFFFF0033L,
            languages = "All Indian Languages"
        )
    )

    val defaultMediaItems: List<MediaItem> = listOf(
        // --- MOVIES ---
        MediaItem(
            id = "mov_orbit_dawn",
            title = "Orbit Dawn",
            description = "When an orbital relay goes silent at sunrise, Commander Ananya leads a daring rescue mission above Earth.",
            contentType = ContentType.MOVIE.name,
            category = "Sci-Fi",
            language = "Hindi",
            maturityRating = MaturityRating.UA13.name,
            platformName = "ANUFLIX Originals",
            year = 2026L,
            rating = "4.9",
            durationLabel = "2h 14m",
            posterKey = "hero_cosmos",
            streamUrl = STREAM_TEARS_OF_STEEL,
            subtitleLanguages = listOf("Hindi", "English"),
            featured = true
        ),
        MediaItem(
            id = "mov_monsoon_noir",
            title = "Monsoon Noir",
            description = "In the glowing rain of futuristic Mumbai, a former journalist uncovers a syndicate rewriting the city's night sky.",
            contentType = ContentType.MOVIE.name,
            category = "Thriller",
            language = "Hindi",
            maturityRating = MaturityRating.UA16.name,
            platformName = "ANUFLIX Originals",
            year = 2026L,
            rating = "4.8",
            durationLabel = "2h 02m",
            posterKey = "poster_monsoon",
            streamUrl = STREAM_SINTEL,
            subtitleLanguages = listOf("Hindi", "English", "Marathi"),
            featured = true
        ),
        MediaItem(
            id = "mov_summit_call",
            title = "Call of the Himalaya",
            description = "Four friends trek across forgotten golden ridges to reunite a mountain village before the first winter storm.",
            contentType = ContentType.MOVIE.name,
            category = "Adventure",
            language = "Hindi",
            maturityRating = MaturityRating.U.name,
            platformName = "ANUFLIX Family",
            year = 2025L,
            rating = "4.7",
            durationLabel = "1h 54m",
            posterKey = "poster_himalaya",
            streamUrl = STREAM_ESCAPES,
            subtitleLanguages = listOf("Hindi", "English", "Punjabi"),
            featured = true
        ),
        MediaItem(
            id = "mov_forest_friends",
            title = "Bunny Tales",
            description = "A joyful animated classic adventure made for kids and family movie night, full of laughter and forest mischief.",
            contentType = ContentType.MOVIE.name,
            category = "Kids & Family",
            language = "Hindi",
            maturityRating = MaturityRating.U.name,
            platformName = "ANUFLIX Kids",
            year = 2025L,
            rating = "4.9",
            durationLabel = "10m Short",
            posterKey = "poster_himalaya",
            streamUrl = STREAM_BIG_BUCK_BUNNY,
            subtitleLanguages = listOf("Hindi", "English", "Tamil"),
            featured = false
        ),
        MediaItem(
            id = "mov_steel_horizon",
            title = "Steel Horizon",
            description = "An explosive sci-fi action thriller exploring human courage inside a besieged neon metropolis.",
            contentType = ContentType.MOVIE.name,
            category = "Action",
            language = "English",
            maturityRating = MaturityRating.UA16.name,
            platformName = "Prime Video (Link)",
            year = 2026L,
            rating = "4.6",
            durationLabel = "1h 48m",
            posterKey = "poster_cyber",
            streamUrl = STREAM_TEARS_OF_STEEL,
            deepLinkUrl = "https://www.primevideo.com/",
            subtitleLanguages = listOf("English", "Hindi", "Telugu"),
            featured = false
        ),
        MediaItem(
            id = "mov_deccan_rain",
            title = "Midnight Express",
            description = "A suspenseful overnight rail journey where every passenger carries a secret tied to a decade-old heist.",
            contentType = ContentType.MOVIE.name,
            category = "Thriller",
            language = "Telugu",
            maturityRating = MaturityRating.UA13.name,
            platformName = "JioHotstar (Link)",
            year = 2025L,
            rating = "4.7",
            durationLabel = "2h 18m",
            posterKey = "poster_monsoon",
            streamUrl = STREAM_SINTEL,
            deepLinkUrl = "https://www.hotstar.com/in",
            subtitleLanguages = listOf("Telugu", "Hindi", "English"),
            featured = false
        ),
        // --- WEB SERIES ---
        MediaItem(
            id = "ser_neon_protocol",
            title = "Neon Protocol",
            description = "A rogue systems architect races through encrypted digital corridors to save a city from total blackout.",
            contentType = ContentType.SERIES.name,
            category = "Sci-Fi",
            language = "Hindi",
            maturityRating = MaturityRating.UA16.name,
            platformName = "ANUFLIX Originals",
            year = 2026L,
            rating = "4.9",
            durationLabel = "8 Episodes",
            episodesLabel = "S2 • E1: Zero Hour",
            posterKey = "poster_cyber",
            streamUrl = STREAM_ELEPHANTS_DREAM,
            subtitleLanguages = listOf("Hindi", "English", "Tamil"),
            featured = true
        ),
        MediaItem(
            id = "ser_valley_echoes",
            title = "Echoes of Ladakh",
            description = "Intimate mountain stories celebrating music, resilience, and everyday heroes across northern India.",
            contentType = ContentType.SERIES.name,
            category = "Drama",
            language = "Hindi",
            maturityRating = MaturityRating.U.name,
            platformName = "ANUFLIX Originals",
            year = 2026L,
            rating = "4.8",
            durationLabel = "6 Episodes",
            episodesLabel = "S1 • E1: High Pass",
            posterKey = "poster_himalaya",
            streamUrl = STREAM_SUBARU,
            subtitleLanguages = listOf("Hindi", "English"),
            featured = false
        ),
        MediaItem(
            id = "ser_aura_nights",
            title = "Aura Nights",
            description = "Two crime-branch analysts decode midnight radio clues hidden across neon alleys and coastal ports.",
            contentType = ContentType.SERIES.name,
            category = "Thriller",
            language = "Tamil",
            maturityRating = MaturityRating.A.name,
            platformName = "Netflix (Link)",
            year = 2025L,
            rating = "4.7",
            durationLabel = "10 Episodes",
            episodesLabel = "S1 • E3: Wet Asphalt",
            posterKey = "poster_monsoon",
            streamUrl = STREAM_SINTEL,
            deepLinkUrl = "https://www.netflix.com/in/",
            subtitleLanguages = listOf("Tamil", "Hindi", "English"),
            featured = false
        ),
        MediaItem(
            id = "ser_starlight_kids",
            title = "Cloud Kingdom",
            description = "Gentle bedtime adventures teaching curiosity, teamwork, and kindness above the Himalayan clouds.",
            contentType = ContentType.SERIES.name,
            category = "Kids & Family",
            language = "English",
            maturityRating = MaturityRating.U.name,
            platformName = "ANUFLIX Kids",
            year = 2026L,
            rating = "4.8",
            durationLabel = "12 Episodes",
            episodesLabel = "S1 • E1: Paper Kite",
            posterKey = "hero_cosmos",
            streamUrl = STREAM_BIG_BUCK_BUNNY,
            subtitleLanguages = listOf("English", "Hindi"),
            featured = false
        ),
        // --- LIVE TV (Authorized Open Streams & Official Links) ---
        MediaItem(
            id = "live_anuflix_cinema",
            title = "ANUFLIX 24×7 Cinema",
            description = "Continuous authorized showcase of open-license sci-fi and adventure films in HD.",
            contentType = ContentType.LIVE_TV.name,
            category = "Live & News",
            language = "Hindi",
            maturityRating = MaturityRating.U.name,
            platformName = "LIVE • Ch 101",
            year = 2026L,
            rating = "LIVE",
            durationLabel = "HD Live",
            posterKey = "hero_cosmos",
            streamUrl = STREAM_TEARS_OF_STEEL,
            subtitleLanguages = listOf("Hindi", "English"),
            featured = true
        ),
        MediaItem(
            id = "live_kids_toon",
            title = "ANUFLIX Kids TV",
            description = "Non-stop family-safe cartoons and animated shorts with U-rated parental protection.",
            contentType = ContentType.LIVE_TV.name,
            category = "Kids & Family",
            language = "Hindi",
            maturityRating = MaturityRating.U.name,
            platformName = "LIVE • Ch 104",
            year = 2026L,
            rating = "LIVE",
            durationLabel = "Kids HD",
            posterKey = "poster_himalaya",
            streamUrl = STREAM_BIG_BUCK_BUNNY,
            subtitleLanguages = listOf("Hindi", "English"),
            featured = false
        ),
        MediaItem(
            id = "live_dd_news_link",
            title = "National News Hub",
            description = "Jump directly to authorized live news broadcasts via official YouTube Live streams.",
            contentType = ContentType.LIVE_TV.name,
            category = "Live & News",
            language = "Hindi",
            maturityRating = MaturityRating.U.name,
            platformName = "Official Stream • Ch 108",
            year = 2026L,
            rating = "LIVE",
            durationLabel = "24×7 News",
            posterKey = "poster_monsoon",
            streamUrl = STREAM_ESCAPES,
            deepLinkUrl = "https://www.youtube.com/results?search_query=live+hindi+news",
            subtitleLanguages = listOf("Hindi", "English"),
            featured = false
        ),
        MediaItem(
            id = "live_scifi_pulse",
            title = "Cyber Pulse HD",
            description = "Late-night futuristic anthology, tech documentaries, and electronic cinema previews.",
            contentType = ContentType.LIVE_TV.name,
            category = "Sci-Fi",
            language = "English",
            maturityRating = MaturityRating.UA13.name,
            platformName = "LIVE • Ch 112",
            year = 2026L,
            rating = "LIVE",
            durationLabel = "4K Feed",
            posterKey = "poster_cyber",
            streamUrl = STREAM_ELEPHANTS_DREAM,
            subtitleLanguages = listOf("English", "Hindi"),
            featured = false
        )
    )

    val demoSubtitles: List<SubtitleCue> = listOf(
        SubtitleCue(0, 6000, "Signal acquired from orbital station seven.", "ऑर्बिटल स्टेशन सात से सिग्नल मिल गया है।"),
        SubtitleCue(6001, 12000, "Visual lock on Earth's sunrise horizon.", "पृथ्वी के सूर्योदय क्षितिज पर विजुअल लॉक हो गया।"),
        SubtitleCue(12001, 18000, "Hold steady—entering the quiet zone now.", "स्थिर रहें—अब शांत क्षेत्र में प्रवेश कर रहे हैं।"),
        SubtitleCue(18001, 25000, "Remember, every voice on this channel matters.", "याद रखें, इस चैनल पर हर आवाज़ मायने रखती है।"),
        SubtitleCue(25001, 33000, "ANUFLIX OTT • Multi-language subtitle stream active.", "ANUFLIX OTT • बहुभाषी सबटाइटल स्ट्रीम सक्रिय है।")
    )
}
