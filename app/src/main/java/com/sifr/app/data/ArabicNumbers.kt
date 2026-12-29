package com.sifr.app.data

enum class ArabicGender { MASCULINE, FEMININE }

data class ArabicNumberName(
    val arabic: String,
    val transliteration: String,
)

/**
 * Génère le nom arabe (fusha) et la translittération simple d'un nombre.
 * Règles et formes issus de CONTENU_ARABE.md (0 à 1 000 000 000).
 */
object ArabicNumbers {
    const val MAX_VALUE = 1_000_000_000

    private data class Part(val arabic: String, val transliteration: String)

    private val MASCULINE_UNITS = listOf(
        Part("وَاحِد", "wahid"),
        Part("اِثْنَان", "ithnan"),
        Part("ثَلَاثَة", "thalatha"),
        Part("أَرْبَعَة", "arba'a"),
        Part("خَمْسَة", "khamsa"),
        Part("سِتَّة", "sitta"),
        Part("سَبْعَة", "sab'a"),
        Part("ثَمَانِيَة", "thamaniya"),
        Part("تِسْعَة", "tis'a"),
        Part("عَشَرَة", "'achara"),
    )

    private val FEMININE_UNITS = listOf(
        Part("وَاحِدَة", "wahida"),
        Part("اِثْنَتَان", "ithnatan"),
        Part("ثَلَاث", "thalath"),
        Part("أَرْبَع", "arba'"),
        Part("خَمْس", "khams"),
        Part("سِتّ", "sitt"),
        Part("سَبْع", "sab'"),
        Part("ثَمَانِي", "thamani"),
        Part("تِسْع", "tis'"),
        Part("عَشْر", "'achr"),
    )

    private val TEENS_MASCULINE = listOf(
        Part("أَحَدَ عَشَر", "ahada 'achar"),
        Part("اِثْنَا عَشَر", "ithna 'achar"),
        Part("ثَلَاثَةَ عَشَر", "thalathata 'achar"),
        Part("أَرْبَعَةَ عَشَر", "arba'ata 'achar"),
        Part("خَمْسَةَ عَشَر", "khamsata 'achar"),
        Part("سِتَّةَ عَشَر", "sittata 'achar"),
        Part("سَبْعَةَ عَشَر", "sab'ata 'achar"),
        Part("ثَمَانِيَةَ عَشَر", "thamaniyata 'achar"),
        Part("تِسْعَةَ عَشَر", "tis'ata 'achar"),
    )

    private val TEENS_FEMININE = listOf(
        Part("إِحْدَى عَشْرَة", "ihda 'achrata"),
        Part("اِثْنَتَا عَشْرَة", "ithnata 'achrata"),
        Part("ثَلَاثَ عَشْرَة", "thalatha 'achrata"),
        Part("أَرْبَعَ عَشْرَة", "arba'a 'achrata"),
        Part("خَمْسَ عَشْرَة", "khamsa 'achrata"),
        Part("سِتَّ عَشْرَة", "sitta 'achrata"),
        Part("سَبْعَ عَشْرَة", "sab'a 'achrata"),
        Part("ثَمَانِيَ عَشْرَة", "thamaniya 'achrata"),
        Part("تِسْعَ عَشْرَة", "tis'a 'achrata"),
    )

    private val TENS = listOf(
        Part("عِشْرُونَ", "'ichroun"),
        Part("ثَلَاثُونَ", "thalathoun"),
        Part("أَرْبَعُونَ", "arba'oun"),
        Part("خَمْسُونَ", "khamsoun"),
        Part("سِتُّونَ", "sittoun"),
        Part("سَبْعُونَ", "sab'oun"),
        Part("ثَمَانُونَ", "thamanoun"),
        Part("تِسْعُونَ", "tis'oun"),
    )

    private val HUNDRED_PREFIXES = listOf(
        Part("ثَلَاثُمِائَة", "thalathoumi'a"),
        Part("أَرْبَعُمِائَة", "arba'oumi'a"),
        Part("خَمْسُمِائَة", "khamsoumi'a"),
        Part("سِتُّمِائَة", "sittoumi'a"),
        Part("سَبْعُمِائَة", "sab'oumi'a"),
        Part("ثَمَانُمِائَة", "thamanoumi'a"),
        Part("تِسْعُمِائَة", "tis'oumi'a"),
    )

    fun name(value: Int, gender: ArabicGender = ArabicGender.MASCULINE): ArabicNumberName {
        require(value in 0..MAX_VALUE) { "Nombre hors limites : $value" }
        val part = buildPart(value, gender)
        return ArabicNumberName(part.arabic, part.transliteration)
    }

    fun toEasternDigits(value: Int): String =
        value.toString().map { char -> if (char in '0'..'9') '٠' + (char - '0') else char }.joinToString("")

    private fun buildPart(value: Int, gender: ArabicGender): Part = when {
        value == 0 -> Part("صِفْر", "sifr")
        value <= 10 -> unit(value, gender)
        value < 20 -> {
            val index = value - 11
            if (gender == ArabicGender.MASCULINE) TEENS_MASCULINE[index] else TEENS_FEMININE[index]
        }
        value < 100 -> belowHundred(value, gender)
        value < 1_000 -> belowThousand(value, gender)
        value < 1_000_000 -> grouped(value, 1_000, gender, "أَلْف", "أَلْفَان", "آلَاف", "alf", "alfan", "alaf")
        value < 1_000_000_000 ->
            grouped(value, 1_000_000, gender, "مِلْيُون", "مِلْيُونَان", "مَلَايِين", "milyoun", "milyounan", "malayin")
        else -> grouped(
            value,
            1_000_000_000,
            gender,
            "مِلْيَار",
            "مِلْيَارَان",
            "مِلْيَارَات",
            "milyar",
            "milyaran",
            "milyarat",
        )
    }

    private fun unit(value: Int, gender: ArabicGender): Part {
        val units = if (gender == ArabicGender.MASCULINE) MASCULINE_UNITS else FEMININE_UNITS
        return units[value - 1]
    }

    private fun belowHundred(value: Int, gender: ArabicGender): Part {
        val tensIndex = value / 10 - 2
        val rest = value % 10
        val tensPart = TENS[tensIndex]
        if (rest == 0) return tensPart
        val unitPart = if (rest == 1 || rest == 2) {
            val isMasculine = gender == ArabicGender.MASCULINE
            when (rest) {
                1 -> if (isMasculine) Part("وَاحِدٌ", "wahid") else Part("إِحْدَى", "ihda")
                else -> if (isMasculine) Part("اِثْنَانِ", "ithnan") else Part("اِثْنَتَانِ", "ithnatan")
            }
        } else {
            unit(rest, gender)
        }
        return Part(
            "${unitPart.arabic} وَ${tensPart.arabic}",
            "${unitPart.transliteration} wa-${tensPart.transliteration}",
        )
    }

    private fun belowThousand(value: Int, gender: ArabicGender): Part {
        val hundreds = value / 100
        val rest = value % 100
        val base = when (hundreds) {
            1 -> Part("مِائَة", "mi'a")
            2 -> Part("مِائَتَان", "mi'atan")
            else -> HUNDRED_PREFIXES[hundreds - 3]
        }
        if (rest == 0) return base
        return join(base, buildPart(rest, gender))
    }

    private fun grouped(
        value: Int,
        scale: Int,
        gender: ArabicGender,
        singularArabic: String,
        dualArabic: String,
        pluralArabic: String,
        singularTranslit: String,
        dualTranslit: String,
        pluralTranslit: String,
    ): Part {
        val count = value / scale
        val rest = value % scale
        val head = scalePart(
            count = count,
            singularArabic = singularArabic,
            dualArabic = dualArabic,
            pluralArabic = pluralArabic,
            singularTranslit = singularTranslit,
            dualTranslit = dualTranslit,
            pluralTranslit = pluralTranslit,
        )
        if (rest == 0) return head
        return join(head, buildPart(rest, gender))
    }

    private fun scalePart(
        count: Int,
        singularArabic: String,
        dualArabic: String,
        pluralArabic: String,
        singularTranslit: String,
        dualTranslit: String,
        pluralTranslit: String,
    ): Part = when {
        count == 1 -> Part(singularArabic, singularTranslit)
        count == 2 -> Part(dualArabic, dualTranslit)
        count in 3..10 -> {
            val unitPart = MASCULINE_UNITS[count - 1]
            Part(
                "${unitPart.arabic}ُ $pluralArabic",
                "${unitPart.transliteration}tou $pluralTranslit",
            )
        }
        else -> {
            val countPart = buildPart(count, ArabicGender.MASCULINE)
            Part(
                "${countPart.arabic} $singularArabic",
                "${countPart.transliteration} $singularTranslit",
            )
        }
    }

    private fun join(head: Part, rest: Part): Part = Part(
        "${head.arabic} وَ${rest.arabic}",
        "${head.transliteration} wa-${rest.transliteration}",
    )
}
