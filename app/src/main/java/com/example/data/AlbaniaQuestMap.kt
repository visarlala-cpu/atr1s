package com.example.data

import androidx.compose.ui.graphics.Color

data class AlbaniaMapStop(
    val id: String,
    val order: Int,
    val city: String,
    val landmark: String,
    val region: String,
    val emoji: String,
    val requiredLessons: Int,
    val treasureStars: Long,
    val funFact: String,
    val challengeNote: String,
    val recommendedSubjectId: String,
    val accentColor: Color
)

object AlbaniaQuestCatalog {
    val stops: List<AlbaniaMapStop> = listOf(
        AlbaniaMapStop(
            id = "map_shkoder",
            order = 1,
            city = "Shkodër",
            landmark = "Kalaja e Rozafës & Liqeni",
            region = "Veri-Perëndim",
            emoji = "🏰",
            requiredLessons = 0,
            treasureStars = 10L,
            funFact = "Kalaja e Rozafës ngrihet mbi një kodër shkëmbore ku bashkohen tre lumenj: Buna, Drini dhe Kiri!",
            challengeNote = "Zbulimi i parë i udhëtimit tënd nëpër Shqipëri.",
            recommendedSubjectId = "histori",
            accentColor = Color(0xFF0284C7)
        ),
        AlbaniaMapStop(
            id = "map_valbone",
            order = 2,
            city = "Valbonë",
            landmark = "Alpet Shqiptare",
            region = "Tropojë • Veri",
            emoji = "🏔️",
            requiredLessons = 1,
            treasureStars = 10L,
            funFact = "Lugina e Valbonës është një Park Kombëtar me maja të larta mbi 2 500 metra dhe ujëra të kristaltë.",
            challengeNote = "Përfundo 1 mësim për të ngjitur majat e Alpeve!",
            recommendedSubjectId = "dituri_natyre",
            accentColor = Color(0xFF059669)
        ),
        AlbaniaMapStop(
            id = "map_kruje",
            order = 3,
            city = "Krujë",
            landmark = "Kalaja e Skënderbeut",
            region = "Shqipëria e Mesme",
            emoji = "🛡️",
            requiredLessons = 3,
            treasureStars = 10L,
            funFact = "Nga kjo kala, heroi ynë kombëtar Gjergj Kastrioti Skënderbeu drejtoi mbrojtjen për 25 vite!",
            challengeNote = "Përfundo 3 mësime për të hapur portën e Krujës.",
            recommendedSubjectId = "histori",
            accentColor = Color(0xFFB91C1C)
        ),
        AlbaniaMapStop(
            id = "map_tirane",
            order = 4,
            city = "Tiranë",
            landmark = "Sheshi Skënderbej & Piramida",
            region = "Kryeqyteti",
            emoji = "🏛️",
            requiredLessons = 5,
            treasureStars = 10L,
            funFact = "Tirana është kryeqyteti i Shqipërisë dhe ka qendra inovacioni ku fëmijët mësojnë kodim dhe robotikë!",
            challengeNote = "Përfundo 5 mësime për të mbërritur në kryeqytet.",
            recommendedSubjectId = "tik",
            accentColor = Color(0xFF7C3AED)
        ),
        AlbaniaMapStop(
            id = "map_durres",
            order = 5,
            city = "Durrës",
            landmark = "Amfiteatri Antik & Deti Adriatik",
            region = "Bregdeti Perëndimor",
            emoji = "🏛️",
            requiredLessons = 8,
            treasureStars = 10L,
            funFact = "Amfiteatri i Durrësit është një nga më të mëdhenjtë në Ballkan dhe ruan mozaikë mbi 2 000-vjeçarë.",
            challengeNote = "Përfundo 8 mësime për të eksploruar bregdetin e Adriatikut.",
            recommendedSubjectId = "art_pamor",
            accentColor = Color(0xFF0EA5E9)
        ),
        AlbaniaMapStop(
            id = "map_berat",
            order = 6,
            city = "Berat",
            landmark = "Qyteti i Një mbi Një Dritareve",
            region = "Shqipëria Qendrore",
            emoji = "🏘️",
            requiredLessons = 12,
            treasureStars = 10L,
            funFact = "Berati është pasuri e UNESCO-s dhe ruan Kodikët e lashtë që dëshmojnë kulturën tonë të shkruar.",
            challengeNote = "Përfundo 12 mësime për të vizituar qytetin e UNESCO-s.",
            recommendedSubjectId = "gjuhe_shqipe",
            accentColor = Color(0xFFD97706)
        ),
        AlbaniaMapStop(
            id = "map_korce",
            order = 7,
            city = "Korçë",
            landmark = "Mësonjëtorja e Parë Shqipe",
            region = "Jug-Lindje",
            emoji = "📚",
            requiredLessons = 16,
            treasureStars = 10L,
            funFact = "Më 7 Mars 1887 në Korçë u hap shkolla e parë laike shqipe, prandaj 7 Marsi është Dita e Mësuesit!",
            challengeNote = "Përfundo 16 mësime për të ndezur pishtarin e dijes.",
            recommendedSubjectId = "qytetari",
            accentColor = Color(0xFF2563EB)
        ),
        AlbaniaMapStop(
            id = "map_vlore",
            order = 8,
            city = "Vlorë",
            landmark = "Sheshi i Flamurit & Sazani",
            region = "Takimi i Dy Deteve",
            emoji = "🦅",
            requiredLessons = 20,
            treasureStars = 10L,
            funFact = "Më 28 Nëntor 1912 në Vlorë u shpall Pavarësia e Shqipërisë nga Ismail Qemali!",
            challengeNote = "Përfundo 20 mësime për të arritur te takimi i dy deteve.",
            recommendedSubjectId = "muzike",
            accentColor = Color(0xFFDC2626)
        ),
        AlbaniaMapStop(
            id = "map_gjirokaster",
            order = 9,
            city = "Gjirokastër",
            landmark = "Qyteti i Gurtë & Kalaja",
            region = "Lugina e Drinos",
            emoji = "🪨",
            requiredLessons = 26,
            treasureStars = 15L,
            funFact = "Gjirokastra njihet për çatitë me pllaka guri dhe Festivalin Folklorik Kombëtar me iso-polifoni!",
            challengeNote = "Përfundo 26 mësime për të zbuluar qytetin e gurtë.",
            recommendedSubjectId = "matematike",
            accentColor = Color(0xFF475569)
        ),
        AlbaniaMapStop(
            id = "map_butrint",
            order = 10,
            city = "Butrint",
            landmark = "Parku Kombëtar & Teatri Antik",
            region = "Jugu i Shqipërisë",
            emoji = "🏺",
            requiredLessons = 32,
            treasureStars = 20L,
            funFact = "Butrinti bashkon natyrën e lagunës me rrënojat ilire, romake e mesjetare — një kurorë e trashëgimisë!",
            challengeNote = "Përfundo 32 mësime për të kompletuar gjithë Shqipërinë!",
            recommendedSubjectId = "anglisht",
            accentColor = Color(0xFF16A34A)
        )
    )
}
