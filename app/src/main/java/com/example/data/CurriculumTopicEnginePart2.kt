package com.example.data

internal fun matchTopicModulePart2(subjId: String, text: String): TopicModule? {
    // 5. QYTETARI
    if (subjId == "qytetari") {
        if ("individ" in text || "identitet" in text || "veçantë" in text || "rregulla" in text || "ligje" in text || "drejtat" in text || "përgjegjës" in text || "bashkëpunim" in text || "mendimit" in text) {
            return TopicModule(
                summary = listOf(
                    "Çdo fëmijë ka të drejta themelore (të jetojë i sigurt, të shkollohet, të luajë, të shprehë mendimin), të cilat mbrohen nga Konventa e OKB-së.",
                    "Çdo e drejtë shoqërohet me përgjegjësi: të respektojmë prindërit, mësuesit, shokët dhe rregullat e përbashkëta.",
                    "Rregullat dhe ligjet vendosin rend, drejtësi dhe siguri për të gjithë në familje, shkollë dhe shoqëri."
                ),
                task = "Shkruaj 3 të drejta të fëmijëve dhe 3 përgjegjësi që ke ti në klasë.",
                quiz = listOf(
                    QuizQuestion("Pse janë të nevojshme rregullat në klasë dhe në lojë?", listOf("Për të ruajtur rendin, drejtësinë dhe sigurinë e të gjithëve", "Për t'i penguar fëmijët të luajnë", "Vetëm për mësuesit", "Nuk kanë asnjë dobi"), 0, "Rregullat sigurojnë që çdo nxënës të ketë mundësi të barabarta të mësojë e të luajë."),
                    QuizQuestion("Cila nga këto është një e drejtë themelore e fëmijëve?", listOf("E drejta për arsim dhe kujdes shëndetësor", "E drejta për të prishur bankat", "E drejta për të mos respektuar askënd", "E drejta për të kaluar me semafor të kuq"), 0, "Arsimi, shëndeti dhe mbrojtja janë të drejta bazë të fëmijëve."),
                    QuizQuestion("Si zgjidhet më mirë një mosmarrëveshje ndërmjet dy shokëve?", listOf("Duke biseduar me qetësi dhe duke dëgjuar njëri-tjetrin", "Duke u grindur", "Duke mos folur kurrë më", "Duke prishur lodrat"), 0, "Komunikimi paqësor dhe mirëkuptimi zgjidhin çdo konflikt."),
                    QuizQuestion("Çfarë do të thotë të respektosh mendimin ndryshe?", listOf("Ta dëgjosh shokun me mirësjellje edhe kur nuk mendon njësoj si ti", "Ta qeshësh kur flet", "Ta detyrosh të mendojë si ti", "Ta ndërpresësh"), 0, "Të gjithë njerëzit janë të barabartë dhe kanë të drejtën e mendimit të lirë."),
                    QuizQuestion("Cila përgjegjësi i takon nxënësit në shkollë?", listOf("Të përgatisë mësimet dhe të mbajë pastër mjedisin e klasës", "Të thyejë dritaret", "Të vonohet çdo ditë", "Të hedhë letra në dysheme"), 0, "Përgjegjësia tregon kujdes dhe respekt për veten dhe të tjerët.")
                ),
                pairs = listOf(
                    MatchPair("E drejta për arsim", "Përgjegjësia për të mësuar"),
                    MatchPair("Konflikti në lojë", "Zgjidhet me bisedë paqësore"),
                    MatchPair("Ligjet dhe rregullat", "Garantojnë siguri dhe drejtësi")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Të gjithë fëmijët kanë të drejta të barabarta pavarësisht gjinisë, gjuhës apo prejardhjes.", true),
                    TrueFalseItem("Rregullat vlejnë vetëm për të rriturit dhe jo për fëmijët.", false),
                    TrueFalseItem("Bashkëpunimi në grup na ndihmon të arrijmë rezultate më të mira.", true)
                ),
                steps = listOf(
                    "1. Njoh të drejtat e mia dhe të shokëve të mi",
                    "2. Zbatoj rregullat në familje, shkollë dhe komunitet",
                    "3. Bashkëpunoj me mirësjellje dhe zgjidh mosmarrëveshjet me dialog"
                )
            )
        }
        if ("kultur" in text || "tradit" in text) {
            return TopicModule(
                summary = listOf(
                    "Kultura përfshin gjuhën, zakonet, traditat, veshjet, këngët, vallet, gatimet dhe artin e një populli.",
                    "Trashëgimia kulturore ndahet në materiale (kalatë, urat e gurta, veshjet) dhe shpirtërore (iso-polifonia, legjendat, mikpritja).",
                    "Njohja e traditave të krahinave shqiptare dhe respekti për kulturat e botës pasurojnë shoqërinë."
                ),
                task = "Përshkruaj një festë, valle ose gatim tradicional të krahinës sate.",
                quiz = listOf(
                    QuizQuestion("Cili nga këta është element i trashëgimisë kulturore shpirtërore?", listOf("Iso-polifonia dhe legjendat popullore", "Ura e Mesit", "Kalaja e Beratit", "Një qilim i vjetër"), 0, "Këngët, vallet, gjuha dhe legjendat janë trashëgimi shpirtërore (jomateriale)."),
                    QuizQuestion("Cili është një tipar i njohur i traditës shqiptare në mbarë botën?", listOf("Mikpritja dhe besa", "Mbyllja e dyerve për miqtë", "Harresa e gjuhës", "Mosrespektimi i të moshuarve"), 0, "Mikpritja shqiptare është një vlerë e çmuar kulturore."),
                    QuizQuestion("Si duhet të sillemi ndaj kulturave dhe zakoneve të popujve të tjerë?", listOf("Me kureshtje dhe respekt", "Me tallje", "Me frikë", "Duke i injoruar"), 0, "Larmia kulturore e bën botën më të bukur dhe të pasur."),
                    QuizQuestion("Cila veshje tradicionale shqiptare është e njohur në botë?", listOf("Xhubleta dhe fustanella", "Kimonoja", "Sombreroja", "Kilti skocez"), 0, "Xhubleta shqiptare (4000-vjeçare) është pjesë e trashëgimisë së UNESCO-s."),
                    QuizQuestion("Ku ruhen objektet e lashta të kulturës sonë?", listOf("Në muze dhe galeri", "Në supermarkete", "Në stacione autobusi", "Në fabrika"), 0, "Muzetë etnografikë dhe historikë ruajnë thesaret kulturore.")
                ),
                pairs = listOf(
                    MatchPair("Trashëgimi materiale", "Kalatë, veshjet, urat e gurta"),
                    MatchPair("Trashëgimi shpirtërore", "Këngët, vallet, gjuha, besa"),
                    MatchPair("Xhubleta", "Veshje e lashtë shqiptare (UNESCO)")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Gjuha shqipe është elementi më i rëndësishëm i kulturës sonë kombëtare.", true),
                    TrueFalseItem("Të gjitha krahinat e Shqipërisë kanë saktësisht të njëjtën veshje dhe valle.", false),
                    TrueFalseItem("Ruajtja e traditave na lidh me historinë e paraardhësve tanë.", true)
                ),
                steps = listOf(
                    "1. Zbuloj zakonet, veshjet dhe festat e krahinës sime",
                    "2. Dalloj trashëgiminë materiale nga ajo shpirtërore",
                    "3. Respektoj larminë kulturore në klasë dhe në botë"
                )
            )
        }
        if ("komunitet" in text || "institucion" in text || "siguria" in text || "rrug" in text || "emergjenc" in text || "mjedisi" in text || "3r" in text || "vullnetar" in text) {
            return TopicModule(
                summary = listOf(
                    "Në komunitet shërbejnë institucione publike: shkolla, spitali, bashkia, policia dhe shërbimi zjarrfikës (numri i urgjencës 112).",
                    "Siguria në rrugë kërkon respektimin e semaforit, vijave të bardha dhe veshjen e kaskës kur ngasim biçikletën.",
                    "Parimi 3R (Redukto, Ripërdor, Riciklo) dhe vullnetarizmi ndihmojnë në mbrojtjen e mjedisit dhe pronës publike."
                ),
                task = "Vizato 3 shenja rrugore që sheh rrugës për në shkollë dhe shpjego kuptimin e tyre.",
                quiz = listOf(
                    QuizQuestion("Cili është numri unik i emergjencave (policia, ambulanca, zjarrfikësit) në Shqipëri?", listOf("112", "999", "555", "100"), 0, "112 është numri falas i emergjencave në Shqipëri dhe Evropë."),
                    QuizQuestion("Çfarë tregojnë tri shkronjat e parimit ekologjik 3R?", listOf("Redukto, Ripërdor, Riciklo", "Rri, Rregullo, Rrit", "Rrugë, Rrotë, Rregull", "Respekto, Ruaj, Rreziko"), 0, "3R: Redukto (pakëso mbetjet), Ripërdor sendet dhe Riciklo materialet."),
                    QuizQuestion("Çfarë duhet të vendosim gjithmonë në kokë kur ngasim biçikletën?", listOf("Kaskën mbrojtëse", "Kufje me muzikë të lartë", "Një çantë të rëndë", "Asgjë"), 0, "Kaska mbron kokën në rast rrëzimi."),
                    QuizQuestion("Cili institucion kujdeset për pastrimin e rrugëve, parqet dhe ndriçimin e qytetit?", listOf("Bashkia", "Spitali", "Posta", "Banka"), 0, "Bashkia administron shërbimet publike të qytetit ose fshatit."),
                    QuizQuestion("Si veprojmë nëse bie tërmet ndërsa jemi në klasë?", listOf("Ruajmë qetësinë, mbrojmë kokën nën bankën e fortë dhe dalim me radhë pas lëkundjes", "Vrapojmë me panik nëpër shkallë", "Shtyjmë shokët", "Qëndrojmë pranë dritareve me xham"), 0, "Qetësia dhe mbrojtja e kokës nën bankë ose kornizë dere janë jetike.")
                ),
                pairs = listOf(
                    MatchPair("Numri 112", "Urgjenca (Polici, Zjarrfikës, Spital)"),
                    MatchPair("Shenja rrethore blu", "Detyrim (p.sh., korsi biçikletash)"),
                    MatchPair("Vullnetarizmi", "Ndihmë pa shpërblim për komunitetin")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Këmbësorët ecin gjithmonë në trotuar dhe kalojnë te vijat e bardha.", true),
                    TrueFalseItem("Stolat e parkut janë pronë publike dhe mund t'i dëmtojmë.", false),
                    TrueFalseItem("Kur ecim në errësirë pranë rrugës, veshjet me ngjyra të çelëta ose reflektuese na bëjnë më të dukshëm.", true)
                ),
                steps = listOf(
                    "1. Njoh institucionet që u shërbejnë qytetarëve në komunitet",
                    "2. Zbatoj me përpikëri sinjalistikën rrugore si këmbësor dhe çiklist",
                    "3. Kujdesem për pastërtinë e hapësirave publike sipas parimit 3R"
                )
            )
        }
        return TopicModule(
            summary = listOf(
                "Njerëzit punojnë në profesione të ndryshme (mësues, mjek, bujk, inxhinier, zejtar) për të siguruar të ardhura dhe për t'i shërbyer shoqërisë.",
                "Të mirat materiale janë objekte të prekshme (buka, libri, veshjet), ndërsa shërbimet janë veprimtari të dobishme (mësimdhënia, transporti, mjekimi).",
                "Buxheti familjar balancon të ardhurat me shpenzimet, duke u dhënë përparësi nevojave jetike para dëshirave."
            ),
            task = "Ndaj në dy kolona 6 gjëra që përdor në shtëpi: 3 'Nevoja' dhe 3 'Dëshira'.",
            quiz = listOf(
                QuizQuestion("Cili nga këta është një shërbim dhe jo një e mirë materiale?", listOf("Kontrolli te mjeku dhe udhëtimi me autobus", "Një palë këpucë", "Një mollë", "Një fletore"), 0, "Mjekimi dhe transporti janë shërbime; këpucët dhe fletorja janë të mira materiale."),
                QuizQuestion("Si quhet personi që blen dhe përdor produkte e shërbime?", listOf("Konsumator", "Prodhues", "Arkitekt", "Fermer"), 0, "Konsumatori blen dhe konsumon të mirat e prodhuara."),
                QuizQuestion("Çfarë duhet të plotësojë së pari një familje me buxhetin e saj?", listOf("Nevojat themelore (ushqimi, uji, energjia, veshja)", "Lodrat e shtrenjta", "Udhëtimet luksoze", "Embëlsirat çdo ditë"), 0, "Nevojat janë të domosdoshme për jetën, ndërsa dëshirat plotësohen kur teprojnë mjete."),
                QuizQuestion("Pse është i rëndësishëm kursimi i parave dhe i burimeve (ujit, dritave)?", listOf("Për të pasur rezerva për të ardhmen dhe për të mbrojtur mjedisin", "Sepse nuk do t'i përdorim kurrë", "Për t'i fshehur", "Nuk ka asnjë rëndësi"), 0, "Kursimi na ndihmon në raste të papritura dhe ul shpenzimet."),
                QuizQuestion("Kush i prodhon drithërat, frutat dhe perimet që hamë?", listOf("Bujku (fermeri)", "Rrobaqepësi", "Postieri", "Mekaniku"), 0, "Bujqit punojnë tokën dhe prodhojnë ushqime të freskëta.")
            ),
            pairs = listOf(
                MatchPair("Nevoja jetike", "Ushqimi, uji, strehimi"),
                MatchPair("Dëshirë", "Video-lojë e re ose lodër"),
                MatchPair("Shërbim", "Mësimi në shkollë, mjekimi")
            ),
            trueFalseItems = listOf(
                TrueFalseItem("Çdo profesion i ndershëm është i vlefshëm dhe i nevojshëm për komunitetin.", true),
                TrueFalseItem("Buxheti i shëndetshëm do të thotë të shpenzosh më shumë para sesa fiton.", false),
                TrueFalseItem("Fikja e dritave kur dalim nga dhoma kursen energji elektrike dhe para.", true)
            ),
            steps = listOf(
                "1. Dalloj të mirat materiale nga shërbimet në komunitet",
                "2. Ndaj nevojat e domosdoshme nga dëshirat",
                "3. Planifikoj kursimet dhe menaxhoj me mençuri buxhetin"
            )
        )
    }

    // 6. TIK
    if (subjId == "tik") {
        if ("tekstit" in text || "fonti" in text || "rreshtimi" in text || "tabelave" in text || "rrjetet" in text || "internet" in text || "fjalëkalimet" in text || "netiketa" in text) {
            return TopicModule(
                summary = listOf(
                    "Në programet e përpunimit të tekstit (Word/Writer) mund të ndryshojmë llojin e shkrimit (Font), madhësinë, ngjyrën dhe stilin (Bold, Italic, Underline).",
                    "Interneti lidh miliona kompjutera në botë, por kërkon kujdes: nuk ndajmë kurrë emrin e plotë, adresën, telefonin apo fjalëkalimet.",
                    "Netiketa është tërësia e rregullave të mirësjelljes dhe respektit kur komunikojmë në internet."
                ),
                task = "Shkruaj një paragraf të shkurtër në kompjuter dhe formatoje titullin me shkronja të trasha (Bold) dhe ngjyrë blu.",
                quiz = listOf(
                    QuizQuestion("Cili buton i formatimit i bën shkronjat më të trasha dhe të theksuara?", listOf("B (Bold)", "I (Italic)", "U (Underline)", "Align Left"), 0, "B (Bold) nxjerr në pah fjalët e rëndësishme."),
                    QuizQuestion("Cili është një fjalëkalim i sigurt?", listOf("Një kombinim me shkronja të mëdha, të vogla, numra dhe simbole (p.sh., Klasa4!Star)", "123456", "emri im", "password"), 0, "Fjalëkalimet e gjata me simbole e numra janë shumë të vështira për t'u gjetur."),
                    QuizQuestion("Çfarë duhet të bësh nëse në internet shfaqet një dritare e dyshimtë ose një i panjohur të kërkon foto?", listOf("E mbyll menjëherë dhe njoftoj prindërit ose mësuesin", "I dërgoj adresën e shtëpisë", "Klikoj te çdo reklamë", "I jap fjalëkalimin"), 0, "Prindërit dhe mësuesit janë mbështetja jote më e sigurt online."),
                    QuizQuestion("Çfarë është 'Netiketa'?", listOf("Sjellja e edukuar dhe e respektueshme në internet", "Një lloj kompjuteri", "Një virus", "Një tastierë"), 0, "Netiketa = Etika në Net (internet)."),
                    QuizQuestion("Si quhet lidhja e kompjuterëve me internet pa kabllo?", listOf("Wi-Fi", "USB", "HDMI", "Printer"), 0, "Wi-Fi përdor valë radio për të lidhur pajisjet me rrjetin.")
                ),
                pairs = listOf(
                    MatchPair("B (Bold)", "Shkronja të trasha"),
                    MatchPair("Netiketa", "Mirësjellja në internet"),
                    MatchPair("Privatësia online", "Mos ndaj fjalëkalime e adresa")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Në një dokument teksti mund të shtojmë figura dhe tabela.", true),
                    TrueFalseItem("Është e sigurt t'ua tregojmë fjalëkalimin të gjithë shokëve në internet.", false),
                    TrueFalseItem("Shkrimi me të gjitha shkronjat e mëdha (CAPS LOCK) në mesazhe duket sikur po bërtasim.", true)
                ),
                steps = listOf(
                    "1. Shkruaj dhe formatoj tekstin me font, madhësi dhe rreshtim të rregullt",
                    "2. Kërkoj informacion në faqe të sigurta për fëmijë",
                    "3. Mbroj të dhënat personale dhe respektoj të tjerët në rrjet"
                )
            )
        }
        if ("kompjuter" in text || "pajisjet" in text || "ruajtjes" in text || "skedar" in text || "tastier" in text || "shëndetit" in text || "paint" in text) {
            return TopicModule(
                summary = listOf(
                    "Pajisjet hyrëse (Input) fusin të dhëna në kompjuter (tastiera, mausi, mikrofoni, skaneri); pajisjet dalëse (Output) shfaqin rezultatin (monitori, printeri, altoparlantët).",
                    "Informacioni ruhet në Hard Disk, USB Flash ose në Cloud (Re), i organizuar në skedarë (Files) dhe dosje (Folders).",
                    "Qëndrimi i drejtë para kompjuterit dhe pushimet e shkurtra mbrojnë sytë dhe shtyllën kurrizore."
                ),
                task = "Krijo një dosje me emrin 'Klasa_4' dhe brenda saj ruaj një vizatim të krijuar në Paint.",
                quiz = listOf(
                    QuizQuestion("Cila nga këto është pajisje dalëse (Output) e kompjuterit?", listOf("Monitori dhe printeri", "Tastiera", "Mausi", "Mikrofoni"), 0, "Monitori shfaq figurat në ekran dhe printeri i nxjerr në letër."),
                    QuizQuestion("Për çfarë shërben kujtesa USB Flash?", listOf("Për të ruajtur dhe bartur skedarë nga një kompjuter në tjetrin", "Për të ftohur procesorin", "Për të lidhur ekranin", "Për të pastruar tastierën"), 0, "USB Flash është pajisje e lëvizshme e ruajtjes së të dhënave."),
                    QuizQuestion("Cili program bazë përdoret për të krijuar vizatime digjitale?", listOf("Paint", "Calculator", "Notepad", "Clock"), 0, "Paint ofron furça, forma gjeometrike dhe ngjyra për vizatim."),
                    QuizQuestion("Si duhet të qëndrojmë ulur para kompjuterit?", listOf("Me shpinën drejt dhe ekranin në lartësinë e syve", "Shumë afër ekranit të kërrusur", "Të shtrirë mbi tastierë", "Në errësirë të plotë"), 0, "Qëndrimi ergonomik parandalon lodhjen e syve dhe dhimbjet e shpinës."),
                    QuizQuestion("Çfarë është një 'File' (skedar)?", listOf("Një dokument, foto, këngë ose video e ruajtur në kompjuter", "Kablloja e rrymës", "Butoni i ndezjes", "Ekrani"), 0, "Çdo punë që ruajmë në kompjuter formon një skedar.")
                ),
                pairs = listOf(
                    MatchPair("Pajisje hyrëse (Input)", "Tastiera, mausi, mikrofoni"),
                    MatchPair("Pajisje dalëse (Output)", "Monitori, printeri, bokset"),
                    MatchPair("Dosja (Folder)", "Grupon dhe organizon skedarët")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Tastiera na lejon të shkruajmë edhe shkronjat e gjuhës shqipe 'ë' dhe 'ç'.", true),
                    TrueFalseItem("Printeri është pajisje hyrëse që fut letër brenda kompjuterit.", false),
                    TrueFalseItem("Ruajtja e shpeshtë e punës (Save) parandalon humbjen e saj.", true)
                ),
                steps = listOf(
                    "1. Ndez kompjuterin dhe hap programin e duhur",
                    "2. Krijoj dhe emërtoj saktë dosjet dhe skedarët",
                    "3. Ruaj punën dhe mbyll kompjuterin në mënyrë të rregullt"
                )
            )
        }
        return TopicModule(
            summary = listOf(
                "Algoritmi është një varg i saktë hapash të renditur që çojnë në zgjidhjen e një detyre.",
                "Në mjedisin e programimit Scratch ndërtojmë programe duke bashkuar blloqe me ngjyra (Motion, Looks, Sound, Events, Control).",
                "Blloqet e përsëritjes (Loops si 'repeat 10' ose 'forever') kryejnë një veprim disa herë pa shkruar të njëjtën komandë përsëri."
            ),
            task = "Shkruaj algoritmin me 4 hapa për t'u përgatitur për shkollë në mëngjes.",
            quiz = listOf(
                QuizQuestion("Cila ngjyrë blloqesh në Scratch komandon lëvizjen (move, turn)?", listOf("Blu (Motion)", "Vjollcë (Looks)", "Rozë (Sound)", "E gjelbër (Operators)"), 0, "Blloqet blu (Motion) kontrollojnë pozicionin dhe drejtimin e Sprite-it."),
                QuizQuestion("Me cilin bllok fillon zakonisht një program në Scratch?", listOf("When green flag clicked (Kur klikohet flamuri i gjelbër)", "Stop all", "Hide", "Delete"), 0, "Flamuri i gjelbër nis ekzekutimin e programit."),
                QuizQuestion("Për çfarë shërben blloku 'repeat 10' (përsërit 10 herë)?", listOf("Për të përsëritur veprimet brenda tij 10 herë rresht", "Për të fshirë skenën", "Për të fikur kompjuterin", "Për të ndryshuar gjuhën"), 0, "Ciklet (Loops) e bëjnë kodin më të shkurtër dhe më të zgjuar."),
                QuizQuestion("Si quhet sfondi i skenës në Scratch?", listOf("Backdrop", "Sprite", "Costume", "Script"), 0, "Skena ka sfonde të quajtura Backdrops, ndërsa personazhet quhen Sprites."),
                QuizQuestion("Pse ka rëndësi radha e hapave në një algoritëm?", listOf("Sepse kompjuteri i zbaton komandat fiks sipas radhës që i japim", "Nuk ka asnjë rëndësi", "Kompjuteri i lexon nga fundi", "Algoritmi nuk ka hapa"), 0, "Nëse ndërrojmë radhën e hapave, rezultati mund të dalë i gabuar.")
            ),
            pairs = listOf(
                MatchPair("Motion (Blu)", "Lëvizja dhe rrotullimi i Sprite"),
                MatchPair("Looks (Vjollcë)", "Fjalët (Say Hello) dhe kostumet"),
                MatchPair("Loop (Repeat)", "Përsëritja e veprimeve")
            ),
            trueFalseItems = listOf(
                TrueFalseItem("Edhe receta e gatimit ose larja e dhëmbëve është një algoritëm i përditshëm.", true),
                TrueFalseItem("Në Scratch duhet të shkruajmë kode të vështira me tekst pa blloqe.", false),
                TrueFalseItem("Blloqet e tingullit (Sound) lejojnë shtimin e muzikës dhe efekteve zanore.", true)
            ),
            steps = listOf(
                "1. Zgjedh personazhin (Sprite) dhe sfondin (Backdrop)",
                "2. Vendos bllokun e nisjes (Events) dhe komandat e lëvizjes",
                "3. Testoj programin dhe korrigjoj çdo gabim (Debugging)"
            )
        )
    }

    // 7. ANGLISHT (Young Stars 4)
    if (subjId == "anglisht") {
        if ("module 1" in text || "greetings" in text || "nationalities" in text || "to be" in text || "mixing colours" in text) {
            return TopicModule(
                summary = listOf(
                    "In Module 1 we greet people, count from 1 to 100, and talk about countries and nationalities (Albania – Albanian, Italy – Italian, Greece – Greek).",
                    "We use the verb 'to be' (I am / I'm, He is / He's, We are / We're) with adjectives like tall, short, funny, clever, friendly.",
                    "Mixing primary colours: Red + Yellow = Orange; Blue + Yellow = Green; Red + Blue = Purple."
                ),
                task = "Write 4 sentences introducing yourself: your name, age, country, and favourite colour.",
                quiz = listOf(
                    QuizQuestion("Complete: 'My friend is from Italy. He is ___.'", listOf("Italian", "Italy", "Albanian", "Greek"), 0, "Country: Italy -> Nationality: Italian."),
                    QuizQuestion("Choose the correct form: 'They ___ very friendly and clever.'", listOf("are", "is", "am", "be"), 0, "With 'They' we use 'are'."),
                    QuizQuestion("What colour do you get when you mix blue and yellow?", listOf("Green", "Orange", "Purple", "Pink"), 0, "Blue + Yellow = Green."),
                    QuizQuestion("How do we write the number 45 in English?", listOf("Forty-five", "Fourty-five", "Fifty-four", "Fourteen"), 0, "45 is spelled 'forty-five'."),
                    QuizQuestion("Choose the correct answer to 'Where are you from?'", listOf("I'm from Albania.", "I'm ten years old.", "It's blue.", "Yes, I have."), 0, "'Where are you from?' asks about your country.")
                ),
                pairs = listOf(
                    MatchPair("Albania", "Albanian"),
                    MatchPair("Red + Yellow", "Orange"),
                    MatchPair("I am / He is", "Verb 'to be'")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("In English, countries and nationalities always start with a capital letter.", true),
                    TrueFalseItem("We say 'She am tall'.", false),
                    TrueFalseItem("Mixing red and blue makes purple.", true)
                ),
                steps = listOf(
                    "1. Greet politely: Hello! Nice to meet you!",
                    "2. Use 'I'm from...' and 'I'm...' for country and nationality",
                    "3. Describe friends using adjectives and the verb 'to be'"
                )
            )
        }
        if ("module 2" in text || "family" in text || "have got" in text || "can / can't" in text) {
            return TopicModule(
                summary = listOf(
                    "Family members: mother, father, sister, brother, grandmother, grandfather, aunt, uncle, cousin.",
                    "We use 'have got / has got' to talk about possession and appearance (I've got brown eyes; She's got long hair).",
                    "We use 'can / can't' to express ability (A bird can fly, but it can't swim)."
                ),
                task = "Write 4 sentences using 'have got / has got' and 'can / can't' about your family or pets.",
                quiz = listOf(
                    QuizQuestion("Choose the correct word: 'My brother ___ got a new bike.'", listOf("has", "have", "is", "are"), 0, "With 'he / she / it' we use 'has got'."),
                    QuizQuestion("Complete: 'Fish ___ swim very fast, but they ___ walk.'", listOf("can / can't", "can't / can", "have / has", "is / are"), 0, "Fish can swim, they can't walk."),
                    QuizQuestion("Who is your mother's sister?", listOf("Your aunt", "Your uncle", "Your cousin", "Your grandmother"), 0, "Aunt = tezja / halla."),
                    QuizQuestion("Which room has got a sofa and a TV?", listOf("The living room", "The bathroom", "The garden", "The garage"), 0, "The sofa and TV are in the living room."),
                    QuizQuestion("Make it negative: 'I ___ got a pet snake.'", listOf("haven't", "hasn't", "am not", "can't"), 0, "I have not got = I haven't got.")
                ),
                pairs = listOf(
                    MatchPair("I / You / We / They", "have got"),
                    MatchPair("He / She / It", "has got"),
                    MatchPair("Ability", "can / can't")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("'Can' stays the same for all persons (I can, she can, they can).", true),
                    TrueFalseItem("We say 'She have got blue eyes'.", false),
                    TrueFalseItem("Your uncle's son or daughter is your cousin.", true)
                ),
                steps = listOf(
                    "1. Name family members and rooms of the house",
                    "2. Use 'have got' for I/you/we/they and 'has got' for he/she/it",
                    "3. Talk about abilities with 'can' and 'can't'"
                )
            )
        }
        if ("module 3" in text || "module 4" in text || "continuous" in text || "seasons" in text || "weather" in text || "prepositions" in text) {
            return TopicModule(
                summary = listOf(
                    "Present Continuous (am/is/are + verb-ing) describes actions happening right now (She is reading; They are playing).",
                    "Days of the week, months, and four seasons (Spring, Summer, Autumn, Winter) with weather words (sunny, rainy, windy, snowy).",
                    "Prepositions of time: 'in' (in July, in summer), 'on' (on Monday), 'at' (at 8 o'clock)."
                ),
                task = "Write 3 sentences about what your family is doing right now and what the weather is like today.",
                quiz = listOf(
                    QuizQuestion("Complete: 'Listen! Anna ___ the piano right now.'", listOf("is playing", "plays", "play", "are playing"), 0, "Action happening now -> Present Continuous: is playing."),
                    QuizQuestion("Choose the correct preposition: 'My birthday is ___ May.'", listOf("in", "on", "at", "under"), 0, "We use 'in' before months and seasons (in May, in winter)."),
                    QuizQuestion("Choose the correct preposition: 'We have English ___ Tuesday.'", listOf("on", "in", "at", "to"), 0, "We use 'on' before days of the week (on Tuesday)."),
                    QuizQuestion("What are you wearing when it's cold and snowy?", listOf("A coat, a scarf, and gloves", "Shorts and a T-shirt", "Swimsuit and sunglasses", "Sandals"), 0, "Warm winter clothes protect us from the cold."),
                    QuizQuestion("What time is 'half past seven'?", listOf("7:30", "7:00", "7:15", "6:30"), 0, "Half past seven = 7:30.")
                ),
                pairs = listOf(
                    MatchPair("in", "in August, in summer"),
                    MatchPair("on", "on Monday, on Friday"),
                    MatchPair("at", "at 9 o'clock, at night")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("We add '-ing' to the verb in Present Continuous (e.g., jumping, eating).", true),
                    TrueFalseItem("We say 'on January' instead of 'in January'.", false),
                    TrueFalseItem("Dolphins, whales, and sharks are sea animals.", true)
                ),
                steps = listOf(
                    "1. Use am/is/are + verb-ing for actions happening now",
                    "2. Match seasons with weather and clothes",
                    "3. Use prepositions 'in', 'on', 'at' accurately"
                )
            )
        }
        if ("module 5" in text || "module 6" in text || "day by day" in text || "food" in text || "some / any" in text || "present simple" in text) {
            return TopicModule(
                summary = listOf(
                    "Present Simple describes daily routines and habits: I brush my teeth; He goes to school; She watches TV.",
                    "Food & drinks: countable nouns (apples, eggs, carrots) and uncountable nouns (milk, water, bread, cheese).",
                    "We use 'some' in affirmative sentences (There are some apples) and 'any' in negative/questions (Is there any milk?)."
                ),
                task = "Write 4 sentences about your daily routine and 2 sentences about what is in your fridge using 'some' and 'any'.",
                quiz = listOf(
                    QuizQuestion("Choose the correct verb: 'Tom ___ his teeth every morning.'", listOf("brushes", "brush", "brushing", "is brush"), 0, "In Present Simple with 'he/she/it', verbs ending in -sh take '-es': brushes."),
                    QuizQuestion("Complete: 'Are there ___ bananas on the table?'", listOf("any", "some", "a", "an"), 0, "We use 'any' in questions and negative sentences."),
                    QuizQuestion("Complete: 'There is ___ orange juice in the glass.'", listOf("some", "any", "many", "two"), 0, "In positive sentences with uncountable nouns we use 'some'."),
                    QuizQuestion("Where do you buy medicine?", listOf("At the chemist's (pharmacy)", "At the bakery", "At the toy shop", "At the cinema"), 0, "Chemist's = farmaci."),
                    QuizQuestion("Choose the correct question: '___ she like strawberries?'", listOf("Does", "Do", "Is", "Has"), 0, "Questions with he/she/it in Present Simple start with 'Does'.")
                ),
                pairs = listOf(
                    MatchPair("Every day (Routine)", "Present Simple (He plays)"),
                    MatchPair("Positive sentence", "There is some milk"),
                    MatchPair("Question / Negative", "Is there any bread?")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Adverbs like 'always', 'usually', 'sometimes', 'never' are used with Present Simple.", true),
                    TrueFalseItem("We use 'any' in affirmative sentences like 'I have got any apples'.", false),
                    TrueFalseItem("Fruit and vegetables are healthy food.", true)
                ),
                steps = listOf(
                    "1. Use Present Simple (+s/-es for he/she/it) for daily routines",
                    "2. Distinguish countable and uncountable food items",
                    "3. Apply 'there is / there are' with 'some' and 'any'"
                )
            )
        }
        return TopicModule(
            summary = listOf(
                "Past Simple talks about finished actions in the past: was / were, regular verbs (+ed: played, visited), and irregular verbs (went, saw, ate).",
                "Comparatives compare two things (-er + than: taller than, faster than); Superlatives compare three or more (the + -est: the tallest, the fastest).",
                "We use 'going to' to talk about future holiday plans (I'm going to visit Berat this summer)."
            ),
            task = "Write 3 sentences in the Past Simple about yesterday and 2 sentences comparing two animals.",
            quiz = listOf(
                QuizQuestion("Complete: 'Yesterday we ___ at the museum.'", listOf("were", "was", "are", "is"), 0, "Past Simple of 'to be' for 'we/you/they' is 'were'."),
                QuizQuestion("What is the Past Simple of the irregular verb 'go'?", listOf("went", "goed", "goes", "going"), 0, "'go' is irregular -> 'went' (Yesterday I went to the park)."),
                QuizQuestion("Complete: 'A cheetah is ___ than a lion.'", listOf("faster", "fast", "fastest", "more fast"), 0, "Comparing two animals: adjective + -er + than -> faster than."),
                QuizQuestion("Complete: 'The blue whale is the ___ animal in the world.'", listOf("biggest", "bigger", "big", "most big"), 0, "Superlative form: the + biggest."),
                QuizQuestion("Choose the correct future plan: 'Next summer I ___ travel by plane.'", listOf("am going to", "went", "was", "were"), 0, "We use 'am/is/are going to' for future plans.")
            ),
            pairs = listOf(
                MatchPair("Past Simple (Irregular)", "go -> went, see -> saw"),
                MatchPair("Comparative", "taller than, bigger than"),
                MatchPair("Superlative", "the tallest, the fastest")
            ),
            trueFalseItems = listOf(
                TrueFalseItem("Regular verbs in the Past Simple end in '-ed' (e.g., walked, cleaned).", true),
                TrueFalseItem("We say 'The elephant is small than the mouse'.", false),
                TrueFalseItem("'Was' is used with I, he, she, it in the Past Simple.", true)
            ),
            steps = listOf(
                "1. Use was/were and past verbs (-ed or irregular) for yesterday",
                "2. Use '-er than' to compare two things and 'the -est' for the superlative",
                "3. Express future holiday plans with 'going to'"
            )
        )
    }

    // 8. MUZIKË
    if (subjId == "muzike") {
        if ("instrument" in text || "kor" in text || "orkestr" in text || "popullore" in text || "iso-polifonia" in text || "klasike" in text || "koncerti" in text) {
            return TopicModule(
                summary = listOf(
                    "Instrumentet muzikore ndahen në tri grupe: me tela (violina, kitara, çiftelia, lahuta), me frymë (flauti, klarineta, fyelli) dhe me goditje (daullja, dajrja, ksilofoni).",
                    "Në kor këndojmë së bashku duke dëgjuar njëri-tjetrin dhe duke ndjekur dirigjentin.",
                    "Iso-polifonia popullore shqiptare është shpallur nga UNESCO kryevepër e trashëgimisë gojore të njerëzimit."
                ),
                task = "Dëgjo një këngë popullore ose klasike dhe shkruaj cilat instrumente muzikore arrin të dallosh.",
                quiz = listOf(
                    QuizQuestion("Cili nga këta është instrument popullor shqiptar me tela?", listOf("Çiftelia dhe lahuta", "Flauti", "Daullja", "Tromba"), 0, "Çiftelia dhe lahuta janë instrumente tradicionale shqiptare me tela."),
                    QuizQuestion("Si prodhohet tingulli te flauti, fyelli dhe klarineta?", listOf("Nga dridhja e kolonës së ajrit kur fryjmë", "Nga goditja me shkopinj", "Nga fërkimi i harkut", "Nga bateria"), 0, "Këto janë instrumente frymore."),
                    QuizQuestion("Kush e drejton orkestrën simfonike ose korin?", listOf("Dirigjenti", "Solisti", "Piktori", "Skenografi"), 0, "Dirigjenti jep ritmin dhe hyrjet e instrumenteve."),
                    QuizQuestion("Cila pasuri muzikore shqiptare mbrohet nga UNESCO?", listOf("Iso-polifonia popullore shqiptare", "Muzika elektronike", "Muzika rok", "Asnjë"), 0, "Iso-polifonia është një vlerë unike e trashëgimisë sonë."),
                    QuizQuestion("Në cilin grup bën pjesë ksilofoni dhe dajrja?", listOf("Instrumente me goditje (perkusion)", "Instrumente me tela", "Instrumente me frymë", "Instrumente me tastierë"), 0, "Prodhojnë tingull kur goditen me dorë ose me shkopinj.")
                ),
                pairs = listOf(
                    MatchPair("Instrumente me tela", "Violina, kitara, çiftelia"),
                    MatchPair("Instrumente me frymë", "Flauti, fyelli, klarineta"),
                    MatchPair("Instrumente me goditje", "Daullja, dajrja, ksilofoni")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Këndimi në kor kërkon bashkëpunim, frymëmarrje të rregullt dhe intonacion të saktë.", true),
                    TrueFalseItem("Tromba dhe fyelli janë instrumente me tela.", false),
                    TrueFalseItem("Vallet popullore shqiptare shoqërohen me muzikë dhe veshje tradicionale.", true)
                ),
                steps = listOf(
                    "1. Klasifikoj instrumentet në me tela, me frymë dhe me goditje",
                    "2. Këndoj duke respektuar ritmin dhe shenjat e dirigjentit",
                    "3. Vlerësoj këngët, vallet dhe iso-polifoninë shqiptare"
                )
            )
        }
        return TopicModule(
            summary = listOf(
                "Pentagrami muzikor ka 5 vija dhe 4 fusha; Çelësi i Solit vendoset në vijën e dytë.",
                "Shtatë notat muzikore janë: Do, Re, Mi, Fa, Sol, La, Si.",
                "Vlerat e notave dhe pushimeve: nota e plotë (4 kohë), gjysma (2 kohë), çereku (1 kohë) dhe tetëshja (1/2 kohë)."
            ),
            task = "Vizato një pentagram me 5 vija, vendos Çelësin e Solit në vijën e dytë dhe shkruaj notat nga Do te Sol.",
            quiz = listOf(
                QuizQuestion("Sa vija dhe sa fusha ka pentagrami?", listOf("5 vija dhe 4 fusha", "4 vija dhe 5 fusha", "6 vija dhe 5 fusha", "3 vija dhe 3 fusha"), 0, "Pentagrami ka 5 vija paralele dhe 4 fusha."),
                QuizQuestion("Cila notë shkruhet në vijën e dytë të pentagramit ku nis Çelësi i Solit?", listOf("Nota Sol", "Nota Do", "Nota Fa", "Nota Si"), 0, "Çelësi i Solit e ka marrë emrin pikërisht nga nota Sol në vijën e dytë."),
                QuizQuestion("Sa kohë zgjat nota gjysmë?", listOf("2 kohë", "4 kohë", "1 kohë", "Gjysmë kohe"), 0, "Nota e plotë = 4 kohë; nota gjysmë = 2 kohë; nota çerek = 1 kohë."),
                QuizQuestion("Çfarë tregon masa muzikore 2/4?", listOf("Çdo masë ka 2 kohë çereke", "Çdo masë ka 4 kohë", "Kënga nuk ka ritëm", "Luhet me 24 instrumente"), 0, "Numri lart (2) tregon sa kohë ka masa."),
                QuizQuestion("Për çfarë shërben pushimi muzikor?", listOf("Për të ndërprerë tingullin për një kohë të caktuar", "Për të mbyllur koncertin", "Për të rritur zërin", "Nuk ka rëndësi"), 0, "Pushimi ka të njëjtën vlerë kohore sa nota përkatëse, por në heshtje.")
            ),
            pairs = listOf(
                MatchPair("Nota e plotë", "4 kohë"),
                MatchPair("Nota gjysmë", "2 kohë"),
                MatchPair("Nota çerek", "1 kohë")
            ),
            trueFalseItems = listOf(
                TrueFalseItem("Vijat e pentagramit numërohen nga poshtë lart (1 deri në 5).", true),
                TrueFalseItem("Nota tetëshe zgjat më shumë se nota e plotë.", false),
                TrueFalseItem("Ritmi është rrahja e rregullt e muzikës në kohë.", true)
            ),
            steps = listOf(
                "1. Vizatoj pentagramin dhe Çelësin e Solit në vijën e dytë",
                "2. Lexoj lartësinë e notave në vija dhe fusha",
                "3. Numëroj vlerat kohore të notave dhe pushimeve"
            )
        )
    }

    // 9. ART PAMOR
    if (subjId == "art_pamor") {
        if ("ngjyr" in text || "vijave" in text || "format" in text || "drita" in text || "kompozimi" in text || "gjuhës pamore" in text) {
            return TopicModule(
                summary = listOf(
                    "Ngjyrat parësore (bazë) janë: e kuqja, e verdha dhe bluja; nga përzierja e tyre lindin ngjyrat dytësore (portokalli, e gjelbër, vjollcë).",
                    "Ngjyrat e ngrohta (e kuqe, portokalli, e verdhë) shprehin diell e gjallëri; ngjyrat e ftohta (blu, e gjelbër, vjollcë) shprehin qetësi e freski.",
                    "Vijat (të drejta, të lakuara, të thyera, valëzore) dhe format krijojnë kompozimin artistik."
                ),
                task = "Vizato një peizazh me ngjyra të ngrohta (diell, vjeshtë) dhe një tjetër me ngjyra të ftohta (dimër, det).",
                quiz = listOf(
                    QuizQuestion("Cila ngjyrë fitohet kur përziejmë të kuqen me blunë?", listOf("Vjollcë", "E gjelbër", "Portokalli", "E verdhë"), 0, "E kuqe + Blu = Vjollcë."),
                    QuizQuestion("Cilat janë ngjyrat e ftohta në rrethin e ngjyrave?", listOf("Bluja, e gjelbra dhe vjollca", "E kuqja, portokallia dhe e verdha", "Vetëm e kuqja", "E verdha dhe portokallia"), 0, "Bluja, e gjelbra dhe vjollca na kujtojnë ujin, pyllin dhe akullin."),
                    QuizQuestion("Çfarë emocionesh shprehin vijat e lakuara dhe valëzore?", listOf("Lëvizje të butë, rrjedhshmëri dhe qetësi", "Thyerje të forta", "Asgjë", "Vetëm kënde të drejta"), 0, "Vijat e valëzuara i shohim te dallgët e detit dhe retë."),
                    QuizQuestion("Si quhet kontrasti ndërmjet dritës dhe hijes në vizatim?", listOf("Dritëhije", "Simetri", "Kolazh", "Mozaik"), 0, "Dritëhija u jep objekteve pamje të vërtetë dhe vëllim."),
                    QuizQuestion("A mund të krijohen ngjyrat parësore (e kuqe, e verdhë, blu) nga përzierja e ngjyrave të tjera?", listOf("Jo, ato janë ngjyra bazë të pastra", "Po, nga e bardha me të zezën", "Po, nga grija", "Po, nga kafja"), 0, "Ngjyrat parësore nuk krijohen nga përzierja, por shërbejnë për të krijuar të tjerat.")
                ),
                pairs = listOf(
                    MatchPair("Ngjyrat parësore", "E kuqe, e verdhë, blu"),
                    MatchPair("Ngjyrat dytësore", "Portokalli, e gjelbër, vjollcë"),
                    MatchPair("Ngjyrat e ngrohta", "E kuqe, portokalli, e verdhë")
                ),
                trueFalseItems = listOf(
                    TrueFalseItem("Përzierja e së kuqes me të verdhën jep ngjyrën portokalli.", true),
                    TrueFalseItem("Bluja është ngjyrë e ngrohtë.", false),
                    TrueFalseItem("Shtimi i së bardhës e bën një ngjyrë më të çelët.", true)
                ),
                steps = listOf(
                    "1. Skicoj kompozimin me vija të lehta lapsi",
                    "2. Përziej ngjyrat parësore për të krijuar nuanca të reja",
                    "3. Përdor dritëhijen dhe kontrastin për t'i dhënë gjallëri punimit"
                )
            )
        }
        return TopicModule(
            summary = listOf(
                "Në një peizazh dallojmë tri plane: planin e parë (objektet afër, të mëdha), planin e dytë (në mes) dhe sfondin (larg, më të vogla).",
                "Tekstura është cilësia e sipërfaqes së objekteve (e ashpër si lëvorja e pemës, e lëmuar si qelqi, e butë si pambuku).",
                "Skulptura ka tri përmasa (lartësi, gjerësi, thellësi), ndërsa mozaikët dhe qilimat pasqyrojnë artin tonë popullor."
            ),
            task = "Krijo një kolazh ose modelim me plastelinë duke kombinuar tekstura dhe forma të ndryshme.",
            quiz = listOf(
                QuizQuestion("Si vizatohen objektet në planin e parë të një peizazhi?", listOf("Më të mëdha dhe me më shumë detaje", "Shumë të vogla dhe të turbullta", "Nuk vizatohen fare", "Vetëm me pika"), 0, "Objektet që janë afër syrit duken më të mëdha dhe më të qarta."),
                QuizQuestion("Çfarë është tekstura në artin pamor?", listOf("Pamja dhe ndjesia e sipërfaqes së një objekti (e ashpër, e lëmuar, e butë)", "Madhësia e fletores", "Çmimi i bojërave", "Emri i piktorit"), 0, "Tekstura ndihet me prekje dhe dallohet me sy."),
                QuizQuestion("Ku ndodhet mozaiku i famshëm antik 'Bukuroshja e Durrësit'?", listOf("Në Muzeun Historik Kombëtar (i gjetur në Durrës)", "Në Berat", "Në Kukës", "Në Sarandë"), 0, "Është një kryevepër e krijuar me guralecë me ngjyra në shek. IV p.e.s."),
                QuizQuestion("Si ndryshon skulptura nga piktura?", listOf("Skulptura është tre-dimensionale (3D) dhe shihet nga të gjitha anët", "Skulptura është e sheshtë", "Skulptura bëhet vetëm me laps", "Nuk ka asnjë ndryshim"), 0, "Skulptura modelohet ose gdhendet në hapësirë 3D."),
                QuizQuestion("Çfarë përdorim në teknikën e kolazhit?", listOf("Copa letrash me ngjyra, gazeta, pëlhura dhe materiale të ricikluara", "Vetëm një laps të zi", "Vetëm ujë", "Vetëm një gomë"), 0, "Kolazhi bashkon materiale të ndryshme mbi një fletë.")
            ),
            pairs = listOf(
                MatchPair("Plani i parë", "Objektet afër, të mëdha"),
                MatchPair("Skulptura", "Vepër tre-dimensionale (3D)"),
                MatchPair("Mozaiku", "Krijohet me gurë të vegjël me ngjyra")
            ),
            trueFalseItems = listOf(
                TrueFalseItem("Portreti paraqet fytyrën dhe shprehjen e emocioneve të një personi.", true),
                TrueFalseItem("Në sfond (larg), malet dhe pemët vizatohen më të mëdha se shtëpia në planin e parë.", false),
                TrueFalseItem("Qilimat tradicionalë shqiptarë kanë motive simetrike dhe ngjyra harmonike.", true)
            ),
            steps = listOf(
                "1. Ndaj hapësirën e vizatimit në planin e parë, të dytë dhe sfond",
                "2. Zgjedh teknikën artistike (kolazh, modelim, pikturë)",
                "3. Prezantoj punimin në ekspozitën e klasës"
            )
        )
    }

    return null
}
