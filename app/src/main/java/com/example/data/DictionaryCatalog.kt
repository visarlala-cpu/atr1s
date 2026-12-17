package com.example.data

data class DictionaryTerm(
    val id: String,
    val term: String,
    val subjectId: String,
    val subjectName: String,
    val emoji: String,
    val definition: String,
    val example: String,
    val colorHex: Long
)

object DictionaryCatalog {
    val terms: List<DictionaryTerm> = listOf(
        DictionaryTerm(
            id = "t1",
            term = "Thyesa (Fraction)",
            subjectId = "matematike",
            subjectName = "Matematikë",
            emoji = "🍕",
            definition = "Pjesë e një të plote ose e një grupi. Numëruesi tregon sa pjesë marrim, emëruesi tregon në sa pjesë të barabarta është ndarë e plotë.",
            example = "Nëse ndajmë një pica në 4 pjesë dhe hamë 3, kemi ngrënë 3/4 e picës.",
            colorHex = 0xFF1D4ED8
        ),
        DictionaryTerm(
            id = "t2",
            term = "Shumëzimi",
            subjectId = "matematike",
            subjectName = "Matematikë",
            emoji = "✖️",
            definition = "Mbledhja e përsëritur e të njëjtit numër disa herë.",
            example = "4 × 3 është e barabartë me 4 + 4 + 4 = 12.",
            colorHex = 0xFF1D4ED8
        ),
        DictionaryTerm(
            id = "t3",
            term = "Perimetri",
            subjectId = "matematike",
            subjectName = "Matematikë",
            emoji = "📐",
            definition = "Shuma e gjatësive të të gjitha brinjëve të një figuri gjeometrike.",
            example = "Një katror me brinjë 5 cm ka perimetrin 5 + 5 + 5 + 5 = 20 cm.",
            colorHex = 0xFF1D4ED8
        ),
        DictionaryTerm(
            id = "t4",
            term = "Folja",
            subjectId = "gjuhe_shqipe",
            subjectName = "Gjuhë Shqipe",
            emoji = "🏃",
            definition = "Fjala që tregon veprim, gjendje ose ngjarje në fjali.",
            example = "Te fjalia 'Nxënësi lexon libër', fjala 'lexon' është folja.",
            colorHex = 0xFF15803D
        ),
        DictionaryTerm(
            id = "t5",
            term = "Mbiemri",
            subjectId = "gjuhe_shqipe",
            subjectName = "Gjuhë Shqipe",
            emoji = "🎨",
            definition = "Fjala që tregon cilësi të emrit dhe përgjigjet në pyetjen 'cili/cila/cilët/cilat?'.",
            example = "Te 'Mollë e kuqe', mbiemri 'e kuqe' tregon cilësinë e mollës.",
            colorHex = 0xFF15803D
        ),
        DictionaryTerm(
            id = "t6",
            term = "Qarku Elektrik",
            subjectId = "dituri_natyre",
            subjectName = "Dituri Natyre",
            emoji = "💡",
            definition = "Rruga e mbyllur në të cilën kalon rryma elektrike për të ndezur llambën ose vënë në punë pajisjen.",
            example = "Bateria, telat përcjellës dhe llamba formojnë një qark elektrik të thjeshtë.",
            colorHex = 0xFF0369A1
        ),
        DictionaryTerm(
            id = "t7",
            term = "Fotosinteza",
            subjectId = "dituri_natyre",
            subjectName = "Dituri Natyre",
            emoji = "🌿",
            definition = "Procesi gjatë të cilit bimët prodhojnë ushqimin e lor duke përdorur dritën e diellit, ujin dhe dioksidin e karbonit.",
            example = "Falë fotosintezës, bimët çlirojnë oksigjen në ajër.",
            colorHex = 0xFF0369A1
        ),
        DictionaryTerm(
            id = "t8",
            term = "Ilirët",
            subjectId = "histori",
            subjectName = "Histori",
            emoji = "🛡️",
            definition = "Populli i lashtë që banonte në trojet tona stërgjyshore në Ballkanin Perëndimor.",
            example = "Ilirët ishin detarë të zotë, luftëtarë të guximshëm dhe krijuan mbretëri të fuqishme.",
            colorHex = 0xFFB45309
        ),
        DictionaryTerm(
            id = "t9",
            term = "Kushtetuta",
            subjectId = "qytetari",
            subjectName = "E Edukim Qytetar",
            emoji = "📜",
            definition = "Ligji kryesor dhe më i rëndësishëm i një shteti, që përcakton të drejtat dhe detyrat e qytetarëve.",
            example = "Çdo fëmijë ka të drejtë për arsimim të garantuar me ligj.",
            colorHex = 0xFF7E22CE
        ),
        DictionaryTerm(
            id = "t10",
            term = "Algoritmi (TIK)",
            subjectId = "tik",
            subjectName = "TIK",
            emoji = "🤖",
            definition = "Vargu i udhëzimeve ose hapave të qartë që ndiqen hap pas hapi për të zgjidhur një problem ose detyrë.",
            example = "Recepti i gatimit është një algoritëm me hapa të numëruar.",
            colorHex = 0xFF4338CA
        )
    )
}
