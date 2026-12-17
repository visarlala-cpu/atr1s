package com.example.data

enum class StickerSet(
    val id: String,
    val title: String,
    val emoji: String,
    val accentHex: Long,
    val bgHex: Long
) {
    ALBANIA(
        id = "albania",
        title = "Thesaret e Shqipërisë",
        emoji = "🇦🇱",
        accentHex = 0xFFDC2626,
        bgHex = 0xFFFEE2E2
    ),
    SCIENCE(
        id = "science",
        title = "Shkencë & Hapësirë",
        emoji = "🔭",
        accentHex = 0xFF2563EB,
        bgHex = 0xFFDBEAFE
    ),
    ANIMALS(
        id = "animals",
        title = "Kafshë & Natyrë",
        emoji = "🦁",
        accentHex = 0xFF15803D,
        bgHex = 0xFFDCFCE7
    ),
    CHAMPIONS(
        id = "champions",
        title = "Kampionët e Dijes",
        emoji = "🏆",
        accentHex = 0xFF7C3AED,
        bgHex = 0xFFEDE9FE
    )
}

enum class StickerRarity(
    val label: String,
    val badgeHex: Long,
    val textHex: Long
) {
    COMMON("I Zakonshëm", 0xFFE2E8F0, 0xFF334155),
    RARE("I Rrallë", 0xFFBAE6FD, 0xFF0369A1),
    EPIC("Epik", 0xFFE9D5FF, 0xFF6D28D9),
    LEGENDARY("Legjendar", 0xFFFEF08A, 0xFFB45309)
}

data class StickerItem(
    val id: String,
    val title: String,
    val emoji: String,
    val set: StickerSet,
    val rarity: StickerRarity,
    val costStars: Long,
    val funFact: String,
    val tiltDeg: Float
)

object StickerCatalog {
    const val MYSTERY_PACK_COST = 15L
    const val SET_COMPLETION_BONUS = 15L

    val stickers: List<StickerItem> = listOf(
        // Set 1: Thesaret e Shqipërisë
        StickerItem(
            id = "stk_alb_eagle",
            title = "Shqiponja Krenare",
            emoji = "🦅",
            set = StickerSet.ALBANIA,
            rarity = StickerRarity.LEGENDARY,
            costStars = 30L,
            funFact = "Shqiponja dykrenare është simboli i flamurit tonë kombëtar!",
            tiltDeg = -3f
        ),
        StickerItem(
            id = "stk_alb_castle",
            title = "Kalaja e Rozafës",
            emoji = "🏰",
            set = StickerSet.ALBANIA,
            rarity = StickerRarity.RARE,
            costStars = 15L,
            funFact = "Ndodhet mbi një kodër shkëmbore pranë qytetit të Shkodrës.",
            tiltDeg = 2.5f
        ),
        StickerItem(
            id = "stk_alb_mountains",
            title = "Alpet Shqiptare",
            emoji = "🏔️",
            set = StickerSet.ALBANIA,
            rarity = StickerRarity.COMMON,
            costStars = 10L,
            funFact = "Maja e Jezercës (2 694 m) është maja më e lartë e Alpeve tona!",
            tiltDeg = -2f
        ),
        StickerItem(
            id = "stk_alb_sea",
            title = "Bregdeti Jon",
            emoji = "🏖️",
            set = StickerSet.ALBANIA,
            rarity = StickerRarity.COMMON,
            costStars = 8L,
            funFact = "Deti Jon dallohet për ujërat e kaltër dhe plazhet shkëmbore.",
            tiltDeg = 3f
        ),
        StickerItem(
            id = "stk_alb_olive",
            title = "Ulliri Mijëvjeçar",
            emoji = "🫒",
            set = StickerSet.ALBANIA,
            rarity = StickerRarity.RARE,
            costStars = 14L,
            funFact = "Shqipëria ka pemë ulliri që jetojnë prej qindra vitesh!",
            tiltDeg = -2.5f
        ),
        StickerItem(
            id = "stk_alb_theater",
            title = "Teatri i Butrintit",
            emoji = "🏛️",
            set = StickerSet.ALBANIA,
            rarity = StickerRarity.EPIC,
            costStars = 22L,
            funFact = "Butrinti është pasuri botërore e mbrojtur nga UNESCO!",
            tiltDeg = 2f
        ),

        // Set 2: Shkencë & Hapësirë
        StickerItem(
            id = "stk_sci_rocket",
            title = "Raketa Kuantike",
            emoji = "🚀",
            set = StickerSet.SCIENCE,
            rarity = StickerRarity.EPIC,
            costStars = 24L,
            funFact = "Një raketë duhet të arrijë 40 000 km/orë për t'u shkëputur nga Toka!",
            tiltDeg = 3.5f
        ),
        StickerItem(
            id = "stk_sci_saturn",
            title = "Planeti Saturn",
            emoji = "🪐",
            set = StickerSet.SCIENCE,
            rarity = StickerRarity.RARE,
            costStars = 16L,
            funFact = "Unazat e Saturnit përbëhen nga miliarda copa akulli e shkëmbi!",
            tiltDeg = -3f
        ),
        StickerItem(
            id = "stk_sci_microscope",
            title = "Mikroskopi",
            emoji = "🔬",
            set = StickerSet.SCIENCE,
            rarity = StickerRarity.COMMON,
            costStars = 10L,
            funFact = "Na ndihmon të shohim qeliza dhe mikrobe shumë të vogla për syrin.",
            tiltDeg = 2f
        ),
        StickerItem(
            id = "stk_sci_magnet",
            title = "Magneti Super",
            emoji = "🧲",
            set = StickerSet.SCIENCE,
            rarity = StickerRarity.COMMON,
            costStars = 8L,
            funFact = "Çdo magnet ka dy pole: Veri dhe Jug, që tërhiqen mes tyre.",
            tiltDeg = -2.5f
        ),
        StickerItem(
            id = "stk_sci_atom",
            title = "Energjia e Atomit",
            emoji = "⚛️",
            set = StickerSet.SCIENCE,
            rarity = StickerRarity.EPIC,
            costStars = 22L,
            funFact = "Gjithçka që shohim rreth nesh përbëhet nga atome të imta!",
            tiltDeg = 2.5f
        ),
        StickerItem(
            id = "stk_sci_astronaut",
            title = "Astronauti Hënor",
            emoji = "🧑‍🚀",
            set = StickerSet.SCIENCE,
            rarity = StickerRarity.LEGENDARY,
            costStars = 35L,
            funFact = "Në Hënë pesha jote është 6 herë më e vogël se në Tokë!",
            tiltDeg = -2f
        ),

        // Set 3: Kafshë & Natyrë
        StickerItem(
            id = "stk_ani_lion",
            title = "Luani Mbretëror",
            emoji = "🦁",
            set = StickerSet.ANIMALS,
            rarity = StickerRarity.EPIC,
            costStars = 20L,
            funFact = "Ulërima e luanit mund të dëgjohet deri në 8 kilometra larg!",
            tiltDeg = -2.5f
        ),
        StickerItem(
            id = "stk_ani_dolphin",
            title = "Delfini Kërcyes",
            emoji = "🐬",
            set = StickerSet.ANIMALS,
            rarity = StickerRarity.RARE,
            costStars = 14L,
            funFact = "Delfinët komunikojnë me njëri-tjetrin me bilbilime unike!",
            tiltDeg = 3f
        ),
        StickerItem(
            id = "stk_ani_owl",
            title = "Bufi i Diturisë",
            emoji = "🦉",
            set = StickerSet.ANIMALS,
            rarity = StickerRarity.RARE,
            costStars = 15L,
            funFact = "Bufi mund ta kthejë kokën gati 270 gradë pa lëvizur trupin!",
            tiltDeg = -2f
        ),
        StickerItem(
            id = "stk_ani_butterfly",
            title = "Flutura e Artë",
            emoji = "🦋",
            set = StickerSet.ANIMALS,
            rarity = StickerRarity.COMMON,
            costStars = 8L,
            funFact = "Fluturat i ndiejnë shijet e luleve me anë të këmbëve të tyre!",
            tiltDeg = 2.5f
        ),
        StickerItem(
            id = "stk_ani_turtle",
            title = "Breshka e Detit",
            emoji = "🐢",
            set = StickerSet.ANIMALS,
            rarity = StickerRarity.COMMON,
            costStars = 10L,
            funFact = "Breshkat detare udhëtojnë mijëra kilometra dhe kthehen në të njëjtin plazh.",
            tiltDeg = -3f
        ),
        StickerItem(
            id = "stk_ani_unicorn",
            title = "Njëbrirëshi i Kopshtit",
            emoji = "🦄",
            set = StickerSet.ANIMALS,
            rarity = StickerRarity.LEGENDARY,
            costStars = 32L,
            funFact = "Stikeri më i rrallë i kopshtit për dashamirësit e natyrës!",
            tiltDeg = 2f
        ),

        // Set 4: Kampionët e Dijes
        StickerItem(
            id = "stk_cmp_crown",
            title = "Kurora e Kuizit",
            emoji = "👑",
            set = StickerSet.CHAMPIONS,
            rarity = StickerRarity.LEGENDARY,
            costStars = 35L,
            funFact = "U jepet kampionëve që zgjidhin kuize me pasion çdo ditë!",
            tiltDeg = -2f
        ),
        StickerItem(
            id = "stk_cmp_trophy",
            title = "Kupa e Klasës së 4-t",
            emoji = "🏆",
            set = StickerSet.CHAMPIONS,
            rarity = StickerRarity.EPIC,
            costStars = 25L,
            funFact = "Simboli i këmbënguljes dhe i punës së palodhur!",
            tiltDeg = 2.5f
        ),
        StickerItem(
            id = "stk_cmp_palette",
            title = "Paleta Kreative",
            emoji = "🎨",
            set = StickerSet.CHAMPIONS,
            rarity = StickerRarity.COMMON,
            costStars = 10L,
            funFact = "Tre ngjyrat bazë (e kuqe, e verdhë, blu) krijojnë çdo ngjyrë tjetër!",
            tiltDeg = -3f
        ),
        StickerItem(
            id = "stk_cmp_music",
            title = "Nota e Artë",
            emoji = "🎵",
            set = StickerSet.CHAMPIONS,
            rarity = StickerRarity.COMMON,
            costStars = 8L,
            funFact = "Shtatë notat muzikore janë: Do, Re, Mi, Fa, Sol, La, Si!",
            tiltDeg = 3f
        ),
        StickerItem(
            id = "stk_cmp_abacus",
            title = "Gjeniu i Matematikës",
            emoji = "🧮",
            set = StickerSet.CHAMPIONS,
            rarity = StickerRarity.RARE,
            costStars = 16L,
            funFact = "Numëruesi (abakusi) është përdorur për llogaritje mbi 2 000 vjet më parë!",
            tiltDeg = -2f
        ),
        StickerItem(
            id = "stk_cmp_book",
            title = "Libri i Artë",
            emoji = "📖",
            set = StickerSet.CHAMPIONS,
            rarity = StickerRarity.RARE,
            costStars = 14L,
            funFact = "Leximi 15 minuta në ditë pasuron fjalorin dhe imagjinatën!",
            tiltDeg = 2f
        )
    )

    fun findById(id: String): StickerItem? = stickers.firstOrNull { it.id == id }

    fun bySet(set: StickerSet): List<StickerItem> = stickers.filter { it.set == set }
}
