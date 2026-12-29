package com.sifr.app.ui.lessons

import com.sifr.app.data.ArabicGender
import com.sifr.app.data.ArabicNumbers
import com.sifr.app.data.ArabicNumberName

data class LessonNumber(
    val value: Int,
    val masculine: ArabicNumberName,
    val feminine: ArabicNumberName?,
) {
    val western: String get() = value.toString()
    val eastern: String get() = ArabicNumbers.toEasternDigits(value)
}

data class LessonNote(
    val french: String,
    val arabic: String,
    val transliteration: String,
    val audioId: String? = null,
)

data class LessonModule(
    val id: Int,
    val title: String,
    val intro: String,
    val numbers: List<LessonNumber> = emptyList(),
    val notes: List<LessonNote> = emptyList(),
)

private fun lessonNumber(value: Int, withFeminine: Boolean = false): LessonNumber =
    LessonNumber(
        value = value,
        masculine = ArabicNumbers.name(value, ArabicGender.MASCULINE),
        feminine = if (withFeminine && value > 0) {
            ArabicNumbers.name(value, ArabicGender.FEMININE)
        } else {
            null
        },
    )

private fun numbers(
    values: Iterable<Int>,
    feminineRange: IntRange? = null,
): List<LessonNumber> = values.map { value ->
    lessonNumber(value, withFeminine = feminineRange?.contains(value) == true)
}

private fun note(
    french: String,
    arabic: String,
    transliteration: String,
    audioId: String? = null,
) = LessonNote(french = french, arabic = arabic, transliteration = transliteration, audioId = audioId)

val lessonModules: List<LessonModule> = listOf(
    LessonModule(
        id = 1,
        title = "Les chiffres de 0 à 9",
        intro = "Observe chaque chiffre dans les deux écritures et lis sa prononciation.",
        numbers = numbers(0..9, feminineRange = 1..9),
        notes = listOf(
            note("Bienvenue !", "أَهْلًا وَسَهْلًا", "ahlan wa sahlan", audioId = "ins_01"),
            note("Écoute bien", "اِسْمَع جَيِّدًا", "isma' jayyidan", audioId = "ins_02"),
            note("Répète après moi", "رَدِّد بَعْدِي", "raddid ba'di", audioId = "ins_04"),
            note("Encore une fois", "مَرَّة أُخْرَى", "marra oukhra", audioId = "ins_06"),
            note("Lis le nombre", "اِقْرَأ الرَّقَم", "iqra' ar-raqam", audioId = "ins_15"),
        ),
    ),
    LessonModule(
        id = 2,
        title = "Les nombres de 10 à 20",
        intro = "Les nombres de dix à vingt, avec la forme masculine et la forme féminine.",
        numbers = numbers(10..20, feminineRange = 10..19),
    ),
    LessonModule(
        id = 3,
        title = "Les dizaines de 20 à 100",
        intro = "Vingt, trente, quarante… jusqu'à cent.",
        numbers = numbers(listOf(20, 30, 40, 50, 60, 70, 80, 90, 100)),
    ),
    LessonModule(
        id = 4,
        title = "Les nombres de 21 à 99",
        intro = "On dit d'abord l'unité, puis « wa » (et), puis la dizaine : cinq et vingt = vingt-cinq.",
        numbers = numbers(
            (21..29) + listOf(32, 43, 54, 65, 76, 87, 98, 99),
        ),
    ),
    LessonModule(
        id = 5,
        title = "Centaines, milliers et grands nombres",
        intro = "Les centaines, les milliers et le million, générés par le module de noms arabes.",
        numbers = numbers(
            listOf(
                100, 101, 105, 125, 200, 250, 300, 365, 999,
                1000, 1500, 2000, 2026, 10000, 100000, 1_000_000,
            ),
        ),
    ),
    LessonModule(
        id = 6,
        title = "Comparer les nombres",
        intro = "Pour dire qu'un nombre est plus grand, plus petit ou égal à un autre.",
        notes = listOf(
            note("plus grand", "أَكْبَر", "akbar"),
            note("plus petit", "أَصْغَر", "asghar"),
            note("égal", "مُسَاوٍ", "mousawin"),
            note("3 < 8 : trois est plus petit que huit", "ثَلَاثَة أَصْغَر مِنْ ثَمَانِيَة", "thalatha asghar min thamaniya"),
            note("9 > 4 : neuf est plus grand que quatre", "تِسْعَة أَكْبَر مِنْ أَرْبَعَة", "tis'a akbar min arba'a"),
            note("5 = 5 : cinq est égal à cinq", "خَمْسَة تُسَاوِي خَمْسَة", "khamsa tousawi khamsa"),
        ),
    ),
    LessonModule(
        id = 7,
        title = "Suites et nombres manquants",
        intro = "Trouve le nombre qui continue la suite ou celui qui manque.",
        notes = listOf(
            note("Quel nombre vient après ?", "مَا الرَّقَم الَّذِي يَأْتِي بَعْد؟", "ma ar-raqam alladhi ya'ti ba'd?"),
            note("Complète la suite", "أَكْمِل المُتَتَالِيَة", "akmil al-moutataliya"),
            note("Suite de 2 en 2 : 2, 4, 6, 8, 10", "اِثْنَان، أَرْبَعَة، سِتَّة، ثَمَانِيَة، عَشَرَة", "ithnan, arba'a, sitta, thamaniya, 'achara"),
            note("Suite de 5 en 5 : 5, 10, 15, 20, 25", "خَمْسَة، عَشَرَة، خَمْسَةَ عَشَر، عِشْرُونَ، خَمْسَة وَعِشْرُونَ", "khamsa, 'achara, khamsata 'achar, 'ichroun, khamsa wa-'ichroun"),
            note("Suite de 10 en 10 : 10, 20, 30, 40", "عَشَرَة، عِشْرُونَ، ثَلَاثُونَ، أَرْبَعُونَ", "'achara, 'ichroun, thalathoun, arba'oun"),
        ),
    ),
    LessonModule(
        id = 8,
        title = "Pairs et impairs",
        intro = "Un nombre pair se partage en deux parts égales. Un nombre impair ne se partage pas.",
        notes = listOf(
            note("pair", "زَوْجِيّ", "zawji"),
            note("impair", "فَرْدِيّ", "fardi"),
            note("Nombres pairs de 0 à 8 : 0, 2, 4, 6, 8", "صِفْر، اِثْنَان، أَرْبَعَة، سِتَّة، ثَمَانِيَة", "sifr, ithnan, arba'a, sitta, thamaniya"),
            note("Nombres impairs de 1 à 9 : 1, 3, 5, 7, 9", "وَاحِد، ثَلَاثَة، خَمْسَة، سَبْعَة، تِسْعَة", "wahid, thalatha, khamsa, sab'a, tis'a"),
        ),
    ),
    LessonModule(
        id = 9,
        title = "Addition et soustraction",
        intro = "Les mots pour calculer, puis des exemples simples.",
        notes = listOf(
            note("plus (+) ", "زَائِد", "za'id"),
            note("moins (−)", "نَاقِص", "naqis"),
            note("égale (=)", "يُسَاوِي", "yousawi"),
            note("Calcule", "اِحْسَب", "ihsab", audioId = "ins_25"),
            note("Additionne", "اِجْمَع", "ijma'"),
            note("Soustrais", "اِطْرَح", "itrah"),
            note("3 + 2 = 5", "ثَلَاثَة زَائِد اِثْنَان يُسَاوِي خَمْسَة", "thalatha za'id ithnan yousawi khamsa"),
            note("7 − 4 = 3", "سَبْعَة نَاقِص أَرْبَعَة يُسَاوِي ثَلَاثَة", "sab'a naqis arba'a yousawi thalatha"),
            note("10 + 10 = 20", "عَشَرَة زَائِد عَشَرَة يُسَاوِي عِشْرُونَ", "'achara za'id 'achara yousawi 'ichroun"),
            note("Continue", "وَاصِل", "wasil", audioId = "ins_44"),
        ),
    ),
    LessonModule(
        id = 10,
        title = "Multiplication et division",
        intro = "Les mots pour multiplier et diviser, puis la table de 5.",
        notes = listOf(
            note("fois (×)", "فِي", "fi"),
            note("divisé par (÷)", "عَلَى", "'ala"),
            note("Multiplie", "اِضْرِب", "idrib"),
            note("Divise", "اِقْسِم", "iqsim"),
            note("2 × 3 = 6", "اِثْنَان فِي ثَلَاثَة يُسَاوِي سِتَّة", "ithnan fi thalatha yousawi sitta"),
            note("12 ÷ 4 = 3", "اِثْنَا عَشَر عَلَى أَرْبَعَة يُسَاوِي ثَلَاثَة", "ithna 'achar 'ala arba'a yousawi thalatha"),
            note("Table de 5 : 5, 10, 15, 20, 25", "خَمْسَة، عَشَرَة، خَمْسَةَ عَشَر، عِشْرُونَ، خَمْسَة وَعِشْرُونَ", "khamsa, 'achara, khamsata 'achar, 'ichroun, khamsa wa-'ichroun"),
        ),
    ),
    LessonModule(
        id = 11,
        title = "Fractions et pourcentages",
        intro = "La moitié, le tiers, le quart, et les pourcentages simples.",
        notes = listOf(
            note("moitié", "نِصْف", "nisf"),
            note("tiers", "ثُلُث", "thoulouth"),
            note("quart", "رُبُع", "roubou'"),
            note("cinquième", "خُمْس", "khoums"),
            note("dixième", "عُشْر", "'ouchr"),
            note("trois quarts", "ثَلَاثَة أَرْبَاع", "thalatha arba'"),
            note("50 % = la moitié", "خَمْسُونَ بِالمِائَة = النِّصْف", "khamsoun bil-mi'a = an-nisf"),
            note("25 % = le quart", "خَمْسَة وَعِشْرُونَ بِالمِائَة = الرُّبُع", "khamsa wa-'ichroun bil-mi'a = ar-roubou'"),
        ),
    ),
    LessonModule(
        id = 12,
        title = "Lire l'heure",
        intro = "Demander l'heure, dire l'heure et parler des durées.",
        notes = listOf(
            note("Quelle heure est-il ?", "كَمِ السَّاعَة؟", "kam as-sa'a?", audioId = "ins_13"),
            note("Il est une heure", "السَّاعَةُ الوَاحِدَة", "as-sa'a al-wahida"),
            note("Il est deux heures", "السَّاعَةُ الثَّانِيَة", "as-sa'a ath-thaniya"),
            note("Il est trois heures", "السَّاعَةُ الثَّالِثَة", "as-sa'a ath-thalitha"),
            note("Il est dix heures", "السَّاعَةُ العَاشِرَة", "as-sa'a al-'achira"),
            note("et quart", "وَالرُّبُع", "wa-r-roubou'"),
            note("et demie", "وَالنِّصْف", "wa-n-nisf"),
            note("moins le quart", "إِلَّا رُبُعًا", "illa roubou'an"),
            note("du matin", "صَبَاحًا", "sabahan"),
            note("du soir", "مَسَاءً", "masa'an"),
            note("à midi", "ظُهْرًا", "zuhran"),
            note("à minuit", "مُنْتَصَف اللَّيْل", "muntasaf al-layl"),
            note("heure", "سَاعَة", "sa'a"),
            note("minute", "دَقِيقَة", "daqiqa"),
            note("une demi-heure", "نِصْف سَاعَة", "nisf sa'a"),
            note("un quart d'heure", "رُبُع سَاعَة", "roubou' sa'a"),
        ),
    ),
    LessonModule(
        id = 13,
        title = "La date",
        intro = "Les jours, les mois, les saisons et les mots d'aujourd'hui.",
        notes = listOf(
            note("Quelle est la date ?", "مَا التَّارِيخ؟", "ma at-tarikh?"),
            note("lundi", "الِاثْنَيْن", "al-ithnayn"),
            note("mardi", "الثُّلَاثَاء", "ath-thoulatha'"),
            note("mercredi", "الأَرْبِعَاء", "al-arbi'a'"),
            note("jeudi", "الخَمِيس", "al-khamis"),
            note("vendredi", "الجُمُعَة", "al-joumou'a"),
            note("samedi", "السَّبْت", "as-sabt"),
            note("dimanche", "الأَحَد", "al-ahad"),
            note("janvier", "يَنَايِر", "yanayir"),
            note("février", "فِبْرَايِر", "fabrayir"),
            note("mars", "مَارْس", "mars"),
            note("avril", "أَبْرِيل", "abril"),
            note("mai", "مَايُو", "mayou"),
            note("juin", "يُونِيُو", "youniyou"),
            note("juillet", "يُولِيُو", "youliyou"),
            note("août", "أَغُسْتُس", "aghoustous"),
            note("septembre", "سِبْتَمْبِر", "sibtambir"),
            note("octobre", "أُكْتُوبِر", "ouktoubir"),
            note("novembre", "نُوفَمْبِر", "noufambir"),
            note("décembre", "دِيسَمْبِر", "disambir"),
            note("printemps", "الرَّبِيع", "ar-rabi'"),
            note("été", "الصَّيْف", "as-sayf"),
            note("automne", "الخَرِيف", "al-kharif"),
            note("hiver", "الشِّتَاء", "ach-chita'"),
            note("aujourd'hui", "اليَوْم", "al-yawm"),
            note("demain", "غَدًا", "ghadan"),
            note("hier", "أَمْس", "ams"),
            note("année", "سَنَة", "sana"),
        ),
    ),
    LessonModule(
        id = 14,
        title = "Monnaie et mesures",
        intro = "Compter une somme, lire une température et parler des mesures.",
        notes = listOf(
            note("Combien ça coûte ?", "بِكَم هَذَا؟", "bikam hadha?"),
            note("dinar", "دِينَار", "dinar"),
            note("dirham", "دِرْهَم", "dirham"),
            note("riyal", "رِيَال", "riyal"),
            note("livre (monnaie)", "جُنَيْه", "jounayh"),
            note("euro", "يُورُو", "yourou"),
            note("centime", "سَنْتِيم", "santim"),
            note("pièce (de monnaie)", "قِطْعَة نَقْدِيَّة", "qit'a naqdiyya"),
            note("billet", "وَرَقَة نَقْدِيَّة", "waraqa naqdiyya"),
            note("prix", "سِعْر", "si'r"),
            note("cher", "غَالٍ", "ghali"),
            note("bon marché", "رَخِيص", "rakhis"),
            note("la monnaie (le reste)", "البَاقِي", "al-baqi"),
            note("mètre", "مِتْر", "mitr"),
            note("centimètre", "سَنْتِيمِتْر", "santimitr"),
            note("kilomètre", "كِيلُومِتْر", "kiloumitr"),
            note("gramme", "غِرَام", "ghiram"),
            note("kilogramme", "كِيلُوغِرَام", "kiloughiram"),
            note("litre", "لِتْر", "litr"),
            note("degré", "دَرَجَة", "daraja"),
            note("long", "طَوِيل", "tawil"),
            note("court", "قَصِير", "qasir"),
            note("lourd", "ثَقِيل", "thaqil"),
            note("léger", "خَفِيف", "khafif"),
            note("chaud", "حَارّ", "harr"),
            note("froid", "بَارِد", "barid"),
        ),
    ),
)
