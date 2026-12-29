package com.sifr.app.data

/** Un signe d'arithmétique, avec son mot arabe, sa prononciation et sa lecture complète. */
enum class ArithmeticSign(
    val symbol: String,
    val french: String,
    val arabic: String,
    val transliteration: String,
) {
    PLUS("+", "plus", "زَائِد", "za'id"),
    MINUS("−", "moins", "نَاقِص", "naqis"),
    TIMES("×", "fois", "فِي", "fi"),
    DIVIDE("÷", "divisé par", "عَلَى", "'ala"),
    EQUALS("=", "égale", "يُسَاوِي", "yousawi"),
}

/** Une opération lue en arabe, avec sa translittération phonétique. */
data class SpokenOperation(
    val arabic: String,
    val transliteration: String,
)

object ArithmeticWords {
    /** Lit une opération : « trois plus deux égale cinq » (ou « combien ? » sans résultat). */
    fun read(a: Int, sign: ArithmeticSign, b: Int, result: Int? = null): SpokenOperation {
        val first = ArabicNumbers.name(a, ArabicGender.MASCULINE)
        val second = ArabicNumbers.name(b, ArabicGender.MASCULINE)
        val tail: SpokenOperation = if (result != null) {
            val res = ArabicNumbers.name(result, ArabicGender.MASCULINE)
            SpokenOperation(
                arabic = "${ArithmeticSign.EQUALS.arabic} ${res.arabic}",
                transliteration = "${ArithmeticSign.EQUALS.transliteration} ${res.transliteration}",
            )
        } else {
            SpokenOperation(arabic = "كَم؟", transliteration = "kam?")
        }
        return SpokenOperation(
            arabic = "${first.arabic} ${sign.arabic} ${second.arabic} ${tail.arabic}",
            transliteration = "${first.transliteration} ${sign.transliteration} " +
                "${second.transliteration} ${tail.transliteration}",
        )
    }
}
