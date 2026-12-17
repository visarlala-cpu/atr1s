package com.example.data

enum class WordSubjectTag(val id: String, val label: String, val emoji: String) {
    SHQIP("shqip", "Gjuhë Shqipe", "🇦🇱"),
    ANGLISHT("anglisht", "Anglisht", "🇬🇧"),
    HISTORI("histori", "Histori & Natyrë", "🏛️")
}

data class WordPuzzleItem(
    val id: String,
    val word: String,
    val clue: String,
    val hint: String,
    val subject: WordSubjectTag
)

object WordPuzzleCatalog {
    val puzzles: List<WordPuzzleItem> = listOf(
        // Gjuhë Shqipe
        WordPuzzleItem("w_shq_1", "SHQIPONJA", "Zogu krenar me dy krena në flamurin tonë kombëtar.", "Fillon me SH...", WordSubjectTag.SHQIP),
        WordPuzzleItem("w_shq_2", "FJALOR", "Libri ku gjejmë kuptimin dhe drejtshkrimin e fjalëve.", "Ka 6 shkronja...", WordSubjectTag.SHQIP),
        WordPuzzleItem("w_shq_3", "POEZI", "Krijim letrar me vargje dhe rimë që lexohet me ndjenjë.", "Naim Frashëri shkroi shumë...", WordSubjectTag.SHQIP),
        WordPuzzleItem("w_shq_4", "ATDHEU", "Vendi ku kemi lindur dhe ku jeton populli ynë.", "Shqipëria është ... ynë!", WordSubjectTag.SHQIP),
        WordPuzzleItem("w_shq_5", "ALFABET", "Tërësia e 36 shkronjave të gjuhës sonë.", "U miratua në Manastir...", WordSubjectTag.SHQIP),
        WordPuzzleItem("w_shq_6", "LIBRARI", "Vendi plot rafte me libra ku lexojmë ose blejmë libra.", "Fillon me LIB...", WordSubjectTag.SHQIP),
        WordPuzzleItem("w_shq_7", "PERENDIM", "Ana e horizontit ku fshihet dielli në mbrëmje.", "E kundërta e lindjes...", WordSubjectTag.SHQIP),

        // Anglisht
        WordPuzzleItem("w_eng_1", "RAINBOW", "Harku me 7 ngjyra në qiell pas shiut (anglisht).", "Rain + bow = ...", WordSubjectTag.ANGLISHT),
        WordPuzzleItem("w_eng_2", "TEACHER", "Personi që na mëson dhe na ndihmon në shkollë (anglisht).", "Mësues/e në anglisht...", WordSubjectTag.ANGLISHT),
        WordPuzzleItem("w_eng_3", "PLANET", "Trup qiellor si Toka ose Marsi që rrotullohet rreth Diellit.", "Earth is a ...", WordSubjectTag.ANGLISHT),
        WordPuzzleItem("w_eng_4", "LIBRARY", "Biblioteka e shkollës ose e qytetit në gjuhën angleze.", "Fillon me LIB...", WordSubjectTag.ANGLISHT),
        WordPuzzleItem("w_eng_5", "MORNING", "Koha e ditës kur zgjohemi dhe hamë mëngjes (anglisht).", "Good ...!", WordSubjectTag.ANGLISHT),
        WordPuzzleItem("w_eng_6", "MOUNTAIN", "Mal i lartë me majë drejt reve (anglisht).", "Korabi is a high ...", WordSubjectTag.ANGLISHT),
        WordPuzzleItem("w_eng_7", "SCIENCE", "Lënda e eksperimenteve, fizikës dhe natyrës (anglisht).", "Fillon me SCI...", WordSubjectTag.ANGLISHT),

        // Histori & Natyrë
        WordPuzzleItem("w_his_1", "ILIRET", "Paraardhësit tanë të lashtë që banonin në Ballkan.", "Mbreti Agron udhëhoqi ...", WordSubjectTag.HISTORI),
        WordPuzzleItem("w_his_2", "KRUJA", "Qyteti me kalanë e famshme ku luftoi Skënderbeu.", "Kalaja e ...", WordSubjectTag.HISTORI),
        WordPuzzleItem("w_his_3", "VLORA", "Qyteti bregdetar ku u shpall Pavarësia më 28 Nëntor.", "Ismail Qemali ngriti flamurin në ...", WordSubjectTag.HISTORI),
        WordPuzzleItem("w_his_4", "MAGNET", "Objekti që tërheq hekurin dhe ka polin Veri e Jug.", "Përdoret edhe te busulla...", WordSubjectTag.HISTORI),
        WordPuzzleItem("w_his_5", "OKSIGJEN", "Gazi i pastër që prodhojnë pemët dhe që e thithim.", "Bimët e çlirojnë gjatë ditës...", WordSubjectTag.HISTORI),
        WordPuzzleItem("w_his_6", "THYESA", "Numër matematikor me numërues dhe emërues, si 1/2.", "Përfaqëson pjesën e një të tëre...", WordSubjectTag.HISTORI),
        WordPuzzleItem("w_his_7", "BUTRINT", "Qytet antik me teatër të vjetër në jug të Shqipërisë.", "Mbrohet nga UNESCO...", WordSubjectTag.HISTORI)
    )
}

data class TimeEraChallenge(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class TimeEraStop(
    val id: String,
    val eraLabel: String,
    val yearLabel: String,
    val title: String,
    val emoji: String,
    val accentHex: Long,
    val bgHex: Long,
    val story: String,
    val keyFigures: String,
    val artifactFact: String,
    val rewardStars: Long,
    val challenge: TimeEraChallenge
)

object TimeMachineCatalog {
    val eras: List<TimeEraStop> = listOf(
        TimeEraStop(
            id = "era_iliria",
            eraLabel = "Epoka 1",
            yearLabel = "300 p.e.s.",
            title = "Iliria e Lashtë",
            emoji = "🏛️",
            accentHex = 0xFFB45309,
            bgHex = 0xFFFEF3C7,
            story = "Mijëra vjet më parë, paraardhësit tanë ilirët ndërtuan qytete të fortifikuara me gurë të mëdhenj si Shkodra, Durrësi, Apolonia dhe Butrinti. Ata njiheshin si detarë të shkathtë dhe ndërtues të anijeve të shpejta 'liburna'.",
            keyFigures = "Mbreti Agron • Mbretëresha Teuta • Mbreti Genti",
            artifactFact = "Anijet ilire 'liburna' ishin kaq të shpejta sa më vonë u kopjuan nga e gjithë bota mesdhetare!",
            rewardStars = 5L,
            challenge = TimeEraChallenge(
                question = "Si quheshin anijet e shpejta me të cilat lundronin ilirët e lashtë?",
                options = listOf("Liburna", "Titanik", "Nëndetëse"),
                correctIndex = 0,
                explanation = "Ilirët ndërtuan anijet e lehta e të shpejta 'liburna' për lundrim në Adriatik e Jon."
            )
        ),
        TimeEraStop(
            id = "era_skenderbeu",
            eraLabel = "Epoka 2",
            yearLabel = "1443–1468",
            title = "Epoka e Skënderbeut",
            emoji = "🛡️",
            accentHex = 0xFFDC2626,
            bgHex = 0xFFFEE2E2,
            story = "Më 28 Nëntor 1443, Gjergj Kastrioti Skënderbeu u kthye në Krujë dhe ngriti flamurin me shqiponjën dykrenare. Më 2 Mars 1444 ai bashkoi principatat shqiptare në Besëlidhjen e Lezhës duke mbrojtur lirinë për 25 vjet.",
            keyFigures = "Gjergj Kastrioti Skënderbeu • Lekë Dukagjini",
            artifactFact = "Përkrenarja e Skënderbeut me kokën e dhisë së egër simbolizon vigjilencën në majat e maleve.",
            rewardStars = 5L,
            challenge = TimeEraChallenge(
                question = "Ku u mbajt kuvendi historik që bashkoi principatat shqiptare më 2 Mars 1444?",
                options = listOf("Në Berat", "Në Lezhë", "Në Sarandë"),
                correctIndex = 1,
                explanation = "Besëlidhja e Lezhës bashkoi fisnikët shqiptarë nën udhëheqjen e Skënderbeut."
            )
        ),
        TimeEraStop(
            id = "era_rilindja",
            eraLabel = "Epoka 3",
            yearLabel = "1887–1908",
            title = "Rilindja & Mësonjëtorja",
            emoji = "📜",
            accentHex = 0xFF2563EB,
            bgHex = 0xFFDBEAFE,
            story = "Gjatë Rilindjes Kombëtare, atdhetarët punuan me penë dhe libra për të përhapur gjuhën shqipe. Më 7 Mars 1887 u hap në Korçë Mësonjëtorja e Parë Shqipe, dhe më 1908 Kongresi i Manastirit vendosi alfabetin me 36 shkronja.",
            keyFigures = "Naim Frashëri • Sami Frashëri • Pandeli Sotiri • Parashqevi Qiriazi",
            artifactFact = "7 Marsi festohet çdo vit si Dita e Mësuesit për nder të Mësonjëtores së Parë Shqipe!",
            rewardStars = 5L,
            challenge = TimeEraChallenge(
                question = "Në cilin qytet u hap Mësonjëtorja e Parë Shqipe më 7 Mars 1887?",
                options = listOf("Në Korçë", "Në Durrës", "Në Kukës"),
                correctIndex = 0,
                explanation = "Mësonjëtorja e Parë Shqipe u hap në Korçë, duke shënuar fillimin e arsimit në gjuhën amtare."
            )
        ),
        TimeEraStop(
            id = "era_pavaresia",
            eraLabel = "Epoka 4",
            yearLabel = "28 Nëntor 1912",
            title = "Shpallja e Pavarësisë",
            emoji = "🦅",
            accentHex = 0xFFBE123C,
            bgHex = 0xFFFFE4E6,
            story = "Pas përpjekjeve të gjata, delegatët nga të gjitha trevat shqiptare u mblodhën në Vlorë. Më 28 Nëntor 1912, Ismail Qemali dhe patriotët e tjerë shpallën Shqipërinë shtet të lirë e të pavarur dhe ngritën flamurin kombëtar.",
            keyFigures = "Ismail Qemali • Isa Boletini • Luigj Gurakuqi • Marigo Posio",
            artifactFact = "Marigo Posio qendisi me dorë flamurin e Pavarësisë që u valëvit në ballkonin e Vlorës.",
            rewardStars = 5L,
            challenge = TimeEraChallenge(
                question = "Kush e drejtoi qeverinë e parë shqiptare të Pavarësisë në Vlorë më 1912?",
                options = listOf("Ismail Qemali", "Pandeli Sotiri", "Mbreti Agron"),
                correctIndex = 0,
                explanation = "Ismail Qemali shpalli Pavarësinë e Shqipërisë më 28 Nëntor 1912 në Vlorë."
            )
        ),
        TimeEraStop(
            id = "era_sot",
            eraLabel = "Epoka 5",
            yearLabel = "Sot",
            title = "Shqipëria Moderne & Qytetaria",
            emoji = "🏙️",
            accentHex = 0xFF0F766E,
            bgHex = 0xFFCCFBF1,
            story = "Sot Shqipëria është një shtet demokratik ku fëmijët kanë të drejtën e arsimimit falas, lojës dhe kujdesit shëndetësor. Si qytetarë të vegjël të përgjegjshëm, ne mbrojmë natyrën, respektojmë rregullat dhe mësojmë teknologjinë e re.",
            keyFigures = "Nxënësit e Klasës së 4-t • Qytetarët e rinj të Shqipërisë",
            artifactFact = "Konventa për të Drejtat e Fëmijëve mbron të drejtën e çdo fëmije për të mësuar dhe u shprehur lirshëm!",
            rewardStars = 5L,
            challenge = TimeEraChallenge(
                question = "Cila është një përgjegjësi e rëndësishme e nxënësit si qytetar i ri?",
                options = listOf(
                    "Të hedhë mbeturinat kudo",
                    "Të respektojë rregullat, shokët dhe të mbrojë mjedisin",
                    "Të mos dëgjojë askënd në shkollë"
                ),
                correctIndex = 1,
                explanation = "Qytetari i mirë respekton të tjerët, zbaton rregullat dhe kujdeset për mjedisin."
            )
        )
    )
}
