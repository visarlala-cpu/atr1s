package com.example.data

data class StudyFlashcard(
    val id: String,
    val front: String,
    val backTitle: String,
    val backDetail: String,
    val speakFront: String = front,
    val speakBack: String = "$backTitle. $backDetail"
)

data class FlashcardDeck(
    val id: String,
    val title: String,
    val emoji: String,
    val subtitle: String,
    val cards: List<StudyFlashcard>
)

object FlashcardDecksCatalog {
    val decks: List<FlashcardDeck> = listOf(
        FlashcardDeck(
            id = "deck_math",
            title = "Tabela & Thyesat",
            emoji = "✖️",
            subtitle = "Shumëzimi, pjesëtimi dhe thyesat kryesore",
            cards = listOf(
                StudyFlashcard("m1", "7 × 8 = ?", "56", "Hile: 5-6-7-8 → 56 = 7 × 8!"),
                StudyFlashcard("m2", "9 × 6 = ?", "54", "9 × 6 është sa (10 × 6) - 6 = 60 - 6 = 54."),
                StudyFlashcard("m3", "8 × 8 = ?", "64", "Tetë herë tetë bëjnë gjashtëdhjetë e katër."),
                StudyFlashcard("m4", "12 × 5 = ?", "60", "Sa minuta ka një orë e plotë!"),
                StudyFlashcard("m5", "72 ÷ 8 = ?", "9", "Sepse 9 × 8 = 72."),
                StudyFlashcard("m6", "1/2 + 1/2 = ?", "1 e plotë", "Dy gjysma formojnë gjithmonë një të plotë."),
                StudyFlashcard("m7", "Sa është 1/4 e numrit 20?", "5", "Pjesëtojmë 20 me 4: 20 ÷ 4 = 5."),
                StudyFlashcard("m8", "Perimetri i katrorit me brinjë 6 cm?", "24 cm", "Katrori ka 4 brinjë të barabarta: 4 × 6 = 24 cm."),
                StudyFlashcard("m9", "Sa gradë ka këndi i drejtë?", "90°", "Këndi i drejtë është si cepi i librit ose fletores."),
                StudyFlashcard("m10", "1 kilometër = sa metra?", "1 000 metra", "Parashtesa 'kilo' do të thotë një mijë!"),
                StudyFlashcard("m11", "9 × 9 = ?", "81", "Nëntë herë nëntë bëjnë tetëdhjetë e një."),
                StudyFlashcard("m12", "3 orë = sa minuta?", "180 minuta", "3 × 60 = 180 minuta.")
            )
        ),
        FlashcardDeck(
            id = "deck_english",
            title = "Fjalori i Anglishtes",
            emoji = "🇬🇧",
            subtitle = "Fjalë dhe shprehje të përditshme në anglisht",
            cards = listOf(
                StudyFlashcard("e1", "Library", "Bibliotekë", "Shembull: I read books at the library."),
                StudyFlashcard("e2", "Breakfast", "Mëngjesi", "Shembull: I eat healthy food for breakfast."),
                StudyFlashcard("e3", "Seasons", "Stinët", "Spring (Pranvera), Summer (Vera), Autumn (Vjeshta), Winter (Dimri)."),
                StudyFlashcard("e4", "Wednesday", "E mërkurë", "Dita e tretë e javës shkollore."),
                StudyFlashcard("e5", "Friendly", "Miqësor / e dashur", "Shembull: My classmate is very friendly."),
                StudyFlashcard("e6", "Mountain", "Mal", "Shembull: Albania has beautiful mountains."),
                StudyFlashcard("e7", "Science", "Shkencë / Dituri", "Lënda ku zbulojmë si funksionon natyra."),
                StudyFlashcard("e8", "Together", "Së bashku", "Shembull: We play and learn together."),
                StudyFlashcard("e9", "Quarter past three", "Tre e një çerek (3:15)", "Quarter = 15 minuta."),
                StudyFlashcard("e10", "Always / Never", "Gjithmonë / Kurrë", "Shembull: Always tell the truth!"),
                StudyFlashcard("e11", "Butterfly", "Flutur", "Një insekt me krahë plot ngjyra."),
                StudyFlashcard("e12", "Homework", "Detyra shtëpie", "Shembull: I finish my homework every afternoon.")
            )
        ),
        FlashcardDeck(
            id = "deck_history",
            title = "Data & Heroj Historikë",
            emoji = "🏛️",
            subtitle = "Ngjarjet dhe figurat më të rëndësishme të historisë",
            cards = listOf(
                StudyFlashcard("h1", "2 Mars 1444", "Besëlidhja e Lezhës", "Skënderbeu bashkoi principatat arbërore në Lezhë."),
                StudyFlashcard("h2", "7 Mars 1887", "Mësonjëtorja e Parë Shqipe", "U hap në Korçë me mësuesin e parë Pandeli Sotiri."),
                StudyFlashcard("h3", "14–22 Nëntor 1908", "Kongresi i Manastirit", "U miratua alfabeti i njësuar i gjuhës shqipe me 36 shkronja."),
                StudyFlashcard("h4", "28 Nëntor 1912", "Shpallja e Pavarësisë", "Ismail Qemali ngriti flamurin kombëtar në Vlorë."),
                StudyFlashcard("h5", "Kush ishin Liburnët?", "Fisi ilir i njohur si detarë të zotë", "Ndërtonin anije të shpejta dhe lundronin në Adriatik."),
                StudyFlashcard("h6", "Berati dhe Gjirokastra", "Qytete-muze të UNESCO-s", "Berati quhet qyteti i 'një mbi një dritareve', Gjirokastra 'qyteti i gurtë'."),
                StudyFlashcard("h7", "Kalaja e Krujës", "Qëndresa e Skënderbeut", "I rezistoi tre rrethimeve të mëdha osmane."),
                StudyFlashcard("h8", "Butrinti & Apolonia", "Qytete antike ilire", "Qendra të lashta kulture me teatro e tempuj prej guri.")
            )
        ),
        FlashcardDeck(
            id = "deck_science",
            title = "Dituri Natyre",
            emoji = "🔬",
            subtitle = "Trupi i njeriut, uji, energjia dhe kozmosi",
            cards = listOf(
                StudyFlashcard("s1", "Sa kocka ka njeriu i rritur?", "206 kocka", "Skeleti mbron organet dhe na ndihmon të lëvizim."),
                StudyFlashcard("s2", "Tri gjendjet e ujit?", "E ngurtë (akull), e lëngët (ujë), e gaztë (avull)", "Uji ndryshon gjendje kur nxehet ose ftohet."),
                StudyFlashcard("s3", "Si prodhojnë ushqim bimët?", "Me fotosintezë", "Përdorin dritën e diellit, ujin dhe dioksidin e karbonit."),
                StudyFlashcard("s4", "Cili planet është më afër Diellit?", "Mërkuri", "Rendi nga Dielli: Mërkuri, Venusi, Toka, Marsi..."),
                StudyFlashcard("s5", "Pse rrotullohet gjilpëra e busullës nga Veriu?", "Fusha magnetike e Tokës", "Toka vetë sillet si një magnet gjigant."),
                StudyFlashcard("s6", "Ku udhëton më shpejt tingulli?", "Në lëndë të ngurta e ujë më shpejt se në ajër", "Në ujë tingulli udhëton rreth 4 herë më shpejt se në ajër!"),
                StudyFlashcard("s7", "Cili organ pompon gjakun?", "Zemra", "Zemra punon pandërprerë si një pompë e fuqishme."),
                StudyFlashcard("s8", "Burime të ripërtëritshme energjie?", "Dielli, era dhe uji", "Nuk shterojnë dhe nuk e ndotin natyrën.")
            )
        )
    )
}
