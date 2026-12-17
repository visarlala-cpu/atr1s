package com.example.data

// 1. Planetarium & Sistemi Diellor
data class PlanetInfo(
    val id: String,
    val name: String,
    val emoji: String,
    val orbitRadiusRatio: Float,
    val sizeDp: Float,
    val speedFactor: Float,
    val colorHex: Long,
    val secondaryHex: Long,
    val hasRings: Boolean = false,
    val temperature: String,
    val moonsLabel: String,
    val funFact: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val rewardStars: Long = 4L
)

object PlanetariumCatalog {
    val planets: List<PlanetInfo> = listOf(
        PlanetInfo(
            id = "merkuri",
            name = "Mërkuri",
            emoji = "☿️",
            orbitRadiusRatio = 0.22f,
            sizeDp = 12f,
            speedFactor = 2.6f,
            colorHex = 0xFF94A3B8,
            secondaryHex = 0xFF64748B,
            temperature = "430°C ditën / -180°C natën",
            moonsLabel = "0 hëna",
            funFact = "Mërkuri është planeti më i vogël dhe më i afërti me Diellin. Një vit atje zgjat vetëm 88 ditë të Tokës!",
            question = "Sa ditë të Tokës zgjat një vit (një rrotullim rreth Diellit) në Mërkur?",
            options = listOf("88 ditë", "365 ditë", "10 ditë"),
            correctIndex = 0
        ),
        PlanetInfo(
            id = "aferdita",
            name = "Afërdita",
            emoji = "🌕",
            orbitRadiusRatio = 0.31f,
            sizeDp = 16f,
            speedFactor = 2.0f,
            colorHex = 0xFFF59E0B,
            secondaryHex = 0xFFFDE68A,
            temperature = "465°C (më i nxehti!)",
            moonsLabel = "0 hëna",
            funFact = "Afërdita rrotullohet në drejtim të kundërt me planetët e tjerë dhe shkëlqen më fort në qiellin e mbrëmjes.",
            question = "Cili është planeti më i nxehtë i Sistemit Diellor për shkak të reve të dendura?",
            options = listOf("Marsi", "Afërdita", "Jupiteri"),
            correctIndex = 1
        ),
        PlanetInfo(
            id = "toka",
            name = "Toka",
            emoji = "🌍",
            orbitRadiusRatio = 0.41f,
            sizeDp = 18f,
            speedFactor = 1.6f,
            colorHex = 0xFF2563EB,
            secondaryHex = 0xFF22C55E,
            temperature = "15°C mesatare",
            moonsLabel = "1 hënë",
            funFact = "Toka është planeti i tretë nga Dielli dhe i vetmi ku dimë se ka ujë të lëngshëm në sipërfaqe dhe jetë.",
            question = "Çfarë e mbron Tokën dhe mban ajrin që ne thithim?",
            options = listOf("Atmosfera", "Unazat e akullit", "Krateret"),
            correctIndex = 0
        ),
        PlanetInfo(
            id = "marsi",
            name = "Marsi",
            emoji = "🔴",
            orbitRadiusRatio = 0.51f,
            sizeDp = 15f,
            speedFactor = 1.28f,
            colorHex = 0xFFEF4444,
            secondaryHex = 0xFFB91C1C,
            temperature = "-63°C mesatare",
            moonsLabel = "2 hëna (Fobos & Deimos)",
            funFact = "Marsi quhet 'Planeti i Kuq' sepse dheu i tij ka shumë oksid hekuri. Atje ndodhet mali më i lartë, Olympus Mons!",
            question = "Pse Marsi duket me ngjyrë të kuqërremtë?",
            options = listOf("Sepse ka oqeane të kuqe", "Nga pluhuri me hekur të ndryshkur", "Sepse është pranë Diellit"),
            correctIndex = 1
        ),
        PlanetInfo(
            id = "jupiteri",
            name = "Jupiteri",
            emoji = "🟠",
            orbitRadiusRatio = 0.63f,
            sizeDp = 28f,
            speedFactor = 0.92f,
            colorHex = 0xFFD97706,
            secondaryHex = 0xFFFED7AA,
            temperature = "-110°C",
            moonsLabel = "95 hëna",
            funFact = "Jupiteri është planeti gjigant më i madh! Stuhia e tij e madhe e kuqe është më e madhe se e gjithë Toka.",
            question = "Cili është planeti më i madh i Sistemit tonë Diellor?",
            options = listOf("Saturni", "Toka", "Jupiteri"),
            correctIndex = 2
        ),
        PlanetInfo(
            id = "saturni",
            name = "Saturni",
            emoji = "🪐",
            orbitRadiusRatio = 0.74f,
            sizeDp = 24f,
            speedFactor = 0.72f,
            colorHex = 0xFFEAB308,
            secondaryHex = 0xFFFEF08A,
            hasRings = true,
            temperature = "-140°C",
            moonsLabel = "146 hëna",
            funFact = "Saturni njihet për unazat e tij madhështore të përbëra nga miliarda copa akulli dhe shkëmbinjsh.",
            question = "Nga çfarë përbëhen kryesisht unazat vezulluese të Saturnit?",
            options = listOf("Akull dhe shkëmbinj", "Retë e shiut", "Zjarr i verdhë"),
            correctIndex = 0
        ),
        PlanetInfo(
            id = "urani",
            name = "Urani",
            emoji = "🩵",
            orbitRadiusRatio = 0.84f,
            sizeDp = 20f,
            speedFactor = 0.56f,
            colorHex = 0xFF06B6D4,
            secondaryHex = 0xFFA5F3FC,
            temperature = "-195°C",
            moonsLabel = "28 hëna",
            funFact = "Urani rrotullohet i shtrirë anash si një fuçi që rrokulliset dhe ka ngjyrë blu të akullt nga gazi metan.",
            question = "Çfarë veçorie të çuditshme ka rrotullimi i Uranit?",
            options = listOf("Nuk rrotullohet fare", "Rrotullohet i anuar anash", "Ndërron vend me Tokën"),
            correctIndex = 1
        ),
        PlanetInfo(
            id = "neptuni",
            name = "Neptuni",
            emoji = "🔵",
            orbitRadiusRatio = 0.94f,
            sizeDp = 19f,
            speedFactor = 0.44f,
            colorHex = 0xFF3B82F6,
            secondaryHex = 0xFF1D4ED8,
            temperature = "-200°C",
            moonsLabel = "16 hëna",
            funFact = "Neptuni është planeti më i largët nga Dielli dhe ka erërat më të shpejta në Sistemin Diellor!",
            question = "Cili planet ndodhet më larg Diellit dhe ka erërat më të forta?",
            options = listOf("Neptuni", "Mërkuri", "Afërdita"),
            correctIndex = 0
        )
    )
}

// 2. Qyteti Ekologjik & Ndërtuesi i Natyrës
data class EcoStructureItem(
    val id: String,
    val title: String,
    val emoji: String,
    val airBoost: Int,
    val energyBoost: Int,
    val joyBoost: Int,
    val tip: String
)

data class EcoQuizChallenge(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val rewardStars: Long = 4L
)

object EcoCityCatalog {
    val structures: List<EcoStructureItem> = listOf(
        EcoStructureItem("tree", "Pyll Pishash", "🌲", 18, 0, 14, "Pemët thithin dioksidin e karbonit dhe prodhojnë oksigjen të pastër."),
        EcoStructureItem("solar", "Panel Diellor", "☀️", 10, 24, 10, "Energjia e diellit është e pastër, e rinovueshme dhe nuk ndot ajrin."),
        EcoStructureItem("wind", "Turbinë Ere", "🌬️", 12, 26, 10, "Era rrotullon fletët e turbinës dhe prodhon elektricitet pa tym."),
        EcoStructureItem("recycle", "Qendër Riciklimi", "♻️", 16, 6, 14, "Ndarja e letrës, plastikës dhe qelqit kursen burimet e natyrës."),
        EcoStructureItem("garden", "Kopsht me Bletë", "🌻", 14, 0, 20, "Lulet dhe bletët ndihmojnë pjalmimin dhe mbajnë ekosistemin gjallë."),
        EcoStructureItem("bike", "Shteg Biçikletash", "🚲", 20, 4, 16, "Biçikleta ul trafikun e makinave dhe na mban të shëndetshëm.")
    )

    val challenges: List<EcoQuizChallenge> = listOf(
        EcoQuizChallenge(
            id = "eco_q1",
            question = "Cila burim energjie NUK ndot ajrin e qytetit?",
            options = listOf("Qymyri", "Dielli dhe Era", "Nafta"),
            correctIndex = 1,
            explanation = "Energjia diellore dhe e erës janë energji të gjelbra e të pastra!"
        ),
        EcoQuizChallenge(
            id = "eco_q2",
            question = "Çfarë prodhojnë pemët kur marrin dritën e diellit dhe ujin?",
            options = listOf("Oksigjen të pastër", "Tym", "Plastikë"),
            correctIndex = 0,
            explanation = "Përmes fotosintezës, pemët pastrojnë ajrin dhe lëshojnë oksigjen."
        ),
        EcoQuizChallenge(
            id = "eco_q3",
            question = "Ku duhet t'i hedhim shishet plastike që të riciklohen?",
            options = listOf("Në lumë", "Në koshin e plastikës për riciklim", "Në bar"),
            correctIndex = 1,
            explanation = "Riciklimi mbron lumenjtë, kafshët dhe tokën nga mbeturinat."
        ),
        EcoQuizChallenge(
            id = "eco_q4",
            question = "Si mund të kursejmë ujin në shtëpi çdo ditë?",
            options = listOf("Duke e lënë rubinetin hapur", "Duke e mbyllur rubinetin kur lajmë dhëmbët", "Duke hedhur letër në lavaman"),
            correctIndex = 1,
            explanation = "Mbyllja e rubinetit kursen dhjetëra litra ujë çdo ditë!"
        )
    )

    fun findStructure(id: String): EcoStructureItem? = structures.firstOrNull { it.id == id }
}

// 3. Peshorja Magjike e Thyesave & Gjeometria
data class FractionPiece(
    val id: String,
    val label: String,
    val numerator: Int,
    val denominator: Int,
    val colorHex: Long
) {
    val value: Float get() = numerator.toFloat() / denominator.toFloat()
}

data class FractionBalanceLevel(
    val id: String,
    val title: String,
    val targetLabel: String,
    val targetNumerator: Int,
    val targetDenominator: Int,
    val hint: String
) {
    val targetValue: Float get() = targetNumerator.toFloat() / targetDenominator.toFloat()
}

data class GeometryPuzzle(
    val id: String,
    val shapeName: String,
    val shapeSides: Int,
    val sideLengthsCm: List<Int>,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val tip: String
)

object FractionGeoCatalog {
    val pieces: List<FractionPiece> = listOf(
        FractionPiece("p_1_2", "1/2", 1, 2, 0xFF3B82F6),
        FractionPiece("p_1_4", "1/4", 1, 4, 0xFF10B981),
        FractionPiece("p_1_3", "1/3", 1, 3, 0xFFF59E0B),
        FractionPiece("p_1_6", "1/6", 1, 6, 0xFF8B5CF6),
        FractionPiece("p_1_8", "1/8", 1, 8, 0xFFEC4899)
    )

    val balanceLevels: List<FractionBalanceLevel> = listOf(
        FractionBalanceLevel("fb1", "Barazo Gjysmën", "1/2", 1, 2, "Dy çerekë (1/4 + 1/4) bëjnë 1/2!"),
        FractionBalanceLevel("fb2", "Tre Çerekë", "3/4", 3, 4, "Bashko 1/2 me 1/4 për të formuar 3/4."),
        FractionBalanceLevel("fb3", "Një e Plotë", "1 (4/4)", 1, 1, "Provo 1/2 + 1/2 ose 1/2 + 1/4 + 1/4!"),
        FractionBalanceLevel("fb4", "Dy të Tretat", "2/3", 2, 3, "Mund të përdorësh dy 1/3 ose 1/3 + 1/6 + 1/6."),
        FractionBalanceLevel("fb5", "Pesë të Tetat", "5/8", 5, 8, "1/2 është e barabartë me 4/8. Shto dhe 1/8!")
    )

    val geometryPuzzles: List<GeometryPuzzle> = listOf(
        GeometryPuzzle(
            id = "geo1",
            shapeName = "Katrori",
            shapeSides = 4,
            sideLengthsCm = listOf(6, 6, 6, 6),
            question = "Një katror ka çdo brinjë 6 cm. Sa është perimetri i tij?",
            options = listOf("12 cm", "24 cm", "36 cm"),
            correctIndex = 1,
            tip = "Perimetri i katrorit = 4 × brinjën = 4 × 6 = 24 cm."
        ),
        GeometryPuzzle(
            id = "geo2",
            shapeName = "Trekëndëshi Barabrinjës",
            shapeSides = 3,
            sideLengthsCm = listOf(5, 5, 5),
            question = "Trekëndëshi barabrinjës ka brinjët nga 5 cm. Sa është perimetri?",
            options = listOf("15 cm", "10 cm", "20 cm"),
            correctIndex = 0,
            tip = "5 cm + 5 cm + 5 cm = 15 cm."
        ),
        GeometryPuzzle(
            id = "geo3",
            shapeName = "Drejtkëndëshi",
            shapeSides = 4,
            sideLengthsCm = listOf(8, 4, 8, 4),
            question = "Drejtkëndëshi ka gjatësi 8 cm dhe gjerësi 4 cm. Sa është sipërfaqja e tij?",
            options = listOf("24 cm²", "32 cm²", "12 cm²"),
            correctIndex = 1,
            tip = "Sipërfaqja = gjatësia × gjerësia = 8 × 4 = 32 cm²."
        ),
        GeometryPuzzle(
            id = "geo4",
            shapeName = "Gjashtëkëndëshi",
            shapeSides = 6,
            sideLengthsCm = listOf(4, 4, 4, 4, 4, 4),
            question = "Sa brinjë dhe sa kulme ka një gjashtëkëndësh (si hualli i bletës)?",
            options = listOf("5 brinjë", "6 brinjë dhe 6 kulme", "8 brinjë"),
            correctIndex = 1,
            tip = "Emri 'gjashtëkëndësh' tregon se ka 6 brinjë dhe 6 kënde!"
        )
    )
}

// 4. Ishulli i Thesarit & Busulla
data class TreasureIslandQuest(
    val id: String,
    val title: String,
    val emoji: String,
    val startX: Int,
    val startY: Int,
    val targetX: Int,
    val targetY: Int,
    val obstacles: Set<Pair<Int, Int>>,
    val clue: String,
    val fact: String,
    val rewardStars: Long = 5L
)

object TreasureIslandCatalog {
    const val GRID_SIZE = 6

    val quests: List<TreasureIslandQuest> = listOf(
        TreasureIslandQuest(
            id = "isle_1",
            title = "Gjiri i Palmave",
            emoji = "🌴",
            startX = 1,
            startY = 4,
            targetX = 4,
            targetY = 2,
            obstacles = setOf(2 to 3, 3 to 4),
            clue = "Nisu nga (1, 4). Shko 3 hapa në Lindje (→) dhe 2 hapa në Veri (↑)!",
            fact = "Në hartë, Veriu është gjithmonë lart, Jugu poshtë, Lindja djathtas dhe Perëndimi majtas."
        ),
        TreasureIslandQuest(
            id = "isle_2",
            title = "Shkëmbi i Shqiponjës",
            emoji = "🪨",
            startX = 0,
            startY = 1,
            targetX = 4,
            targetY = 4,
            obstacles = setOf(2 to 1, 2 to 2, 4 to 2),
            clue = "Thesari fshihet në koordinatën (X=4, Y=4). Shmangu shkëmbinjve!",
            fact = "Koordinatat (X, Y) tregojnë kolonën (horizontalisht) dhe rreshtin (vertikalisht)."
        ),
        TreasureIslandQuest(
            id = "isle_3",
            title = "Laguna e Kaltër",
            emoji = "🐬",
            startX = 5,
            startY = 5,
            targetX = 1,
            targetY = 1,
            obstacles = setOf(3 to 5, 3 to 3, 2 to 2, 1 to 3),
            clue = "Udhëto drejt Veriperëndimit deri te pika (1, 1) ku pushojnë delfinët!",
            fact = "Detarët e lashtë përdornin busullën magnetike sepse gjilpëra drejtohet drejt Veriut."
        ),
        TreasureIslandQuest(
            id = "isle_4",
            title = "Vullkani i Artë",
            emoji = "🌋",
            startX = 2,
            startY = 5,
            targetX = 5,
            targetY = 0,
            obstacles = setOf(3 to 4, 4 to 3, 3 to 1, 5 to 2),
            clue = "Shko deri në cepin Verilindor (5, 0) duke kaluar mespërmes ishullit!",
            fact = "Verilindja ndodhet midis Veriut dhe Lindjes në rozën e erërave të busullës."
        )
    )
}

// 5. Teatri i Përrallave & Skena e Animuar
data class TheaterBackdrop(
    val id: String,
    val title: String,
    val emoji: String,
    val skyTopHex: Long,
    val skyBottomHex: Long,
    val groundHex: Long,
    val accentHex: Long
)

data class TheaterActorTemplate(
    val id: String,
    val name: String,
    val emoji: String,
    val defaultLine: String
)

object StoryTheaterCatalog {
    val backdrops: List<TheaterBackdrop> = listOf(
        TheaterBackdrop("castle", "Kështjella e Krujës", "🏰", 0xFF38BDF8, 0xFFBAE6FD, 0xFF4ADE80, 0xFFB45309),
        TheaterBackdrop("forest", "Pylli Magjik", "🌲", 0xFF065F46, 0xFF34D399, 0xFF15803D, 0xFFFDE047),
        TheaterBackdrop("ocean", "Deti Jon & Anija", "⛵", 0xFF0284C7, 0xFF7DD3FC, 0xFF0369A1, 0xFFFBBF24),
        TheaterBackdrop("space", "Stacioni Hapësinor", "🚀", 0xFF0F172A, 0xFF312E81, 0xFF475569, 0xFF38BDF8)
    )

    val actors: List<TheaterActorTemplate> = listOf(
        TheaterActorTemplate("knight", "Kalorësi", "🛡️", "Mirë se vini në kalanë tonë të bukur!"),
        TheaterActorTemplate("fox", "Dhelpra e Zgjuar", "🦊", "Kam një enigmë matematikore për ty!"),
        TheaterActorTemplate("astronaut", "Astronauti", "🧑‍🚀", "Sot po fluturojmë drejt Saturnit!"),
        TheaterActorTemplate("owl", "Bufi Dijetar", "🦉", "Leximi të hap dritare të reja çdo ditë."),
        TheaterActorTemplate("unicorn", "Njëbrirëshi", "🦄", "Bashkë mund të krijojmë magji me dituri!"),
        TheaterActorTemplate("robot", "Roboti Pip", "🤖", "Beep-boop! Të gjitha llogaritë janë gati!")
    )

    val quickLines: List<String> = listOf(
        "Përshëndetje miq, gati për aventurë!",
        "Shikoni sa bukur shkëlqen qielli sot!",
        "Le të zgjidhim bashkë këtë mister!",
        "Bravo! Kjo ishte përgjigje e shkëlqyer!",
        "Hello friends! Let's learn English together!"
    )
}
