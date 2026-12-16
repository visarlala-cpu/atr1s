package com.example.data

internal fun matchTopicModulePart1(subjId: String, text: String): TopicModule? {
    // 1. GJUHË SHQIPE
    if (subjId == "gjuhe_shqipe") {
        if ("kryefjal" in text || "kallëzues" in text || "gjymtyr" in text || "zgjerojmë" in text) {
            return TopicModule(
                summary = listOf(
                    "Kryefjala tregon se kush e kryen veprimin dhe gjendet me pyetjet: Kush? Cili? Cila? Cilët? Cilat?",
                    "Kallëzuesi tregon çfarë bën kryefjala, shprehet me folje dhe përshtatet në numër e vetë me kryefjalën.",
                    "Grupi i kryefjalës dhe grupi i kallëzuesit mund të zgjerohen me fjalë plotësuese ose të zvogëlohen deri te fjalia më e vogël."
                ),
                task = "Shkruaj 3 fjali, rretho kryefjalën me të kuqe dhe nënvizo kallëzuesin me dy vija blu.",
                quiz = listOf(
                    QuizQuestion("Me cilat pyetje gjendet kryefjala në fjali?", listOf("Kush? Cili? Cila? Cilët? Cilat?", "Çfarë bën? Ç'bëri?", "Kur? Ku? Si?", "Sa?"), 0, "Kryefjala gjendet me pyetjet Kush? Cili? Cila? Cilët? Cilat?"),
                    QuizQuestion("Në fjalinë 'Nxënësit e klasës së katërt lexojnë libra', cila është kryefjala?", listOf("Nxënësit (e klasës së katërt)", "lexojnë", "libra", "së katërt"), 0, "Kush lexojnë? Nxënësit — kjo është kryefjala e fjalisë."),
                    QuizQuestion("Me çfarë pjese të ligjëratës shprehet zakonisht kallëzuesi?", listOf("Me folje", "Me parafjalë", "Me lidhëz", "Me pasthirrmë"), 0, "Kallëzuesi tregon veprimin dhe shprehet zakonisht me folje."),
                    QuizQuestion("Si përshtatet kallëzuesi me kryefjalën?", listOf("Në vetë dhe në numër", "Vetëm në ngjyrë", "Nuk përshtatet fare", "Vetëm në rasë"), 0, "Kur kryefjala është në shumës (Ata), edhe kallëzuesi vihet në shumës (luajnë)."),
                    QuizQuestion("Cila është fjalia më e vogël e formuar nga 'Zogu i vogël këndon bukur në pemë'?", listOf("Zogu këndon.", "I vogël bukur.", "Në pemë.", "Këndon bukur."), 0, "Fjalia më e vogël ka vetëm kryefjalën dhe kallëzuesin: Zogu këndon.")
                ),
                pairs = listOf(
                    MatchPair("Kryefjala", "Kush? Cili? Cila?"),
                    MatchPair("Kallëzuesi", "Çfarë bën? (Folja)"),
                    MatchPair("Fjalia më e vogël", "Vetëm kryefjalë + kallëzues")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Kryefjala dhe kallëzuesi janë dy gjymtyrët kryesore të fjalisë.", true),
                    TrueFalseItem("Kallëzuesi nuk ndryshon kur kryefjala kalon nga njëjësi në shumës.", false),
                    TrueFalseItem("Grupi i kryefjalës mund të zgjerohet me mbiemra ose emra të tjerë.", true)
                ),
                steps = listOf(
                    "1. Lexoj fjalinë me kujdes dhe gjej foljen (kallëzuesin)",
                    "2. Bëj pyetjen 'Kush?' para foljes për të gjetur kryefjalën",
                    "3. Kontrolloj përshtatjen e kryefjalës me kallëzuesin"
                )
            )
        }
        if ("mbiemr" in text || "përemr" in text) {
            return TopicModule(
                summary = listOf(
                    "Mbiemri tregon cilësi të emrit dhe përshtatet me të në gjini, numër e rasë.",
                    "Mbiemrat ndahen në të nyjshëm (i bukur, e kuqe, të mëdhenj) dhe të panyjshëm (besnik, trim, malor).",
                    "Përemrat vetorë (unë, ti, ai/ajo, ne, ju, ata/ato) zëvendësojnë emrat, ndërsa përemrat pronorë tregojnë pronësi (im, yt, i tij)."
                ),
                task = "Përshkruaj shokun ose kafshën tënde të preferuar duke përdorur 4 mbiemra të nyjshëm dhe 2 të panyjshëm.",
                quiz = listOf(
                    QuizQuestion("Cili nga këta është mbiemër i nyjshëm?", listOf("i gjelbër", "trim", "besnik", "punëtor"), 0, "'i gjelbër' ka nyjën e përparme 'i', prandaj është mbiemër i nyjshëm."),
                    QuizQuestion("Si përshtatet mbiemri në togfjalëshin 'lule ___'?", listOf("e bukur", "i bukur", "të bukur", "e bukurit"), 0, "Emri 'lule' është femëror njëjës, prandaj mbiemri bëhet 'e bukur'."),
                    QuizQuestion("Cilët janë përemrat vetorë të numrit shumës?", listOf("ne, ju, ata, ato", "unë, ti, ai, ajo", "im, yt, ynë", "ky, kjo, këta"), 0, "Ne (veta I), ju (veta II), ata/ato (veta III) janë përemrat vetorë në shumës."),
                    QuizQuestion("Çfarë tregon përemri pronor në fjalinë 'Libri im është mbi bankë'?", listOf("Pronësinë (kujt i përket libri)", "Veprimin", "Kohën e ngjarjes", "Vendin"), 0, "Përemri pronor 'im' tregon se libri më përket mua."),
                    QuizQuestion("Cili është mbiemër i panyjshëm?", listOf("shqiptar", "i madh", "e bardhë", "të vegjël"), 0, "'shqiptar' nuk ka nyjë të përparme (i/e/të/së), prandaj është i panyjshëm.")
                ),
                pairs = listOf(
                    MatchPair("Mbiemër i nyjshëm", "i kaltër, e shpejtë"),
                    MatchPair("Mbiemër i panyjshëm", "besnik, trim, diellor"),
                    MatchPair("Përemër vetor", "unë, ti, ai, ne, ju, ata")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Mbiemri përshtatet në gjini dhe numër me emrin që cilëson.", true),
                    TrueFalseItem("Fjala 'unë' është mbiemër i nyjshëm.", false),
                    TrueFalseItem("Përemrat pronorë tregojnë se kujt i përket një send ose qenie.", true)
                ),
                steps = listOf(
                    "1. Gjej emrin në fjali dhe pyes 'Si është?' për të gjetur mbiemrin",
                    "2. Kontrolloj nëse mbiemri ka nyjë (i, e, të) apo është i panyjshëm",
                    "3. Përdor përemrat vetorë dhe pronorë për të shmangur përsëritjen e emrave"
                )
            )
        }
        if ("emr" in text || "gjinia" in text || "numri njëjës" in text || "lakimi" in text || "shkronjës së madhe" in text) {
            return TopicModule(
                summary = listOf(
                    "Emrat emërtojnë njerëz, kafshë, sende, vende dhe ndjenja; ndahen në të përgjithshëm dhe të përveçëm (që shkruhen me shkronjë të madhe).",
                    "Emri ka tri gjini: mashkullore (mali, libri), femërore (lule, vajza) dhe asnjanëse (të ecurit, të folurit).",
                    "Emri ndryshon sipas numrit (njëjës/shumës), shquarsisë (i pashquar/i shquar) dhe 5 rasave (Emërore, Gjinore, Dhanore, Kallëzore, Rrjedhore)."
                ),
                task = "Zgjidh 3 emra (një njeri, një qytet, një kafshë) dhe shkruaji në numrin njëjës dhe shumës.",
                quiz = listOf(
                    QuizQuestion("Cili nga emrat e mëposhtëm është emër i përveçëm?", listOf("Shkodra", "qyteti", "lumi", "fletorja"), 0, "Shkodra është emër i përveçëm gjeografik dhe shkruhet me shkronjë të madhe."),
                    QuizQuestion("Në cilën gjini është emri 'flutura' (një flutur)?", listOf("Femërore", "Mashkullore", "Asnjanëse", "Asnjëra"), 0, "Emri 'flutur / flutura' është i gjinisë femërore (kjo flutur)."),
                    QuizQuestion("Cila është trajta e shumësit e emrit 'libër'?", listOf("libra", "libëra", "librë", "libri"), 0, "Një libër (njëjës) -> disa libra (shumës)."),
                    QuizQuestion("Sa rasa ka emri në gjuhën shqipe?", listOf("5 rasa (Emërore, Gjinore, Dhanore, Kallëzore, Rrjedhore)", "2 rasa", "3 rasa", "7 rasa"), 0, "Gjuha shqipe ka 5 rasa: Emërore, Gjinore, Dhanore, Kallëzore dhe Rrjedhore."),
                    QuizQuestion("Cili emër është në trajtën e shquar, numri njëjës?", listOf("mali", "një mal", "male", "disa male"), 0, "'Mali' është në trajtën e shquar njëjës (ndërsa 'një mal' është i pashquar).")
                ),
                pairs = listOf(
                    MatchPair("Emër i përveçëm", "Drini, Tirana, Besa"),
                    MatchPair("Gjini mashkullore", "ky libër, ky laps"),
                    MatchPair("Gjini femërore", "kjo lule, kjo dritare")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Emrat e përveçëm shkruhen gjithmonë me shkronjë të madhe në çdo vend të fjalisë.", true),
                    TrueFalseItem("Fjala 'nxënësit' është në numrin njëjës.", false),
                    TrueFalseItem("Rasa e parë e lakimit të emrit quhet Emërore (Kush? Cili? Cila?).", true)
                ),
                steps = listOf(
                    "1. Dalloj nëse emri është i përgjithshëm apo i përveçëm",
                    "2. Përcaktoj gjininë (mashkullore, femërore ose asnjanëse)",
                    "3. Kthej emrin nga numri njëjës në shumës dhe e lakoj në rasa"
                )
            )
        }
        if ("folj" in text || "zgjedh" in text || "kohën" in text) {
            return TopicModule(
                summary = listOf(
                    "Folja tregon veprim ose gjendje dhe zgjedhohet sipas tri vetave në njëjës dhe në shumës.",
                    "Kohët kryesore të foljes që studiojmë janë: koha e tashme (lexoj), e pakryer (lexoja), e kryer e thjeshtë (lexova) dhe e ardhme (do të lexoj).",
                    "Foljet ndihmëse 'jam' dhe 'kam' përdoren shumë shpesh dhe kanë zgjedhim të veçantë."
                ),
                task = "Zgjedho foljen 'mësoj' në kohën e tashme dhe në kohën e ardhme për të gjashta vetat.",
                quiz = listOf(
                    QuizQuestion("Në cilën kohë është folja në fjalinë 'Nesër do të shkojmë në ekskursion'?", listOf("Koha e ardhme", "Koha e tashme", "Koha e pakryer", "Koha e kryer e thjeshtë"), 0, "'do të shkojmë' tregon një veprim që do të kryhet në të ardhmen."),
                    QuizQuestion("Cila është forma e saktë e foljes 'jam' në vetën II shumës (ju), koha e tashme?", listOf("jeni", "jemi", "janë", "je"), 0, "Unë jam, ti je, ai është, ne jemi, ju jeni, ata janë."),
                    QuizQuestion("Në cilën kohë është folja 'këndonte'?", listOf("Koha e pakryer", "Koha e ardhme", "Koha e tashme", "Asnjëra"), 0, "'Këndonte' tregon një veprim të vazhduar në të shkuarën (koha e pakryer)."),
                    QuizQuestion("Cila është koha e kryer e thjeshtë e foljes 'shkruaj' në vetën I njëjës?", listOf("shkrova", "shkruaj", "shkruaja", "do të shkruaj"), 0, "Dje unë shkrova një letër — koha e kryer e thjeshtë."),
                    QuizQuestion("Cila fjalë është folje?", listOf("vrapon", "i shpejtë", "fusha", "bukur"), 0, "'vrapon' tregon veprimin që kryen dikush.")
                ),
                pairs = listOf(
                    MatchPair("Koha e tashme", "Unë lexoj tani"),
                    MatchPair("Koha e kryer e thjeshtë", "Unë lexova dje"),
                    MatchPair("Koha e ardhme", "Unë do të lexoj nesër")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Folja ndryshon formë sipas vetës, numrit dhe kohës.", true),
                    TrueFalseItem("Folja 'do të luaj' është në kohën e shkuar.", false),
                    TrueFalseItem("Foljet 'jam' dhe 'kam' janë folje shumë të rëndësishme në gjuhën shqipe.", true)
                ),
                steps = listOf(
                    "1. Gjej foljen në fjali dhe pyes 'Çfarë bën / bëri / do të bëjë?'",
                    "2. Përcaktoj vetën (unë, ti, ai/ajo, ne, ju, ata/ato)",
                    "3. Përcaktoj kohën (e tashme, e pakryer, e kryer e thjeshtë, e ardhme)"
                )
            )
        }
        if ("sinonim" in text || "antonim" in text || "figurshëm" in text || "dialekt" in text || "parme" in text) {
            return TopicModule(
                summary = listOf(
                    "Sinonimet janë fjalë me formë të ndryshme, por me kuptim të njëjtë ose të afërt (p.sh., i gëzuar – i lumtur).",
                    "Antonimet janë fjalë me kuptim të kundërt (p.sh., ditë – natë, i madh – i vogël).",
                    "Fjalët e prejardhura formohen duke i shtuar fjalës së parme parashtesa ose prapashtesa (p.sh., punë -> punëtor)."
                ),
                task = "Gjej nga 3 çifte sinonimesh dhe 3 çifte antonimesh nga libri i leximit.",
                quiz = listOf(
                    QuizQuestion("Cili është sinonimi i fjalës 'trim'?", listOf("guximtar", "frikacak", "i ngadaltë", "i ftohtë"), 0, "'Trim' dhe 'guximtar' kanë kuptim të njëjtë (sinonime)."),
                    QuizQuestion("Cili është antonimi i fjalës 'filloj'?", listOf("mbaroj", "nis", "vazhdoj", "hap"), 0, "Antonimet kanë kuptim të kundërt: filloj <-> mbaroj."),
                    QuizQuestion("Si formohet fjala 'pa + besë = pabesë'?", listOf("Me parashtesë", "Me prapashtesë", "Është fjalë e parme", "Është numëror"), 0, "'pa-' vendoset para fjalës rrënjë, prandaj është parashtesë."),
                    QuizQuestion("Cilat janë dy dialektet kryesore të gjuhës shqipe?", listOf("Gegërishtja dhe toskërishtja", "Anglishtja dhe italishtja", "Latinishtja dhe greqishtja", "Veriu dhe perëndimi"), 0, "Gjuha shqipe ka dy dialekte kryesore: gegërishten (në veri) dhe toskërishten (në jug)."),
                    QuizQuestion("Në fjalinë 'Ai ka zemër të artë', si është përdorur fjala 'të artë'?", listOf("Me kuptim të figurshëm (i mirë, zemërgjerë)", "Me kuptim të drejtpërdrejtë (prej metali ari)", "Si numër", "Si parafjalë"), 0, "'Zemër të artë' është shprehje e figurshme që tregon mirësi.")
                ),
                pairs = listOf(
                    MatchPair("Sinonime", "shtëpi – banesë"),
                    MatchPair("Antonime", "lart – poshtë"),
                    MatchPair("Fjalë me prapashtesë", "shkollë + ar = shkollar")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Antonimet janë fjalë me kuptim të kundërt me njëra-tjetrën.", true),
                    TrueFalseItem("Fjalët 'i bukur' dhe 'i shëmtuar' janë sinonime.", false),
                    TrueFalseItem("Gjuha standarde shqipe na bashkon të gjithëve në shkollë dhe libra.", true)
                ),
                steps = listOf(
                    "1. Kuptoj kuptimin e fjalës në kontekstin e fjalisë",
                    "2. Zëvendësoj fjalën me një sinonim për të pasuruar shprehjen",
                    "3. Dalloj parashtesat, prapashtesat dhe kuptimin e figurshëm"
                )
            )
        }
        if ("ndajfolj" in text || "parafjal" in text || "lidhëz" in text || "fjalia" in text || "pikësim" in text || "mohuese" in text) {
            return TopicModule(
                summary = listOf(
                    "Fjalia sipas kumtimit është dëftore (.), pyetëse (?), nxitëse (!/.) dhe dëshirore (!); sipas pohimit është pohore ose mohore.",
                    "Ndajfolja plotëson kuptimin e foljes dhe tregon vend (këtu, lart), kohë (dje, sot), mënyrë (bukur, shpejt) ose sasi (shumë, pak).",
                    "Fjalët mohuese si askush, asnjë, kurrkush, kurrkund shkruhen gjithmonë bashkë dhe me dy 'r' (kurrkush)."
                ),
                task = "Shkruaj 4 fjali të ndryshme: një dëftore, një pyetëse, një nxitëse dhe një dëshirore.",
                quiz = listOf(
                    QuizQuestion("Çfarë lloj fjalie është 'Të uroj ditëlindjen nga zemra!'?", listOf("Fjali dëshirore", "Fjali pyetëse", "Fjali mohore", "Fjali dëftore"), 0, "Shpreh një urim ose dëshirë dhe mbaron me pikëçuditje."),
                    QuizQuestion("Cila nga fjalët e mëposhtme është shkruar saktë?", listOf("askush", "as kush", "kurkush", "as-një"), 0, "Fjalët mohuese askush, asnjë, kurrkush shkruhen gjithmonë bashkë."),
                    QuizQuestion("Çfarë tregon ndajfolja 'shpejt' në fjalinë 'Lepuri vrapon shpejt'?", listOf("Mënyrën si kryhet veprimi", "Vendin", "Kohën", "Pronësinë"), 0, "Si vrapon lepuri? Shpejt (ndajfolje mënyre)."),
                    QuizQuestion("Cila shenjë pikësimi vihet para fjalëve të personazhit në dialog?", listOf("Dy pikat (:) dhe viza (—)", "Pikëpyetja", "Kllapat", "Shumëpikëshi"), 0, "Në dialog përdoren dy pikat pas fjalëve të autorit dhe viza në krye të rreshtit."),
                    QuizQuestion("Cila fjalë është lidhëz në fjalinë 'Arta dhe Beni lexojnë'?", listOf("dhe", "Arta", "Beni", "lexojnë"), 0, "'dhe' lidh dy gjymtyrë homogjene (Arta dhe Beni).")
                ),
                pairs = listOf(
                    MatchPair("Ndajfolje kohe", "dje, sot, nesër"),
                    MatchPair("Ndajfolje vendi", "këtu, atje, lart"),
                    MatchPair("Fjali pyetëse", "Mbaron me (?)")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Ndajfolja zakonisht shoqëron foljen dhe nuk ndryshon formë.", true),
                    TrueFalseItem("Fjala 'kurrkush' shkruhet me një 'r'.", false),
                    TrueFalseItem("Fjalia mohore përmban pjesëza mohuese si 'nuk', 's'', 'mos'.", true)
                ),
                steps = listOf(
                    "1. Identifikoj llojin e fjalisë dhe shenjën e duhur të pikësimit",
                    "2. Gjej ndajfoljet me pyetjet Ku? Kur? Si? Sa?",
                    "3. Kontrolloj drejtshkrimin e fjalëve mohuese dhe lidhëzave"
                )
            )
        }
    }

    // 2. MATEMATIKË
    if (subjId == "matematike") {
        if ("thyes" in text || "dhjetor" in text || "raport" in text || "përzier" in text) {
            return TopicModule(
                summary = listOf(
                    "Thyesa tregon pjesë të barabarta të së tërës: numëruesi (lart) tregon sa pjesë kemi marrë, emëruesi (poshtë) në sa pjesë është ndarë e tëra.",
                    "Thyesat me emërues të njëjtë mblidhen dhe zbriten duke mbledhur/zbritur vetëm numëruesit.",
                    "Numrat dhjetorë kanë pjesën e plotë para presjes dhe të dhjetat/të qindtat pas presjes (p.sh., 3/10 = 0,3)."
                ),
                task = "Vizato një drejtkëndësh të ndarë në 8 pjesë të barabarta, ngjyros 3/8 dhe shkruaj sa pjesë mbetën të pangjyrosura.",
                quiz = listOf(
                    QuizQuestion("Sa është 3/7 + 2/7?", listOf("5/7", "5/14", "6/7", "1/7"), 0, "Emëruesi mbetet 7, mblidhen numëruesit: 3 + 2 = 5 -> 5/7."),
                    QuizQuestion("Sa është 1/4 e numrit 24?", listOf("6", "4", "8", "12"), 0, "24 : 4 = 6."),
                    QuizQuestion("Si shkruhet thyesa 7/10 si numër dhjetor?", listOf("0,7", "7,0", "0,07", "70"), 0, "7 të dhjetat shkruhen 0,7."),
                    QuizQuestion("Cili nga numrat dhjetorë është më i madh?", listOf("4,5", "4,25", "3,99", "4,09"), 0, "4,5 = 4,50 që ka 5 të dhjeta, prandaj është më i madh se 4,25."),
                    QuizQuestion("Cila thyesë është e barabartë me 1/2?", listOf("4/8", "1/4", "2/3", "3/8"), 0, "4 është gjysma e 8-ës, prandaj 4/8 = 1/2.")
                ),
                pairs = listOf(
                    MatchPair("1/2 (gjysma)", "0,5 ose 5/10"),
                    MatchPair("1/5 e 35", "7"),
                    MatchPair("2/9 + 5/9", "7/9")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Kur emëruesit janë të njëjtë, më e madhe është thyesa me numërues më të madh.", true),
                    TrueFalseItem("Numri dhjetor 2,3 është më i madh se 2,8.", false),
                    TrueFalseItem("10/10 është e barabartë me 1 të plotë.", true)
                ),
                steps = listOf(
                    "1. Kontrolloj nëse e tëra është ndarë në pjesë të barabarta",
                    "2. Për pjesën e një numri, pjesëtoj me emëruesin dhe shumëzoj me numëruesin",
                    "3. Te numrat dhjetorë rreshtoj presjen dhjetore nën presje"
                )
            )
        }
        if ("matje" in text || "gjatësi" in text || "masës" in text || "vëllim" in text || "orës" in text || "kohës" in text || "kalendar" in text || "monedh" in text) {
            return TopicModule(
                summary = listOf(
                    "Njësitë e gjatësisë: 1 km = 1 000 m; 1 m = 10 dm = 100 cm; 1 cm = 10 mm.",
                    "Njësitë e masës dhe vëllimit: 1 kg = 1 000 g; 1 ton = 1 000 kg; 1 litër (l) = 1 000 mililitra (ml).",
                    "Njësitë e kohës dhe parave: 1 orë = 60 minuta; 1 minutë = 60 sekonda; 1 vit = 12 muaj = 365 ditë."
                ),
                task = "Këmbe në njësitë e kërkuara: 3 m = ___ cm; 2 kg 500 g = ___ g; 1 orë 25 min = ___ min.",
                quiz = listOf(
                    QuizQuestion("Sa metra ka 3 kilometra e gjysmë (3 km 500 m)?", listOf("3 500 m", "350 m", "35 000 m", "3 050 m"), 0, "3 × 1 000 m + 500 m = 3 500 m."),
                    QuizQuestion("Një film fillon në orën 17:15 dhe mbaron në 18:45. Sa zgjati filmi?", listOf("1 orë e 30 minuta", "2 orë", "45 minuta", "1 orë e 15 minuta"), 0, "Nga 17:15 deri në 18:15 është 1 orë, plus 30 minuta = 1 orë e 30 min."),
                    QuizQuestion("Sa mililitra lëng ka një shishe 2 litra?", listOf("2 000 ml", "200 ml", "20 ml", "500 ml"), 0, "1 litër = 1 000 ml, prandaj 2 litra = 2 000 ml."),
                    QuizQuestion("Beni bleu një libër 450 lekë dhe pagoi me një kartëmonedhë 1 000 lekë. Sa kusur mori?", listOf("550 lekë", "450 lekë", "650 lekë", "500 lekë"), 0, "1 000 - 450 = 550 lekë kusur."),
                    QuizQuestion("Sa gramë janë 4 kilogramë?", listOf("4 000 g", "400 g", "40 g", "40 000 g"), 0, "1 kg = 1 000 g -> 4 kg = 4 000 g.")
                ),
                pairs = listOf(
                    MatchPair("1 kilometër", "1 000 metra"),
                    MatchPair("1 orë e 15 min", "75 minuta"),
                    MatchPair("1 litër", "1 000 mililitra")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("1 metër ka 100 centimetra.", true),
                    TrueFalseItem("Një vit i zakonshëm ka 10 muaj.", false),
                    TrueFalseItem("500 gramë janë gjysma e 1 kilogrami.", true)
                ),
                steps = listOf(
                    "1. Shoh njësinë fillestare dhe njësinë ku dua ta këmbej",
                    "2. Shumëzoj kur kaloj nga njësi e madhe në të vogël (p.sh., m -> cm)",
                    "3. Zgjidh problemën duke përdorur të njëjtën njësi matëse"
                )
            )
        }
        if ("gjeometri" in text || "drejtëz" in text || "kënd" in text || "trekëndësh" in text || "katërkëndësh" in text || "perimet" in text || "syprin" in text || "simetri" in text || "trupat" in text || "koordinativ" in text) {
            return TopicModule(
                summary = listOf(
                    "Këndi i drejtë ka masën 90°; këndi i ngushtë është më i vogël se 90°; këndi i gjerë është më i madh se 90°.",
                    "Perimetri (P) është shuma e gjatësive të të gjitha brinjëve; Syprina (S) e drejtkëndëshit gjendet me formulën S = a × b.",
                    "Trupat gjeometrikë si kubi dhe kuboidi kanë 6 faqe, 12 tehe dhe 8 kulme."
                ),
                task = "Vizato një drejtkëndësh me brinjë 6 cm dhe 4 cm. Llogarit perimetrin dhe syprinën e tij.",
                quiz = listOf(
                    QuizQuestion("Sa është perimetri i një katrori me brinjë 7 cm?", listOf("28 cm", "49 cm", "14 cm", "21 cm"), 0, "P = 4 × 7 cm = 28 cm."),
                    QuizQuestion("Sa është syprina e një drejtkëndëshi me brinjë 8 cm dhe 5 cm?", listOf("40 cm²", "26 cm²", "13 cm²", "85 cm²"), 0, "S = 8 cm × 5 cm = 40 cm²."),
                    QuizQuestion("Si quhen dy drejtëza në plan që nuk priten kurrë?", listOf("Drejtëza paralele", "Drejtëza pingule", "Segmente", "Rreze"), 0, "Drejtëzat paralele ruajnë gjithmonë të njëjtën largësi dhe nuk priten kurrë."),
                    QuizQuestion("Sa faqe, tehe dhe kulme ka një kub?", listOf("6 faqe, 12 tehe dhe 8 kulme", "4 faqe, 6 tehe dhe 4 kulme", "8 faqe, 12 tehe dhe 6 kulme", "6 faqe, 8 tehe dhe 12 kulme"), 0, "Kubi dhe kuboidi kanë 6 faqe, 12 tehe dhe 8 kulme."),
                    QuizQuestion("Si quhet këndi që është më i vogël se këndi i drejtë?", listOf("Kënd i ngushtë", "Kënd i gjerë", "Kënd i shtrirë", "Kënd i plotë"), 0, "Këndi më i vogël se 90° quhet kënd i ngushtë.")
                ),
                pairs = listOf(
                    MatchPair("Perimetri i katrorit (a=5 cm)", "20 cm"),
                    MatchPair("Syprina e katrorit (a=5 cm)", "25 cm²"),
                    MatchPair("Drejtëza pingule", "Formojnë kënd të drejtë (90°)")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Trekëndëshi barabrinjës i ka të tria brinjët e barabarta.", true),
                    TrueFalseItem("Sfera ka 6 faqe të sheshta katrore.", false),
                    TrueFalseItem("Drejtëza e simetrisë e ndan figurën në dy pjesë që puthiten plotësisht.", true)
                ),
                steps = listOf(
                    "1. Identifikoj figurën gjeometrike dhe masat e brinjëve",
                    "2. Mbledh brinjët për të gjetur perimetrin (P)",
                    "3. Shumëzoj gjatësitë (a × b) për të gjetur syprinën (S)"
                )
            )
        }
        if ("dhënave" in text || "piktogram" in text || "diagram" in text || "probabilitet" in text || "ngjarjet" in text) {
            return TopicModule(
                summary = listOf(
                    "Të dhënat e mbledhura organizohen në tabela dendurie, piktograme dhe diagrame me shtylla për t'u lexuar lehtë.",
                    "Në diagramin e Venit elementet e përbashkëta vendosen në zonën e prerjes së dy rrathëve.",
                    "Ngjarjet ndahen në të sigurta (ndodhin gjithmonë), të mundshme (mund të ndodhin) dhe të pamundura (nuk ndodhin kurrë)."
                ),
                task = "Pyet 5 shokë për frutin e preferuar dhe paraqit rezultatet me një diagram me shtylla.",
                quiz = listOf(
                    QuizQuestion("Në një piktogram, 1 figurë 🍎 = 5 mollë. Sa mollë tregojnë 4 figura 🍎?", listOf("20 mollë", "9 mollë", "4 mollë", "15 mollë"), 0, "4 × 5 = 20 mollë."),
                    QuizQuestion("Çfarë lloj ngjarjeje është: 'Nesër Dielli do të lindë nga Lindja'?", listOf("Ngjarje e sigurt", "Ngjarje e pamundur", "Ngjarje e rastësishme", "E pasigurt"), 0, "Dielli lind gjithmonë nga Lindja — është ngjarje e sigurt."),
                    QuizQuestion("Çfarë lloj ngjarjeje është: 'Kur hedh një zar të zakonshëm, bie numri 9'?", listOf("Ngjarje e pamundur", "Ngjarje e sigurt", "Ngjarje e mundshme", "E zakonshme"), 0, "Zari ka vetëm numrat nga 1 deri në 6, prandaj 9 është e pamundur."),
                    QuizQuestion("Ku vendosen numrat që janë njëkohësisht çift DHE shumëfisha të 5-ës në diagramin e Venit?", listOf("Në zonën e përbashkët (prerjen e dy rrathëve)", "Jashtë rrathëve", "Vetëm majtas", "Vetëm djathtas"), 0, "Elementet që plotësojnë të dyja kushtet vendosen në prerjen e rrathëve."),
                    QuizQuestion("Për çfarë shërben tabela e dendurive?", listOf("Për të numëruar sa herë shfaqet secila e dhënë", "Për të vizatuar trekëndësha", "Për të matur peshën", "Për të gjetur perimetrin"), 0, "Denduria tregon sa herë përsëritet një vlerë në anketim.")
                ),
                pairs = listOf(
                    MatchPair("Ngjarje e sigurt", "Pas ditës së hënë vjen e marta"),
                    MatchPair("Ngjarje e pamundur", "Një peshk të fluturojë në hapësirë"),
                    MatchPair("Ngjarje e mundshme", "Të bjerë shi nesër")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Shtylla më e lartë në diagram tregon vlerën me dendurinë më të madhe.", true),
                    TrueFalseItem("Kur hedhim një monedhë, është e sigurt që do të bjerë gjithmonë stemë.", false),
                    TrueFalseItem("Piktogrami përdor simbole ose figura për të paraqitur të dhënat.", true)
                ),
                steps = listOf(
                    "1. Mbledh të dhënat dhe i shënoj me viza numërimi",
                    "2. Ndërtoj tabelën e dendurive ose diagramin me shtylla",
                    "3. Krahasoj shtyllat dhe nxjerr përfundimet"
                )
            )
        }
        if ("shumëzim" in text || "pjesëtim" in text || "dyfish" in text || "kllapa" in text) {
            return TopicModule(
                summary = listOf(
                    "Kur shumëzojmë një numër natyror me 10 i shtojmë një zero në fund; kur e shumëzojmë me 100 i shtojmë dy zero.",
                    "Pjesëtimi është veprimi i kundërt i shumëzimit; mbetja është gjithmonë më e vogël se pjesëtuesi.",
                    "Në shprehjet aritmetike kryhen së pari veprimet brenda kllapave, pastaj shumëzimi/pjesëtimi dhe në fund mbledhja/zbritja."
                ),
                task = "Llogarit: a) 48 × 100; b) 125 × 4; c) 84 : 4; d) (15 + 5) × 3.",
                quiz = listOf(
                    QuizQuestion("Sa është 74 × 100?", listOf("7 400", "740", "74 000", "704"), 0, "Shumëzimi me 100 i shton dy zero numrit 74 -> 7 400."),
                    QuizQuestion("Sa është herësi dhe mbetja e pjesëtimit 29 : 4?", listOf("Herësi 7, mbetja 1", "Herësi 6, mbetja 5", "Herësi 8, mbetja 0", "Herësi 7, mbetja 2"), 0, "7 × 4 = 28, dhe 29 - 28 = 1 (mbetja)."),
                    QuizQuestion("Sa është vlera e shprehjes: 20 + 4 × 5?", listOf("40", "120", "29", "45"), 0, "Kryhet së pari shumëzimi: 4 × 5 = 20, pastaj 20 + 20 = 40."),
                    QuizQuestion("Sa është dyfishi i numrit 135?", listOf("270", "260", "235", "170"), 0, "135 × 2 = 270."),
                    QuizQuestion("Sa është 4 500 : 10?", listOf("450", "45", "4 500", "4 490"), 0, "Kur pjesëtojmë me 10 një numër që mbaron me zero, heqim një zero: 450.")
                ),
                pairs = listOf(
                    MatchPair("25 × 4", "100"),
                    MatchPair("360 : 10", "36"),
                    MatchPair("(10 + 2) × 5", "60")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Çdo numër i shumëzuar me 0 jep rezultatin 0.", true),
                    TrueFalseItem("Në pjesëtimin me 5, mbetja mund të jetë 6.", false),
                    TrueFalseItem("Veprimet brenda kllapave kryhen gjithmonë të parat.", true)
                ),
                steps = listOf(
                    "1. Kontrolloj nëse ka kllapa në shprehje",
                    "2. Kryej shumëzimet dhe pjesëtimet nga e majta në të djathtë",
                    "3. Kryej mbledhjet dhe zbritjet dhe kontrolloj rezultatin"
                )
            )
        }
        if ("mbledh" in text || "zbrit" in text) {
            return TopicModule(
                summary = listOf(
                    "Në mbledhje dhe zbritje në shtyllë vendosim njëshe nën njëshe, dhjetëshe nën dhjetëshe dhe qindëshe nën qindëshe.",
                    "Vetia e ndërrimit të mbledhjes thotë se shuma nuk ndryshon po të ndërrojmë vendet e mbledhorëve (a + b = b + a).",
                    "Prova e zbritjes bëhet me mbledhje: ndryshesa + zbritësi = i zbritshmi."
                ),
                task = "Kryej 2 mbledhje dhe 2 zbritje me numra treshifrorë në shtyllë dhe bëj provën për secilën.",
                quiz = listOf(
                    QuizQuestion("Sa është 3 450 + 2 350?", listOf("5 800", "5 700", "6 800", "5 850"), 0, "3 450 + 2 350 = 5 800."),
                    QuizQuestion("Sa është 600 - 245?", listOf("355", "365", "455", "345"), 0, "355 + 245 = 600."),
                    QuizQuestion("Cili numër plotëson 1 000 në barazimin: 630 + ___ = 1 000?", listOf("370", "470", "330", "270"), 0, "1 000 - 630 = 370."),
                    QuizQuestion("Si bëhet prova e zbritjes 520 - 180 = 340?", listOf("340 + 180 = 520", "520 + 340 = 860", "340 - 180 = 160", "180 - 340"), 0, "Mbledhim ndryshesën me zbritësin dhe marrim të zbritshmin."),
                    QuizQuestion("Një librari kishte 450 fletore. Shiti 175 paradite dhe bleu 100 pasdite. Sa fletore ka tani?", listOf("375 fletore", "275 fletore", "525 fletore", "325 fletore"), 0, "450 - 175 = 275; pastaj 275 + 100 = 375 fletore.")
                ),
                pairs = listOf(
                    MatchPair("450 + 550", "1 000"),
                    MatchPair("900 - 350", "550"),
                    MatchPair("Vetia e ndërrimit", "120 + 80 = 80 + 120")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Mbledhja është veprimi i kundërt i zbritjes.", true),
                    TrueFalseItem("Në zbritje mund t'ua ndërrojmë vendet numrave si në mbledhje.", false),
                    TrueFalseItem("Kur mbledhim 0 me çdo numër, shuma është vetë ai numër.", true)
                ),
                steps = listOf(
                    "1. Shkruaj numrat në shtyllë duke rreshtuar rendet (Nj, Dh, Q, M)",
                    "2. Kryej veprimin duke nisur nga njëshet",
                    "3. Bëj provën e veprimit për të siguruar saktësinë"
                )
            )
        }
        if ("10 000" in text || "1 000" in text || "rrumbullakim" in text || "krahasimi" in text || "vargjet" in text || "çift" in text || "negativ" in text) {
            return TopicModule(
                summary = listOf(
                    "Numrat katërshifrorë formohen nga mijëshet (M), qindëshet (Q), dhjetëshet (Dh) dhe njëshet (Nj).",
                    "Për të rrumbullakuar një numër në dhjetëshen/qindëshen më të afërt, shohim shifrën pasardhëse: nëse është 0–4 zbresim poshtë, nëse është 5–9 ngjitemi lart.",
                    "Numrat negativë (-1, -2, -5) ndodhen majtas zeros në boshtin numerik dhe përdoren për temperaturat nën 0 °C."
                ),
                task = "Shkruaj 3 numra katërshifrorë, zbërtheji në mijëshe, qindëshe, dhjetëshe e njëshe dhe rrumbullakoji në qindëshen më të afërt.",
                quiz = listOf(
                    QuizQuestion("Cila është vlera e shifrës 6 në numrin 6 482?", listOf("6 000 (6 mijëshe)", "600 (6 qindëshe)", "60 (6 dhjetëshe)", "6 njëshe"), 0, "Shifra 6 ndodhet në vendin e mijësheve, prandaj vlen 6 000."),
                    QuizQuestion("Sa bëhet numri 3 470 i rrumbullakuar në qindëshen më të afërt?", listOf("3 500", "3 400", "3 000", "4 000"), 0, "Shifra e dhjetësheve është 7 (>= 5), prandaj rrumbullakohet lart në 3 500."),
                    QuizQuestion("Cili numër formohet nga: 5 000 + 300 + 9?", listOf("5 309", "5 390", "5 039", "539"), 0, "5 mijëshe, 3 qindëshe, 0 dhjetëshe dhe 9 njëshe = 5 309."),
                    QuizQuestion("Cili numër vjen pas në vargun: 1 250, 1 300, 1 350, ___?", listOf("1 400", "1 360", "1 450", "1 355"), 0, "Rregulla e vargut është '+ 50', prandaj 1 350 + 50 = 1 400."),
                    QuizQuestion("Cila temperaturë është më e ftohtë?", listOf("-6 °C", "-2 °C", "0 °C", "+4 °C"), 0, "-6 °C është më larg nga zeroja në anën e majtë, prandaj është më e ftohtë.")
                ),
                pairs = listOf(
                    MatchPair("4 000 + 200 + 50 + 1", "4 251"),
                    MatchPair("Numër çift", "Mbaron me 0, 2, 4, 6, 8"),
                    MatchPair("2 680 në qindëshen më të afërt", "2 700")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Numri 8 000 është më i madh se numri 7 999.", true),
                    TrueFalseItem("Numri 3 415 është numër çift.", false),
                    TrueFalseItem("Në boshtin numerik, numrat negativë shkruhen majtas zeros.", true)
                ),
                steps = listOf(
                    "1. Lexoj rendet e numrit nga e majta në të djathtë (M, Q, Dh, Nj)",
                    "2. Krahasoj shifrat duke nisur nga rendi më i lartë",
                    "3. Zbatoj rregullën e rrumbullakimit (5 ose më shumë -> lart)"
                )
            )
        }
    }

    // 3. DITURI NATYRE
    if (subjId == "dituri_natyre") {
        if ("skelet" in text || "kock" in text || "muskuj" in text || "nyj" in text || "vertebrore" in text || "ilaç" in text) {
            return TopicModule(
                summary = listOf(
                    "Skeleti i njeriut përbëhet nga kocka të forta (kafka, shtylla kurrizore, kafazi i kraharorit, kockat e gjymtyrëve) dhe kryen tri funksione: mbështetje, mbrojtje të organeve dhe lëvizje.",
                    "Muskujt punojnë në çifte (si bicepsi dhe tricepsi): kur një muskul tkurret (shkurtohet), tjetri lëshohet (zgjatet) duke tërhequr kockën.",
                    "Kafshët me shtyllë kurrizore quhen vertebrore (gjitarët, shpendët, zvarranikët, amfibët, peshqit), ndërsa ato pa shtyllë kurrizore quhen jovertebrore."
                ),
                task = "Përkul krahun tënd dhe prek muskulin e sipërm (bicepsin): vëzhgo si forcohet kur tkurret dhe shëno në fletore.",
                quiz = listOf(
                    QuizQuestion("Cilët organe të brendshme mbron kafazi i kraharorit (brinjët)?", listOf("Zemrën dhe mushkëritë", "Trurin", "Stomakun dhe veshkat", "Sytë"), 0, "Kafazi i kraharorit mbron zemrën dhe mushkëritë, ndërsa kafka mbron trurin."),
                    QuizQuestion("Si punojnë muskujt për të lëvizur kockat e krahut?", listOf("Në çifte: njëri tkurret dhe tjetri lëshohet", "Të dy shtyjnë kockën njëkohësisht", "Kockat lëvizin vetë pa muskuj", "Muskujt nuk tkurren kurrë"), 0, "Muskujt vetëm tërheqin kur tkurren, prandaj punojnë në çifte (biceps dhe triceps)."),
                    QuizQuestion("Cila nga kafshët e mëposhtme është jovertebrore (pa shtyllë kurrizore)?", listOf("Flutura dhe kërmilli", "Peshku", "Shqiponja", "Macja"), 0, "Insektet dhe butakët nuk kanë shtyllë kurrizore, prandaj janë jovertebrore."),
                    QuizQuestion("Çfarë ndodh me kockat tona ndërsa rritemi nga fëmijë në të rritur?", listOf("Ato rriten në gjatësi dhe trashen", "Mbeten po aq të vogla sa kur lindim", "Zhduken", "Kthehen në lëng"), 0, "Kockat janë gjallesa që rriten dhe forcohen me ushqim të shëndetshëm dhe lëvizje."),
                    QuizQuestion("Si duhet të përdoren ilaçet?", listOf("Vetëm me këshillën e mjekut dhe nën kujdesin e prindërve", "Sa herë që kemi etje", "Nga kushdo pa pyetur", "Si karamele"), 0, "Ilaçet shërojnë vetëm kur merren në dozën e saktë të dhënë nga mjeku.")
                ),
                pairs = listOf(
                    MatchPair("Kafka", "Mbron trurin"),
                    MatchPair("Kafazi i kraharorit", "Mbron zemrën dhe mushkëritë"),
                    MatchPair("Muskujt", "Tkurren dhe lëshohen në çifte")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Pa skeletin, trupi ynë nuk do të kishte formë dhe nuk do të qëndronte dot drejt.", true),
                    TrueFalseItem("Kërmilli dhe merimanga janë kafshë vertebrore.", false),
                    TrueFalseItem("Nyjet (kyçet) lejojnë përkuljen e trupit në gjunjë, bërryla dhe shpatulla.", true)
                ),
                steps = listOf(
                    "1. Emërtoj kockat kryesore të skeletit (kafka, shtylla kurrizore, brinjët)",
                    "2. Shpjegoj lidhjen e muskujve me kockat në nyje",
                    "3. Klasifikoj kafshët në vertebrore dhe jovertebrore"
                )
            )
        }
        if ("habitat" in text || "gjallesat" in text || "përshtat" in text || "çelësat" in text || "ndotj" in text || "mjedis" in text || "ricikl" in text) {
            return TopicModule(
                summary = listOf(
                    "Habitati është mjedisi natyror ku jeton një gjallesë dhe ku gjen ushqim, ujë, ajër dhe strehim (pylli, liqeni, shkretëtira, mali).",
                    "Gjallesat kanë përshtatje të veçanta për habitatin e tyre (p.sh., peshqit kanë pendë e velëza, kaktusi ruan ujin në kërcell).",
                    "Çelësat e përcaktimit na ndihmojnë të identifikojmë gjallesat përmes pyetjeve me përgjigje 'Po' ose 'Jo'."
                ),
                task = "Zgjidh një habitat (p.sh., pylli ose liqeni) dhe shkruaj 2 bimë dhe 2 kafshë që përshtaten aty.",
                quiz = listOf(
                    QuizQuestion("Pse peshqit mund të jetojnë nën ujë?", listOf("Sepse marrin frymë me velëza dhe lëvizin me pendë", "Sepse kanë mushkëri si njeriu", "Sepse nuk kanë nevojë për oksigjen", "Sepse flenë mbi pemë"), 0, "Velëzat thithin oksigjenin e tretur në ujë."),
                    QuizQuestion("Si quhet mjeti me pyetje 'Po/Jo' që përdorin shkencëtarët për të identifikuar gjallesat?", listOf("Çelësi i përcaktimit", "Termometri", "Busulla", "Stetoskopi"), 0, "Çelësi i përcaktimit ndan gjallesat sipas tipareve të tyre."),
                    QuizQuestion("Cili veprim i njeriut dëmton rëndë habitatet natyrore?", listOf("Shpyllëzimi dhe hedhja e mbetjeve plastike në lumenj", "Mbjellja e pemëve të reja", "Riciklimi i letrës", "Krijimi i parqeve kombëtare"), 0, "Prerja e pyjeve dhe ndotja shkatërrojnë shtëpinë e mijëra gjallesave."),
                    QuizQuestion("Si është përshtatur kaktusi për të jetuar në shkretëtirën e thatë?", listOf("Ka gjethe si gjemba dhe kërcell të trashë që ruan ujin", "Ka gjethe shumë të gjera", "Jeton vetëm nën akull", "Nuk ka rrënjë"), 0, "Gjembat pengojnë avullimin e ujit në nxehtësinë e shkretëtirës."),
                    QuizQuestion("Çfarë ndodh kur ujit të një lumi i derdhen kimikate të dëmshme?", listOf("Peshqit dhe bimët ujore sëmuren ose ngordhin", "Uji bëhet më i pastër", "Rritet numri i bletëve", "Asgjë nuk ndryshon"), 0, "Ndotja e ujit prish ekuilibrin e të gjithë habitatit ujor.")
                ),
                pairs = listOf(
                    MatchPair("Habitati", "Vendbanimi natyror i gjallesës"),
                    MatchPair("Çelësi i përcaktimit", "Identifikon gjallesat me pyetje"),
                    MatchPair("Mbrojtja e mjedisit", "Mbjellje pemësh dhe riciklim")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Çdo gjallesë është e përshtatur për kushtet e habitatit të saj.", true),
                    TrueFalseItem("Hedhja e plastikës në det nuk i dëmton breshkat dhe peshqit.", false),
                    TrueFalseItem("Pylli është një habitat i pasur me pemë, shpendë, insekte dhe gjitarë.", true)
                ),
                steps = listOf(
                    "1. Vëzhgoj tiparet e jashtme të gjallesës (këmbët, krahët, gjethet)",
                    "2. Përdor çelësin e përcaktimit për ta emërtuar saktë",
                    "3. Propozoj masa konkrete për ruajtjen e habitatit të saj"
                )
            )
        }
        if ("lëndët" in text || "ngurta" in text || "lëngëta" in text || "gazta" in text || "grimca" in text || "shkrir" in text || "avullim" in text || "vlim" in text || "përzier" in text) {
            return TopicModule(
                summary = listOf(
                    "Lëndët e ngurta kanë formë dhe vëllim të caktuar (grimcat u afrohen fort); të lëngëtat marrin formën e enës; të gaztat përhapen në gjithë hapësirën.",
                    "Ngrohja shkakton shkrirjen (ngurtë -> lëngët) dhe avullimin/vlimin (lëngët -> gaztë).",
                    "Ftohja shkakton ngrirjen (lëngët -> ngurtë) dhe kondensimin (gaztë -> lëngët)."
                ),
                task = "Vendos një kub akulli në një pjatë në dhomë, mat kohën sa i duhet të shkrijë dhe shëno vëzhgimin.",
                quiz = listOf(
                    QuizQuestion("Si janë të vendosura grimcat në një lëndë të ngurtë (p.sh., akulli)?", listOf("Shumë pranë njëra-tjetrës në radhë të rregullta", "Shumë larg dhe lëvizin me shpejtësi në çdo drejtim", "Nuk ka grimca fare", "Noton në ajër"), 0, "Grimcat e lëndëve të ngurta janë të ngjeshura fort, prandaj ruajnë formën."),
                    QuizQuestion("Si quhet kalimi i ujit të lëngët në avull uji kur ngrohet?", listOf("Avullim", "Ngrirje", "Shkrirje", "Kondensim"), 0, "Ngrohja bën që uji të avullojë."),
                    QuizQuestion("Pse formohen pika uji në xhamin e ftohtë të dritares në dimër?", listOf("Sepse avulli i ujit në ajër ftohet dhe kondensohet", "Sepse xhami shkrin", "Sepse bie borë brenda dhomës", "Sepse xhami është i ngurtë"), 0, "Kondensimi është kthimi i gazit në lëng kur prek një sipërfaqe të ftohtë."),
                    QuizQuestion("Në cilën temperaturë vlon uji i pastër?", listOf("100 °C", "0 °C", "37 °C", "50 °C"), 0, "Pika e vlimit të ujit është 100 °C, ndërsa pika e ngrirjes është 0 °C."),
                    QuizQuestion("Si mund ta ndajmë rërën e patretur nga uji?", listOf("Me filtrim (me letër filtruese)", "Me magnet", "Duke e ngrirë", "Duke e tundur"), 0, "Rëra nuk tretet në ujë dhe mbetet mbi filtrin, ndërsa uji kalon poshtë.")
                ),
                pairs = listOf(
                    MatchPair("Shkrirja", "Nga e ngurtë -> e lëngët"),
                    MatchPair("Kondensimi", "Nga e gaztë -> e lëngët"),
                    MatchPair("Vlimi i ujit", "Ndodh në 100 °C")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Lëndët e lëngëta marrin formën e enës ku hidhen, por ruajnë vëllimin.", true),
                    TrueFalseItem("Kur ajri brenda një shisheje ngrohet, grimcat lëvizin më ngadalë.", false),
                    TrueFalseItem("Kripa e tretur në ujë mund të ndahet përsëri duke avulluar ujin.", true)
                ),
                steps = listOf(
                    "1. Vëzhgoj vetitë e lëndës (formën, rrjedhshmërinë, përhapjen)",
                    "2. Mat temperaturën me termometër gjatë ngrohjes ose ftohjes",
                    "3. Zgjedh metodën e duhur për ndarjen e përzierjeve (filtrim/avullim)"
                )
            )
        }
        if ("tingull" in text || "dridh" in text || "fortësia" in text || "lartësia" in text || "instrument" in text) {
            return TopicModule(
                summary = listOf(
                    "Tingulli prodhohet nga dridhja e trupave dhe përhapet përmes lëndëve të ngurta, të lëngëta dhe të gazta (ajrit).",
                    "Fortësia e tingullit (i fortë/i butë) matet me decibelë (dB) dhe varet nga madhësia e dridhjes.",
                    "Lartësia e tingullit (i lartë/i ulët) varet nga shpejtësia e dridhjes: telat e shkurtër ose të hollë prodhojnë tinguj më të lartë."
                ),
                task = "Krijo një telefon me dy gota kartoni dhe një spango të tendosur dhe provoje me një shok ose prind.",
                quiz = listOf(
                    QuizQuestion("Si prodhohet çdo tingull në natyrë dhe te instrumentet muzikore?", listOf("Nga dridhja e trupave", "Nga drita e diellit", "Nga magnetizmi", "Nga ngrirja"), 0, "Pa dridhje nuk ka tingull; kur ndalon dridhja, ndalon edhe tingulli."),
                    QuizQuestion("Në cilin mjedis përhapet më shpejt tingulli?", listOf("Në trupat e ngurtë (p.sh., druri ose metali)", "Në ajër", "Në hapësirën boshe (zbrazëti)", "Në jastëk"), 0, "Grimcat e trupave të ngurtë janë shumë pranë, prandaj e përcjellin tingullin më shpejt."),
                    QuizQuestion("Me cilën njësi matet fortësia e tingullit?", listOf("Decibel (dB)", "Metër (m)", "Gram (g)", "Gradë Celsius (°C)"), 0, "Matësi i nivelit të zhurmës mat fortësinë e tingullit në decibelë (dB)."),
                    QuizQuestion("Cili tel i kitarës prodhon tingull më të lartë (më të hollë)?", listOf("Teli më i hollë dhe më i shkurtër", "Teli më i trashë dhe më i gjatë", "Teli i liruar", "Asnjëri"), 0, "Telat e shkurtër e të hollë dridhen më shpejt dhe japin tinguj të lartë."),
                    QuizQuestion("Cilat materiale përdoren për të izoluar (zvogëluar) zhurmat?", listOf("Materialet e buta si sfungjeri, leshi dhe perdet e trasha", "Pllakat e metalit", "Xhami i hollë", "Të bërtiturat"), 0, "Materialet e buta thithin dridhjet e tingullit dhe ulin zhurmën.")
                ),
                pairs = listOf(
                    MatchPair("Burimi i tingullit", "Dridhja e trupit"),
                    MatchPair("Fortësia e tingullit", "I fortë ose i butë (dB)"),
                    MatchPair("Lartësia e tingullit", "I lartë ose i ulët")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Tingulli mund të udhëtojë nëpër ujë, ajër dhe trupa të ngurtë.", true),
                    TrueFalseItem("Një goditje e fortë në daulle prodhon një tingull të butë.", false),
                    TrueFalseItem("Kur fryjmë në një shishe me më shumë ujë, kolona e ajrit është më e shkurtër dhe tingulli më i lartë.", true)
                ),
                steps = listOf(
                    "1. Identifikoj pjesën që dridhet (teli, membrana, kolona e ajrit)",
                    "2. Dalloj ndryshimin midis fortësisë (volumit) dhe lartësisë së tingullit",
                    "3. Mbroj dëgjimin nga zhurmat e larta mbi 85 dB"
                )
            )
        }
        if ("elektricitet" in text || "qark" in text || "çelës" in text || "përcjellës" in text || "magnet" in text) {
            return TopicModule(
                summary = listOf(
                    "Qarku i thjeshtë elektrik përbëhet nga burimi i energjisë (pila/bateria), telat përcjellës, llamba dhe çelësi elektrik.",
                    "Rryma elektrike rrjedh vetëm kur qarku është i mbyllur; kur çelësi hapet, qarku ndërpritet dhe llamba fiket.",
                    "Magnetët kanë dy pole (N dhe S): polet e njëjta shtyhen (N–N), ndërsa polet e kundërta tërhiqen (N–S)."
                ),
                task = "Vizato skemën e një qarku elektrik të mbyllur me pilë, çelës dhe llambë, dhe listo 3 materiale magnetike.",
                quiz = listOf(
                    QuizQuestion("Kur ndizet llamba në një qark të thjeshtë elektrik?", listOf("Kur çelësi është i mbyllur dhe qarku është i plotë pa shkëputje", "Kur çelësi është i hapur", "Kur mungon pila", "Kur telat janë prej plastike"), 0, "Rryma kalon vetëm në një qark të mbyllur."),
                    QuizQuestion("Cili material është përcjellës i mirë i elektricitetit?", listOf("Bakri dhe metalet", "Plastika", "Goma", "Druri i thatë"), 0, "Metalet si bakri përcjellin rrymën, ndërsa plastika dhe goma janë veçues."),
                    QuizQuestion("Çfarë ndodh kur afrojmë Polin e Veriut (N) të një magneti me Polin e Veriut (N) të një magneti tjetër?", listOf("Shtyhen (largohen nga njëri-tjetri)", "Tërhiqen fort", "Shkrihen", "Nuk veprojnë fare"), 0, "Polet e njëjta shtyhen; polet e kundërta (N dhe S) tërhiqen."),
                    QuizQuestion("Cili objekt tërhiqet nga magneti?", listOf("Kapësja e letrave prej çeliku/hekuri", "Goma e fshirjes", "Vizorja plastike", "Fleta e fletores"), 0, "Magneti tërheq materiale magnetike si hekuri, çeliku dhe nikeli."),
                    QuizQuestion("Cila është një rregull jetike e sigurisë me elektricitetin?", listOf("Asnjëherë mos prek prizat apo pajisjet elektrike me duar të lagura", "Fusim tela në prizë", "Luajmë pranë shtyllave të tensionit të lartë", "Përdorim kabllo të zhveshura"), 0, "Uji përcjell elektricitetin e rrjetit, i cili është shumë i rrezikshëm.")
                ),
                pairs = listOf(
                    MatchPair("Qark i mbyllur", "Llamba ndizet"),
                    MatchPair("Veçues elektrik", "Plastika dhe goma"),
                    MatchPair("Polet N dhe S", "Tërhiqen me njëri-tjetrin")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Pila (bateria) i jep energji rrymës elektrike në qark.", true),
                    TrueFalseItem("Magneti tërheq edhe drurin, qelqin dhe plastikën.", false),
                    TrueFalseItem("Çelësi elektrik shërben për ta hapur dhe mbyllur qarkun në mënyrë të sigurt.", true)
                ),
                steps = listOf(
                    "1. Lidh pilën, çelësin dhe llambën me tela përcjellës në një lak të mbyllur",
                    "2. Testoj materialet për të dalluar përcjellësit nga veçuesit",
                    "3. Eksploroj forcat e tërheqjes dhe shtyrjes së poleve magnetike"
                )
            )
        }
    }

    // 4. HISTORI
    if (subjId == "histori") {
        if ("historia ime" in text || "burimet" in text || "kujtimeve" in text || "vija e kohës" in text || "familjes" in text || "lojërat" in text || "festat" in text) {
            return TopicModule(
                summary = listOf(
                    "Historia studion jetën e njerëzve në të shkuarën përmes burimeve historike: materiale (objekte), të shkruara (libra), gojore (rrëfime) dhe pamore (fotografi).",
                    "Vija e kohës rendit ngjarjet nga më e hershmja te më e vonshmja; 1 dekadë = 10 vjet, 1 shekull = 100 vjet, 1 mijëvjeçar = 1 000 vjet.",
                    "Pema e familjes tregon brezat (gjyshërit, prindërit, fëmijët) dhe lidhjet tona farefisnore."
                ),
                task = "Ndërto vijën e kohës së jetës sate me 4 ngjarje të rëndësishme (lindja, hapat e parë, klasa 1, klasa 4).",
                quiz = listOf(
                    QuizQuestion("Cilit lloj burimi historik i përkasin fotografitë e vjetra të familjes?", listOf("Burimeve pamore", "Burimeve gojore", "Burimeve të shkruara", "Burimeve muzikore"), 0, "Fotografitë, pikturat dhe filmat janë burime pamore."),
                    QuizQuestion("Sa dekada ka një shekull (100 vjet)?", listOf("10 dekada", "100 dekada", "5 dekada", "20 dekada"), 0, "100 : 10 = 10 dekada."),
                    QuizQuestion("Si renditen ngjarjet në vijën e kohës?", listOf("Nga e majta në të djathtë, nga ngjarja më e hershme te më e reja", "Nga më e reja te më e vjetra", "Pa asnjë radhë", "Vetëm sipas ngjyrës"), 0, "Vija e kohës tregon rrjedhën kronologjike të ngjarjeve."),
                    QuizQuestion("Çfarë tregon pema gjenealogjike e familjes?", listOf("Brezat dhe lidhjet e gjakut në familje", "Llojet e pemëve pyjore", "Harta e rrugëve", "Kalendarin shkollor"), 0, "Pema e familjes paraqet stërgjyshërit, gjyshërit, prindërit dhe fëmijët."),
                    QuizQuestion("Cila nga këto është festë kombëtare zyrtare e Shqipërisë?", listOf("28 Nëntori — Dita e Flamurit dhe Pavarësisë", "Dita e parë e pranverës", "Ditëlindja e shokut", "Dita e sportit"), 0, "28 Nëntori është festa më e madhe kombëtare e shqiptarëve.")
                ),
                pairs = listOf(
                    MatchPair("Burim material", "Monedha e enë të lashta"),
                    MatchPair("1 shekull", "100 vjet"),
                    MatchPair("Burim gojor", "Këngët dhe tregimet e gjyshërve")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Librat, letrat dhe dokumentet e vjetra janë burime të shkruara.", true),
                    TrueFalseItem("Një mijëvjeçar ka 100 vjet.", false),
                    TrueFalseItem("Muzeu ruan dhe ekspozon objekte të rëndësishme nga e kaluara.", true)
                ),
                steps = listOf(
                    "1. Mbledh burime të ndryshme historike (foto, objekte, rrëfime)",
                    "2. Vendos datat e ngjarjeve në vijën e kohës",
                    "3. Krahasoj mënyrën e jetesës së familjes dikur dhe sot"
                )
            )
        }
        if ("arbër" in text || "skënderbe" in text || "lezh" in text || "kruj" in text || "berat" in text || "gjirokast" in text || "trashëgim" in text) {
            return TopicModule(
                summary = listOf(
                    "Në Mesjetë pasardhësit e ilirëve u quajtën arbër dhe krijuan principata të fuqishme (Kastriotët, Topiajt, Balshajt, Arianitët).",
                    "Gjergj Kastrioti Skënderbeu bashkoi princat shqiptarë në Besëlidhjen e Lezhës (2 Mars 1444) dhe udhëhoqi qëndresën 25-vjeçare me qendër në Krujë.",
                    "Berati dhe Gjirokastra janë qytete-muze të mbrojtura nga UNESCO për arkitekturën e tyre unike."
                ),
                task = "Përshkruaj me 4 fjali rëndësinë e Besëlidhjes së Lezhës dhe figurën e Gjergj Kastriotit Skënderbeut.",
                quiz = listOf(
                    QuizQuestion("Kur u mbajt Besëlidhja e Lezhës e thirrur nga Skënderbeu?", listOf("2 Mars 1444", "28 Nëntor 1912", "7 Mars 1887", "22 Nëntor 1908"), 0, "Më 2 Mars 1444 princat shqiptarë u bashkuan në Lezhë."),
                    QuizQuestion("Cila kala ishte kryeqendra e qëndresës së Skënderbeut?", listOf("Kalaja e Krujës", "Kalaja e Rozafës", "Kalaja e Ali Pashës", "Kalaja e Lëkursit"), 0, "Kalaja e Krujës u bë simbol i pamposhtur i lirisë."),
                    QuizQuestion("Cilët dy qytete shqiptare njihen si qytete-muze në listën e UNESCO-s?", listOf("Berati dhe Gjirokastra", "Fieri dhe Lushnja", "Kavaja dhe Peqini", "Librazhdi dhe Përrenjasi"), 0, "Berati (qyteti i një mbi një dritareve) dhe Gjirokastra (qyteti i gurtë) mbrohen nga UNESCO."),
                    QuizQuestion("Çfarë simboli kishte stema e familjes së Kastriotëve?", listOf("Shqiponjën e zezë dykrenare në fushë të kuqe", "Një luan të artë", "Një anije me vela", "Një yll të bardhë"), 0, "Flamuri i Kastriotëve u bë flamuri kombëtar i shqiptarëve."),
                    QuizQuestion("Si quheshin shqiptarët në periudhën e Mesjetës?", listOf("Arbër (Arbëreshë)", "Dardanë", "Taulantë", "Helenë"), 0, "Vendi quhej Arbëri dhe banorët quheshin arbër.")
                ),
                pairs = listOf(
                    MatchPair("2 Mars 1444", "Besëlidhja e Lezhës"),
                    MatchPair("Kalaja e Krujës", "Kryeqendra e Skënderbeut"),
                    MatchPair("Berati & Gjirokastra", "Qytete-muze të UNESCO-s")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Bashkimi i princave shqiptarë i bëri ata më të fortë përballë pushtuesve.", true),
                    TrueFalseItem("Skënderbeu u kthye në Krujë më 28 Nëntor 1443.", true),
                    TrueFalseItem("Veshjet tradicionale dhe zejtaria nuk janë pjesë e trashëgimisë kulturore.", false)
                ),
                steps = listOf(
                    "1. Kuptoj rëndësinë e bashkimit të princave arbërorë në Lezhë",
                    "2. Njoh betejat heroike të Skënderbeut në Krujë",
                    "3. Vlerësoj dhe ruaj kalatë, qytetet-muze dhe veshjet popullore"
                )
            )
        }
        if ("ilir" in text || "butrint" in text || "apoloni" in text || "durrës" in text || "lashtësi" in text || "mite" in text) {
            return TopicModule(
                summary = listOf(
                    "Ilirët janë paraardhësit e lashtë të shqiptarëve që banonin në pjesën perëndimore të Gadishullit Ballkanik (Ilirik).",
                    "Fiset kryesore ilire ishin: taulantët, ardianët, dardanët, molosët, kaonët dhe enkelejtë.",
                    "Qytetet antike si Butrinti, Apolonia dhe Durrësi (Dyrrahu) kishin mure rrethuese, teatro, tempuj dhe porte të zhvilluara."
                ),
                task = "Zgjidh një qytet antik (Butrintin, Apoloninë ose Durrësin) dhe shkruaj 3 fakte interesante për të.",
                quiz = listOf(
                    QuizQuestion("Cili nga këta ishte një fis i njohur ilir?", listOf("Ardianët dhe Dardanët", "Vikingët", "Spartanët", "Romakët"), 0, "Ardianët, dardanët, taulantët dhe molosët ishin fise të njohura ilire."),
                    QuizQuestion("Me çfarë dalloheshin ilirët në detari?", listOf("Me ndërtimin e anijeve të shpejta e të lehta të quajtura 'liburna'", "Me nëndetëse", "Me anije me avull", "Nuk lundronin kurrë"), 0, "Liburnat ilire ishin anije kaq të shpejta sa i kopjuan edhe romakët."),
                    QuizQuestion("Cila ndërtesë antike në Butrint dhe Apoloni shërbente për shfaqje artistike?", listOf("Teatri antik", "Stacioni i trenit", "Aeroporti", "Fabrika"), 0, "Teatri i Butrintit ruhet edhe sot dhe pret shfaqje kulturore."),
                    QuizQuestion("Si quhej Durrësi në lashtësi?", listOf("Dyrrah (Epidamn)", "Skodra", "Lissus", "Aulona"), 0, "Durrësi i lashtë quhej Epidamn dhe më pas Dyrrah."),
                    QuizQuestion("Kush ishte mbretëresha e famshme e fisit ilir të ardianëve?", listOf("Mbretëresha Teuta", "Rozafa", "Kleopatra", "Helena"), 0, "Mbretëresha Teuta udhëhoqi mbretërinë ardiane me qendër në Shkodër.")
                ),
                pairs = listOf(
                    MatchPair("Liburna", "Anije e shpejtë ilire"),
                    MatchPair("Butrinti", "Qytet antik i mbrojtur nga UNESCO"),
                    MatchPair("Dyrrahu", "Emri i lashtë i Durrësit")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Ilirët merreshin me bujqësi, blegtori, zejtari, tregti dhe lundrim.", true),
                    TrueFalseItem("Apolonia ndodhet në veri të Shqipërisë, pranë Kukësit.", false),
                    TrueFalseItem("Legjendat dhe mitet ruajnë kujtimet e lashta të popullit tonë.", true)
                ),
                steps = listOf(
                    "1. Gjej në hartë shtrirjen e fiseve ilire dhe qyteteve antike",
                    "2. Njoh monumentet e lashta (muret, teatrot, mozaikët)",
                    "3. Kuptoj vazhdimësinë iliro-arbërore-shqiptare"
                )
            )
        }
        return TopicModule(
            summary = listOf(
                "Rilindja Kombëtare Shqiptare punoi për hapjen e shkollave shqipe, gjuhën dhe pavarësinë e vendit (Vëllezërit Frashëri, Pashko Vasa, Kostandin Kristoforidhi).",
                "Mësonjëtorja e Parë Shqipe u hap në Korçë më 7 Mars 1887; Kongresi i Manastirit (1908) miratoi alfabetin e sotëm.",
                "Më 28 Nëntor 1912, Ismail Qemali shpalli Pavarësinë e Shqipërisë në Vlorë dhe ngriti Flamurin Kombëtar."
            ),
            task = "Shkruaj tri datat kryesore të Rilindjes e Pavarësisë (1887, 1908, 1912) dhe ngjarjen që lidhet me secilën.",
            quiz = listOf(
                QuizQuestion("Ku dhe kur u hap Mësonjëtorja e Parë Shqipe?", listOf("Në Korçë, më 7 Mars 1887", "Në Vlorë, më 28 Nëntor 1912", "Në Manastir, më 1908", "Në Lezhë, më 1444"), 0, "Prandaj 7 Marsi festohet çdo vit si Dita e Mësuesit."),
                QuizQuestion("Çfarë vendosi Kongresi i Manastirit në vitin 1908?", listOf("Miratoi alfabetin e njësuar të gjuhës shqipe", "Shpalli pavarësinë", "Ndërtoi kalanë e Krujës", "Hapi portin e Durrësit"), 0, "Kongresi i Manastirit bashkoi shqiptarët rreth një alfabeti të vetëm."),
                QuizQuestion("Kush e ngriti flamurin dhe shpalli Pavarësinë e Shqipërisë në Vlorë më 28 Nëntor 1912?", listOf("Ismail Qemali", "Pandeli Sotiri", "Naim Frashëri", "Marin Barleti"), 0, "Ismail Qemali ishte kryetari i qeverisë së parë të Shqipërisë së pavarur."),
                QuizQuestion("Cilat janë tri simbolet kombëtare të Republikës së Shqipërisë?", listOf("Flamuri Kombëtar, Himni Kombëtar dhe Stema", "Harta, pasaporta dhe leku", "Shkolla, libri dhe lapsi", "Mali, lumi dhe deti"), 0, "Flamuri, Himni ('Rreth flamurit të përbashkuar') dhe Stema janë simbolet tona kombëtare."),
                QuizQuestion("Kush e shkroi tekstin e Himnit Kombëtar të Shqipërisë?", listOf("Asdreni (Aleksandër Stavre Drenova)", "Gjergj Fishta", "Migjeni", "Fan Noli"), 0, "Asdreni shkroi vargjet e Himnit Kombëtar.")
            ),
            pairs = listOf(
                MatchPair("7 Mars 1887", "Mësonjëtorja e Parë Shqipe (Korçë)"),
                MatchPair("1908", "Kongresi i Manastirit (Alfabeti)"),
                MatchPair("28 Nëntor 1912", "Shpallja e Pavarësisë (Vlorë)")
            ),
            trueFalseItems = listOf(
                TrueFalseItem("7 Marsi festohet si Dita e Mësuesit në kujtim të Mësonjëtores së Korçës.", true),
                TrueFalseItem("Pavarësia e Shqipërisë u shpall në Shkodër.", false),
                TrueFalseItem("Simbolet kombëtare duhen respektuar nga çdo qytetar.", true)
            ),
            steps = listOf(
                "1. Njoh përpjekjet e rilindësve për gjuhën dhe shkollën shqipe",
                "2. Rendit ngjarjet nga viti 1887 -> 1908 -> 1912",
                "3. Respektoj Flamurin, Himnin dhe Stemën Kombëtare"
            )
        )
    }

    return null
}
