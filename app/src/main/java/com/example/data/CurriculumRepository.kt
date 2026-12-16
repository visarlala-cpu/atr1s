package com.example.data

import androidx.compose.ui.graphics.Color

object CurriculumRepository {

    private val subjectCuriosities: Map<String, List<String>> = mapOf(
        "gjuhe_shqipe" to listOf(
            "Alfabeti i sotëm i gjuhës shqipe me 36 shkronja u miratua në Kongresin e Manastirit në vitin 1908!",
            "Gjuha shqipe është një nga gjuhët më të vjetra të Evropës dhe përbën një degë më vete në familjen indoevropiane.",
            "Fjala më e gjatë në fjalorin e gjuhës shqipe ka mbi 25 shkronja dhe formohet nga bashkimi i parashtesave dhe prapashtesave!",
            "Shkrimtari ynë i madh Naim Frashëri shkroi vjersha të mrekullueshme për fëmijë që lexohen edhe sot me dashuri.",
            "Në gjuhën shqipe çdo shkronjë lexohet ashtu siç shkruhet, prandaj drejtshkrimi i saj është shumë i rregullt!",
            "Fjalët e urta popullore shqiptare ruajnë mençurinë e gjyshërve tanë të transmetuar brez pas brezi."
        ),
        "matematike" to listOf(
            "Numri zero (0) u përdor për herë të parë si shifër e plotë në Indi më shumë se 1 500 vjet më parë!",
            "Bletët ndërtojnë hojet e mjaltit në formë gjashtëkëndëshi të rregullt sepse kjo formë mban më shumë mjaltë me më pak dyllë!",
            "Fjala 'matematikë' vjen nga greqishtja e lashtë 'máthema', që do të thotë 'njohuri, shkencë dhe të mësuar'.",
            "Nëse mbledh të gjithë numrat nga 1 deri në 100, shuma është gjithmonë 5 050!",
            "Trekëndëshi është forma gjeometrike më e fortë në ndërtim, prandaj përdoret te urat dhe kullat e larta.",
            "Një minutë ka 60 sekonda dhe një orë ka 60 minuta sepse babilonasit e lashtë përdornin sistemin me bazë 60!"
        ),
        "dituri_natyre" to listOf(
            "Skeleti i një njeriu të rritur ka 206 kocka, ndërsa kur lindim kemi rreth 270 kocka që bashkohen gradualisht!",
            "Uji është e vetmja lëndë në Tokë që gjendet natyrshëm në të tria gjendjet: akull (i ngurtë), ujë (i lëngët) dhe avull (i gaztë).",
            "Tingulli udhëton rreth 4 herë më shpejt në ujë sesa në ajër!",
            "Toka vetë sillet si një magnet gjigant me Polin e Veriut dhe Polin e Jugut, prandaj gjilpëra e busullës drejtohet nga Veriu.",
            "Një pemë e rritur prodhon oksigjen të mjaftueshëm për të mbajtur me frymë 2 deri në 4 njerëz çdo ditë!",
            "Rrufeja është një shkarkesë e fuqishme elektrike natyrore që nxeh ajrin rreth saj deri në 30 000 °C!"
        ),
        "histori" to listOf(
            "Ilirët njiheshin në botën e lashtë si detarë të zotë dhe ndërtues të anijeve të shpejta të quajtura 'liburna'.",
            "Kalaja e Krujës i rezistoi tre rrethimeve të mëdha të ushtrive osmane nën udhëheqjen e Gjergj Kastriotit Skënderbeut.",
            "Mësonjëtorja e Parë Shqipe u hap në Korçë më 7 Mars 1887 me mësuesin e parë Pandeli Sotiri.",
            "Qyteti antik i Butrintit është shpallur Pasuri Botërore e UNESCO-s që në vitin 1992 për vlerat e tij të rralla.",
            "Berati quhet 'Qyteti i një mbi një dritareve', ndërsa Gjirokastra njihet si 'Qyteti i gurtë'.",
            "Flamuri ynë kombëtar me shqiponjën dykrenare është një nga simbolet më të lashta në Evropë!"
        ),
        "qytetari" to listOf(
            "Konventa e OKB-së për të Drejtat e Fëmijëve u miratua më 20 Nëntor 1989 dhe mbron fëmijët në mbarë botën.",
            "Riciklimi i një kanaçeje të vetme alumini kursen energji të mjaftueshme për të mbajtur ndezur televizorin për 3 orë!",
            "Semafori i parë rrugor në botë u vendos në Londër në vitin 1868 për të rregulluar kalimin e karrocave dhe këmbësorëve.",
            "Vullnetarizmi dhe ndihma për të moshuarit ose shokët e klasës e bëjnë komunitetin më të lumtur dhe të sigurt.",
            "Kursimi i ujit duke mbyllur rubinetin kur lajmë dhëmbët kursen deri në 12 litra ujë në minutë!"
        ),
        "tik" to listOf(
            "Kompjuteri i parë elektronik i madh (ENIAC) peshonte rreth 30 tonë dhe zinte një dhomë të tërë!",
            "Fjala 'bug' (insekt) për gabimet në programim lindi në vitin 1947 kur një flutur e vogël hyri brenda një kompjuteri.",
            "Macja portokalli e programit Scratch është krijuar për t'i ndihmuar nxënësit të mësojnë kodimin duke luajtur.",
            "Një fjalëkalim i fortë ka të paktën 8 karaktere me shkronja të mëdha, të vogla, numra dhe simbole.",
            "Mausi i parë i kompjuterit u shpik në vitin 1964 dhe ishte i ndërtuar prej druri!"
        ),
        "anglisht" to listOf(
            "Anglishtja është gjuha zyrtare e aviacionit ndërkombëtar: të gjithë pilotët në botë komunikojnë në anglisht!",
            "Fjala 'alphabet' vjen nga dy shkronjat e para të alfabetit grek: Alpha dhe Beta.",
            "Në anglisht, fjala 'set' ka më shumë se 400 kuptime të ndryshme në fjalor!",
            "Shkronja më e përdorur në gjuhën angleze është shkronja 'E', ndërsa më e rralla është 'Z'.",
            "Ditët e javës në anglisht kanë marrë emrat nga planetët dhe mitologjia e lashtë (p.sh., Sunday = Dita e Diellit)."
        ),
        "muzike" to listOf(
            "Iso-polifonia popullore shqiptare është shpallur nga UNESCO kryevepër e trashëgimisë gojore të njerëzimit!",
            "Emrat e notave muzikore (Do, Re, Mi, Fa, Sol, La, Si) u shpikën në shekullin XI nga murgu Guido d'Arezzo.",
            "Zemra e njeriut rreh me një ritëm të rregullt rreth 70–80 herë në minutë, ashtu si metronomi në muzikë!",
            "Çiftelia ka vetëm dy tela, por me të luhen melodi dhe valle shumë të gjalla të veriut të Shqipërisë.",
            "Dëgjimi i muzikës aktivizon pothuajse të gjitha zonat e trurit njëkohësisht!"
        ),
        "art_pamor" to listOf(
            "Mozaiku i lashtë 'Bukuroshja e Durrësit' u krijua rreth 2 400 vjet më parë me mijëra guralecë natyralë me ngjyra!",
            "Nga përzierja e vetëm tri ngjyrave parësore (e kuqe, e verdhë, blu) mund të krijohen miliona nuanca të ndryshme.",
            "Piktori i famshëm Vincent van Gogh pikturoi mbi 900 piktura gjatë jetës së tij, duke përdorur ngjyra të ndezura.",
            "Simetria gjendet kudo në natyrë: te krahët e fluturave, lulet e borës dhe gjethet e pemëve.",
            "Qilimat tradicionalë shqiptarë thuren me motive gjeometrike dhe ngjyra natyrale që ruhen për shekuj!"
        )
    )

    private fun hashSeed(str: String): UInt {
        var h = 2166136261u
        for (ch in str) {
            h = h xor ch.code.toUInt()
            h *= 16777619u
        }
        return h
    }

    private fun shuffleQuestionOptions(q: QuizQuestion, seedStr: String): QuizQuestion {
        var seed = hashSeed(seedStr)
        fun nextRand(): Double {
            seed = 1664525u * seed + 1013904223u
            return seed.toDouble() / 4294967296.0
        }
        val indexed = q.alternativat.mapIndexed { index, text ->
            text to (index == q.indeksSakte)
        }.toMutableList()
        for (i in indexed.lastIndex downTo 1) {
            val j = (nextRand() * (i + 1)).toInt()
            val tmp = indexed[i]
            indexed[i] = indexed[j]
            indexed[j] = tmp
        }
        val newCorrectIdx = indexed.indexOfFirst { it.second }.coerceAtLeast(0)
        return q.copy(
            alternativat = indexed.map { it.first },
            indeksSakte = newCorrectIdx
        )
    }

    private val prefixRegex = Regex(
        "^(Lexojmë|Njohuri për gjuhën|Shkruajmë|Flasim|Dëgjojmë|Përsëritje|Veprimtari FP|Kontrollo njohuritë|Module \\d+|Përsëritje vjetore):\\s*",
        RegexOption.IGNORE_CASE
    )

    private fun generateLessonContent(
        subj: RawSubject,
        periudhaNum: Int,
        kapitulli: String,
        titulli: String,
        idx: Int
    ): Lesson {
        val lessonId = "${subj.id}_p${periudhaNum}_m$idx"
        val cleanTitle = titulli.replace(prefixRegex, "")
        val pool = subjectCuriosities[subj.id] ?: subjectCuriosities.getValue("gjuhe_shqipe")
        val baseFact = pool[(idx - 1) % pool.size]
        val kuriozitet = "Lidhur me \"$cleanTitle\": $baseFact"

        val searchText = "${cleanTitle.lowercase()} ${kapitulli.lowercase()}"
        val topicModule = matchTopicModulePart1(subj.id, searchText)
            ?: matchTopicModulePart2(subj.id, searchText)

        if (topicModule != null) {
            return Lesson(
                id = lessonId,
                subjectId = subj.id,
                numriMesimit = idx,
                periudhaNum = periudhaNum,
                kapitulli = kapitulli,
                titulli = titulli,
                permbledhja = topicModule.summary,
                kuriozitet = kuriozitet,
                detyra = topicModule.task,
                kuizi = topicModule.quiz.mapIndexed { qIdx, q ->
                    shuffleQuestionOptions(q, "${lessonId}_q$qIdx")
                },
                gameData = GameData(
                    pairs = topicModule.pairs,
                    trueFalseItems = topicModule.trueFalseItems,
                    steps = topicModule.steps
                )
            )
        }

        val permbledhja: List<String>
        val detyra: String
        val kuizi: List<QuizQuestion>

        if (titulli.startsWith("Shkruajmë")) {
            permbledhja = listOf(
                "Te \"$cleanTitle\" mësojmë hapat e planifikimit, strukturimit dhe rishikimit të një shkrimi.",
                "Çdo shkrim i bukur ka një hyrje të qartë, një zhvillim të pasur me detaje dhe një mbyllje kuptimplote.",
                "Pas shkrimit, lexojmë tekstin me kujdes për të korrigjuar gabimet drejtshkrimore dhe shenjat e pikësimit."
            )
            detyra = "Shkruaj një tekst të shkurtër (8–10 fjali) sipas udhëzimeve të mësimit \"$cleanTitle\"."
            kuizi = listOf(
                QuizQuestion("Cilat janë tri pjesët kryesore të një shkrimi te \"$cleanTitle\"?", listOf("Hyrja, zhvillimi dhe mbyllja", "Vetëm titulli", "Vetëm fjalët e fundit", "Numrat dhe simbolet"), 0, "Çdo tekst i organizuar mirë ka hyrje, zhvillim dhe mbyllje."),
                QuizQuestion("Çfarë duhet të bëjmë pasi përfundojmë së shkruari një tekst?", listOf("Ta rilexojmë për të korrigjuar drejtshkrimin dhe pikësimin", "Ta fshijmë menjëherë", "Mos ta lexojmë kurrë", "Të heqim të gjitha pikët"), 0, "Rishikimi na ndihmon të përmirësojmë shprehjen dhe saktësinë e tekstit."),
                QuizQuestion("Si e bëjmë një shkrim më tërheqës për lexuesin?", listOf("Duke përdorur fjalor të pasur, mbiemra të bukur dhe fjali të qarta", "Duke përsëritur të njëjtën fjalë 20 herë", "Duke shkruar pa hapësira", "Duke mos vënë titull"), 0, "Fjalori i pasur dhe përshkrimet e gjalla e bëjnë tekstin shumë interesant."),
                QuizQuestion("Për çfarë shërben paragrafi i ri në një tekst?", listOf("Për të ndarë qartë një ide ose moment të ri të ngjarjes", "Për të mbaruar fletoren më shpejt", "Për të fshehur titullin", "Nuk ka asnjë rol"), 0, "Paragrafët e bëjnë tekstin të rregullt dhe të lehtë për t'u lexuar."),
                QuizQuestion("Çfarë vendosim zakonisht në krye të një shkrimi?", listOf("Titullin që lidhet me temën e shkrimit", "Vetëm datën e lindjes", "Një pikëpyetje", "Asgjë"), 0, "Titulli i jep lexuesit idenë e parë se për çfarë flet teksti.")
            )
        } else {
            permbledhja = listOf(
                "Në pjesën \"$cleanTitle\" zbulojmë ngjarjet, personazhet, vendin dhe kohën kur zhvillohet historia.",
                "Analizojmë sjelljen e personazheve dhe nxjerrim mesazhin edukativ që na përcjell teksti.",
                "Pasurojmë fjalorin me fjalë dhe shprehje të reja nga pjesa \"$cleanTitle\"."
            )
            detyra = "Trego me fjalët e tua përmbajtjen e pjesës \"$cleanTitle\" dhe shkruaj mesazhin kryesor të saj."
            kuizi = listOf(
                QuizQuestion("Çfarë analizojmë kur lexojmë pjesën \"$cleanTitle\"?", listOf("Personazhet, ngjarjet, idenë kryesore dhe mesazhin e pjesës", "Vetëm numrin e faqeve të librit", "Vetëm ngjyrën e kopertinës", "Ekuacionet matematikore"), 0, "Kuptimi i tekstit bazohet te personazhet, rrjedha e ngjarjeve dhe mesazhi."),
                QuizQuestion("Si duhet të lexojmë një pjesë letrare me zë?", listOf("Rrjedhshëm, me intonacion dhe duke respektuar shenjat e pikësimit", "Shumë shpejt pa ndaluar te pikat", "Me zë të ulët që të mos dëgjohet", "Duke kapërcyer rreshtat"), 0, "Intonacioni dhe pauzat te shenjat e pikësimit i japin jetë leximit."),
                QuizQuestion("Çfarë është mesazhi i një pjese letrare?", listOf("Mësimi i vlefshëm dhe vlera që autori dëshiron të na përcjellë", "Numri i fjalëve në paragraf", "Emri i shtypshkronjës", "Data e sotme"), 0, "Mesazhi është mësimi moral ose edukativ që nxjerrim nga historia."),
                QuizQuestion("Çfarë bëjmë kur hasim një fjalë të re në tekst?", listOf("Kuptojmë kuptimin nga fjalia ose e kërkojmë në fjalor", "E kalojmë pa u munduar ta kuptojmë", "E fshijmë me gomë", "Mbyllim librin"), 0, "Kërkimi i fjalëve të reja pasuron fjalorin dhe na ndihmon të kuptojmë më mirë tekstin."),
                QuizQuestion("Cili quhet personazhi kryesor i një tregimi apo përralle?", listOf("Personazhi rreth të cilit zhvillohen ngjarjet kryesore të historisë", "Autori që ka shkruar librin", "Lexuesi i librit", "Një fjalë e rastësishme"), 0, "Personazhi kryesor është në qendër të veprimeve të tregimit.")
            )
        }

        return Lesson(
            id = lessonId,
            subjectId = subj.id,
            numriMesimit = idx,
            periudhaNum = periudhaNum,
            kapitulli = kapitulli,
            titulli = titulli,
            permbledhja = permbledhja,
            kuriozitet = kuriozitet,
            detyra = detyra,
            kuizi = kuizi.mapIndexed { qIdx, q ->
                shuffleQuestionOptions(q, "${lessonId}_q$qIdx")
            },
            gameData = GameData(
                pairs = listOf(
                    MatchPair("Hyrja e pjesës", "Prezanton personazhet dhe vendin"),
                    MatchPair("Zhvillimi i ngjarjes", "Tregon veprimet kryesore"),
                    MatchPair("Mesazhi i tekstit", "Mësimi që nxjerrim nga historia")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Pjesa \"$cleanTitle\" pasuron fjalorin dhe imagjinatën tonë.", true),
                    TrueFalseItem("Shenjat e pikësimit nuk ndikojnë te kuptimi dhe intonacioni i leximit.", false),
                    TrueFalseItem("Ritregimi me fjalët tona tregon se e kemi kuptuar mirë tekstin.", true)
                ),
                steps = listOf(
                    "1. Lexoj me kujdes dhe intonacion pjesën \"$cleanTitle\"",
                    "2. Dalloj personazhet, vendin, kohën dhe ngjarjet kryesore",
                    "3. Nxjerr mesazhin e pjesës dhe e ritregoj me fjalët e mia"
                )
            )
        )
    }

    val subjects: List<Subject> by lazy {
        (RAW_SUBJECTS_PART_1 + RAW_SUBJECTS_PART_2).map { raw ->
            var counter = 1
            val periods = raw.periudhat.map { per ->
                val lessons = mutableListOf<Lesson>()
                for (group in per.temat) {
                    val kapitulli = group.first()
                    for (i in 1 until group.size) {
                        lessons += generateLessonContent(
                            subj = raw,
                            periudhaNum = per.numri,
                            kapitulli = kapitulli,
                            titulli = group[i],
                            idx = counter++
                        )
                    }
                }
                Period(
                    numri = per.numri,
                    titulli = per.titulli,
                    mesimet = lessons
                )
            }
            Subject(
                id = raw.id,
                emri = raw.emri,
                emoji = raw.emoji,
                color = Color(raw.ngjyraHex),
                bgLight = Color(raw.bgLightHex),
                pershkrimi = raw.pershkrimi,
                periudhat = periods
            )
        }
    }

    val totalLessonCount: Int by lazy { subjects.sumOf { it.totalLessons } }

    val assessments: List<SubjectAssessment> by lazy {
        buildAllAssessments(subjects, ::shuffleQuestionOptions)
    }

    private val assessmentById: Map<String, SubjectAssessment> by lazy {
        assessments.associateBy { it.id }
    }

    private val chapterAssessmentByKey: Map<Triple<String, Int, String>, SubjectAssessment> by lazy {
        assessments
            .filter { it.kind == AssessmentKind.CHAPTER_FINAL && it.chapterTitle != null }
            .associateBy { Triple(it.subjectId, it.periodNum, it.chapterTitle!!) }
    }

    private val periodAssessmentByKey: Map<Pair<String, Int>, SubjectAssessment> by lazy {
        assessments
            .filter { it.kind == AssessmentKind.PERIOD_TEST }
            .associateBy { it.subjectId to it.periodNum }
    }

    fun isAssessmentId(id: String): Boolean = id.startsWith("test_")

    fun findSubject(subjectId: String): Subject? = subjects.firstOrNull { it.id == subjectId }

    fun findLesson(lessonId: String): Pair<Subject, Lesson>? {
        for (s in subjects) {
            val lesson = s.allLessons.firstOrNull { it.id == lessonId }
            if (lesson != null) return s to lesson
        }
        return null
    }

    fun getChapterAssessment(subjectId: String, periodNum: Int, chapterTitle: String): SubjectAssessment? =
        chapterAssessmentByKey[Triple(subjectId, periodNum, chapterTitle)]

    fun getPeriodAssessment(subjectId: String, periodNum: Int): SubjectAssessment? =
        periodAssessmentByKey[subjectId to periodNum]

    fun findAssessment(assessmentId: String): Pair<Subject, SubjectAssessment>? {
        val assessment = assessmentById[assessmentId] ?: return null
        val subject = findSubject(assessment.subjectId) ?: return null
        return subject to assessment
    }

    val avatarOptions = listOf(
        "🚀", "🦁", "🦉", "🦊", "🐼", "🦄",
        "🐸", "🤖", "🌟", "🎨", "⚽", "📚"
    )

    val trophies: List<Trophy> = listOf(
        Trophy(
            id = "first_step",
            title = "Hapi i Parë",
            emoji = "🌱",
            description = "Përfundo mësimin e parë me kuiz ose mini-lojë.",
            requirementLabel = "1 mësim",
            category = TrophyCategory.QUIZ,
            tierLabel = "Bronzi",
            progressFraction = { _, completed, _, _, _ -> (completed / 1f).coerceIn(0f, 1f) },
            progressText = { _, completed, _, _, _ -> "${completed.coerceAtMost(1)} / 1 mësim" },
            isUnlocked = { _, completed, _, _, _ -> completed >= 1 }
        ),
        Trophy(
            id = "quiz_beginner",
            title = "Fillestar i Kuizeve",
            emoji = "📝",
            description = "Përfundo kuizin e parë mësimor.",
            requirementLabel = "1 kuiz",
            category = TrophyCategory.QUIZ,
            tierLabel = "Bronzi",
            progressFraction = { _, _, quizzes, _, _ -> (quizzes / 1f).coerceIn(0f, 1f) },
            progressText = { _, _, quizzes, _, _ -> "${quizzes.coerceAtMost(1)} / 1 kuiz" },
            isUnlocked = { _, _, quizzes, _, _ -> quizzes >= 1 }
        ),
        Trophy(
            id = "quiz_enthusiast",
            title = "Adhurues i Kuizeve",
            emoji = "💡",
            description = "Përfundo me sukses 3 kuize mësimore.",
            requirementLabel = "3 kuize",
            category = TrophyCategory.QUIZ,
            tierLabel = "Argjendi",
            progressFraction = { _, _, quizzes, _, _ -> (quizzes / 3f).coerceIn(0f, 1f) },
            progressText = { _, _, quizzes, _, _ -> "${quizzes.coerceAtMost(3)} / 3 kuize" },
            isUnlocked = { _, _, quizzes, _, _ -> quizzes >= 3 }
        ),
        Trophy(
            id = "quiz_champion",
            title = "Kampion i Kuizeve",
            emoji = "🎯",
            description = "Përfundo me sukses 5 kuize mësimore.",
            requirementLabel = "5 kuize",
            category = TrophyCategory.QUIZ,
            tierLabel = "Ari",
            progressFraction = { _, _, quizzes, _, _ -> (quizzes / 5f).coerceIn(0f, 1f) },
            progressText = { _, _, quizzes, _, _ -> "${quizzes.coerceAtMost(5)} / 5 kuize" },
            isUnlocked = { _, _, quizzes, _, _ -> quizzes >= 5 }
        ),
        Trophy(
            id = "quiz_grandmaster",
            title = "Gjeni i Kuizeve",
            emoji = "🧠",
            description = "Përfundo 12 kuize dhe trego njohuri të shkëlqyera!",
            requirementLabel = "12 kuize",
            category = TrophyCategory.QUIZ,
            tierLabel = "Legjendë",
            progressFraction = { _, _, quizzes, _, _ -> (quizzes / 12f).coerceIn(0f, 1f) },
            progressText = { _, _, quizzes, _, _ -> "${quizzes.coerceAtMost(12)} / 12 kuize" },
            isUnlocked = { _, _, quizzes, _, _ -> quizzes >= 12 }
        ),
        Trophy(
            id = "game_rookie",
            title = "Lojtar i Gëzuar",
            emoji = "🎲",
            description = "Përfundo mini-lojën e parë edukative.",
            requirementLabel = "1 lojë",
            category = TrophyCategory.GAME,
            tierLabel = "Bronzi",
            progressFraction = { _, _, _, games, _ -> (games / 1f).coerceIn(0f, 1f) },
            progressText = { _, _, _, games, _ -> "${games.coerceAtMost(1)} / 1 lojë" },
            isUnlocked = { _, _, _, games, _ -> games >= 1 }
        ),
        Trophy(
            id = "game_master",
            title = "Mjeshtër i Lojërave",
            emoji = "🎮",
            description = "Përfundo 5 mini-lojëra edukative.",
            requirementLabel = "5 lojëra",
            category = TrophyCategory.GAME,
            tierLabel = "Argjendi",
            progressFraction = { _, _, _, games, _ -> (games / 5f).coerceIn(0f, 1f) },
            progressText = { _, _, _, games, _ -> "${games.coerceAtMost(5)} / 5 lojëra" },
            isUnlocked = { _, _, _, games, _ -> games >= 5 }
        ),
        Trophy(
            id = "arcade_hero",
            title = "Hero i Lojërave",
            emoji = "🕹️",
            description = "Fito 12 mini-lojëra në aventura të ndryshme!",
            requirementLabel = "12 lojëra",
            category = TrophyCategory.GAME,
            tierLabel = "Ari",
            progressFraction = { _, _, _, games, _ -> (games / 12f).coerceIn(0f, 1f) },
            progressText = { _, _, _, games, _ -> "${games.coerceAtMost(12)} / 12 lojëra" },
            isUnlocked = { _, _, _, games, _ -> games >= 12 }
        ),
        Trophy(
            id = "star_collector",
            title = "Mbledhës Yjesh",
            emoji = "⭐",
            description = "Fito të paktën 25 yje nga përgjigjet e sakta.",
            requirementLabel = "25 yje",
            category = TrophyCategory.MASTERY,
            tierLabel = "Bronzi",
            progressFraction = { stars, _, _, _, _ -> (stars / 25f).coerceIn(0f, 1f) },
            progressText = { stars, _, _, _, _ -> "${stars.coerceAtMost(25)} / 25 yje" },
            isUnlocked = { stars, _, _, _, _ -> stars >= 25 }
        ),
        Trophy(
            id = "star_supernova",
            title = "Yll Shkëlqyes",
            emoji = "🌟",
            description = "Mblidh 75 yje në aventurën tënde mësimore!",
            requirementLabel = "75 yje",
            category = TrophyCategory.MASTERY,
            tierLabel = "Argjendi",
            progressFraction = { stars, _, _, _, _ -> (stars / 75f).coerceIn(0f, 1f) },
            progressText = { stars, _, _, _, _ -> "${stars.coerceAtMost(75)} / 75 yje" },
            isUnlocked = { stars, _, _, _, _ -> stars >= 75 }
        ),
        Trophy(
            id = "explorer_subjects",
            title = "Eksplorues i Lëndëve",
            emoji = "🧭",
            description = "Përfundo mësime në të paktën 4 lëndë të ndryshme.",
            requirementLabel = "4 lëndë",
            category = TrophyCategory.MASTERY,
            tierLabel = "Argjendi",
            progressFraction = { _, _, _, _, subjectsTouched -> (subjectsTouched / 4f).coerceIn(0f, 1f) },
            progressText = { _, _, _, _, subjectsTouched -> "${subjectsTouched.coerceAtMost(4)} / 4 lëndë" },
            isUnlocked = { _, _, _, _, subjectsTouched -> subjectsTouched >= 4 }
        ),
        Trophy(
            id = "all_subjects_hero",
            title = "Udhëtar i Dijes",
            emoji = "🗺️",
            description = "Përfundo të paktën një mësim në të 9 lëndët shkollore!",
            requirementLabel = "9 lëndë",
            category = TrophyCategory.MASTERY,
            tierLabel = "Ari",
            progressFraction = { _, _, _, _, subjectsTouched -> (subjectsTouched / 9f).coerceIn(0f, 1f) },
            progressText = { _, _, _, _, subjectsTouched -> "${subjectsTouched.coerceAtMost(9)} / 9 lëndë" },
            isUnlocked = { _, _, _, _, subjectsTouched -> subjectsTouched >= 9 }
        ),
        Trophy(
            id = "super_scholar",
            title = "Nxënës i Dalluar",
            emoji = "👑",
            description = "Mblidh 150 yje dhe përfundo 15 mësime!",
            requirementLabel = "150 yje & 15 mësime",
            category = TrophyCategory.MASTERY,
            tierLabel = "Legjendë",
            progressFraction = { stars, completed, _, _, _ ->
                (((stars / 150f).coerceIn(0f, 1f)) + ((completed / 15f).coerceIn(0f, 1f))) / 2f
            },
            progressText = { stars, completed, _, _, _ ->
                "${stars.coerceAtMost(150)}/150 ⭐ • ${completed.coerceAtMost(15)}/15 mësime"
            },
            isUnlocked = { stars, completed, _, _, _ -> stars >= 150 && completed >= 15 }
        )
    )
}
