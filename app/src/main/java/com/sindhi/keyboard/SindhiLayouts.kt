package com.sindhi.keyboard

enum class KeyType {
    CHARACTER,
    BACKSPACE,
    ENTER,
    SPACE,
    SHIFT,
    MODE_SYMBOLS,
    MODE_ALPHA,
    LANG_SWITCH
}

enum class KeyboardLanguage {
    SINDHI,
    ENGLISH
}

enum class KeyboardPage {
    ALPHA,
    SYMBOLS
}

data class KeySpec(
    val label: String,
    val commitText: String = label,
    val type: KeyType = KeyType.CHARACTER,
    val weight: Float = 1f,
    val longPressOptions: List<String> = emptyList()
)

object SindhiLayouts {

    /**
     * All 52 standard Sindhi alphabets in alphabetical order.
     */
    val SINDHI_52_ALPHABETS: List<String> = listOf(
        "ا", "ب", "ٻ", "ڀ", "ت", "ٿ", "ٽ", "ٺ", "ث", "پ", "ج",
        "ڄ", "جھ", "ڃ", "چ", "ڇ", "ح", "خ", "د", "ڌ", "ڍ", "ڏ",
        "ڊ", "ذ", "ر", "ڙ", "ز", "س", "ش", "ص", "ض", "ط", "ظ",
        "ع", "غ", "ف", "ڦ", "ق", "ک", "ڪ", "گ", "ڳ", "گھ",
        "ڱ", "ل", "م", "ن", "ڻ", "و", "ه", "ء", "ي"
    )

    val SINDHI_DIGITS: List<String> = listOf("٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩")
    val ENGLISH_DIGITS: List<String> = listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")

    private fun charKey(
        ch: String,
        weight: Float = 1f,
        longPress: List<String> = emptyList()
    ) = KeySpec(label = ch, commitText = ch, type = KeyType.CHARACTER, weight = weight, longPressOptions = longPress)

    fun getSindhiRows(): List<List<KeySpec>> {
        val row1 = listOf(
            charKey("ا", longPress = listOf("آ", "أ", "إ")),
            charKey("ب"),
            charKey("ٻ"),
            charKey("ڀ"),
            charKey("ت"),
            charKey("ٿ"),
            charKey("ٽ"),
            charKey("ٺ"),
            charKey("ث"),
            charKey("پ"),
            charKey("ج")
        )
        val row2 = listOf(
            charKey("ڄ"),
            charKey("جھ"),
            charKey("ڃ"),
            charKey("چ"),
            charKey("ڇ"),
            charKey("ح"),
            charKey("خ"),
            charKey("د"),
            charKey("ڌ"),
            charKey("ڍ"),
            charKey("ڏ")
        )
        val row3 = listOf(
            charKey("ڊ"),
            charKey("ذ"),
            charKey("ر"),
            charKey("ڙ"),
            charKey("ز"),
            charKey("س"),
            charKey("ش"),
            charKey("ص"),
            charKey("ض"),
            charKey("ط"),
            charKey("ظ")
        )
        val row4 = listOf(
            charKey("ع"),
            charKey("غ"),
            charKey("ف"),
            charKey("ڦ"),
            charKey("ق"),
            charKey("ک"),
            charKey("ڪ"),
            charKey("گ"),
            charKey("ڳ"),
            charKey("گھ")
        )
        val row5 = listOf(
            charKey("ڱ"),
            charKey("ل"),
            charKey("م"),
            charKey("ن"),
            charKey("ڻ"),
            charKey("و", longPress = listOf("ؤ")),
            charKey("ه", longPress = listOf("ھ", "ة")),
            charKey("ء", longPress = listOf("ئ")),
            charKey("ي", longPress = listOf("ى", "ے")),
            KeySpec(label = "⌫", commitText = "", type = KeyType.BACKSPACE, weight = 1.35f)
        )
        val row6 = listOf(
            KeySpec(label = "?123", commitText = "", type = KeyType.MODE_SYMBOLS, weight = 1.4f),
            KeySpec(label = "EN", commitText = "", type = KeyType.LANG_SWITCH, weight = 1.15f),
            charKey("،", weight = 1.0f, longPress = listOf(",", "؛")),
            KeySpec(label = "سنڌي", commitText = " ", type = KeyType.SPACE, weight = 4.0f),
            charKey("۔", weight = 1.0f, longPress = listOf(".", "؟", "!")),
            KeySpec(label = "↵", commitText = "\n", type = KeyType.ENTER, weight = 1.45f)
        )
        return listOf(row1, row2, row3, row4, row5, row6)
    }

    fun getEnglishRows(isShifted: Boolean): List<List<KeySpec>> {
        fun e(ch: String): KeySpec {
            val out = if (isShifted) ch.uppercase() else ch
            return charKey(out)
        }

        val row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map(::e)
        val row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map(::e)
        val row3 = buildList {
            add(KeySpec(label = if (isShifted) "⬆" else "⇧", commitText = "", type = KeyType.SHIFT, weight = 1.45f))
            listOf("z", "x", "c", "v", "b", "n", "m").forEach { add(e(it)) }
            add(KeySpec(label = "⌫", commitText = "", type = KeyType.BACKSPACE, weight = 1.45f))
        }
        val row4 = listOf(
            KeySpec(label = "?123", commitText = "", type = KeyType.MODE_SYMBOLS, weight = 1.4f),
            KeySpec(label = "سنڌي", commitText = "", type = KeyType.LANG_SWITCH, weight = 1.35f),
            charKey(",", weight = 1.0f),
            KeySpec(label = "English", commitText = " ", type = KeyType.SPACE, weight = 3.8f),
            charKey(".", weight = 1.0f, longPress = listOf("?", "!", ";", ":")),
            KeySpec(label = "↵", commitText = "\n", type = KeyType.ENTER, weight = 1.45f)
        )
        return listOf(row1, row2, row3, row4)
    }

    fun getSymbolsRows(activeLanguage: KeyboardLanguage): List<List<KeySpec>> {
        val row1 = SINDHI_DIGITS.map { charKey(it) }
        val row2 = ENGLISH_DIGITS.map { charKey(it) }
        val row3 = listOf(
            charKey("@"),
            charKey("#"),
            charKey("₨", longPress = listOf("$", "€", "£")),
            charKey("%"),
            charKey("&"),
            charKey("-"),
            charKey("+"),
            charKey("("),
            charKey(")"),
            charKey("/")
        )
        val row4 = listOf(
            charKey("*"),
            charKey("\""),
            charKey("'"),
            charKey(":"),
            charKey(";", longPress = listOf("؛")),
            charKey("!"),
            charKey("?", longPress = listOf("؟")),
            charKey("َ", longPress = listOf("ً", "ّ", "ْ")),
            charKey("ِ", longPress = listOf("ٍ")),
            charKey("ُ", longPress = listOf("ٌ")),
            KeySpec(label = "⌫", commitText = "", type = KeyType.BACKSPACE, weight = 1.4f)
        )
        val alphaLabel = if (activeLanguage == KeyboardLanguage.SINDHI) "ا ب" else "ABC"
        val langLabel = if (activeLanguage == KeyboardLanguage.SINDHI) "EN" else "سنڌي"
        val row5 = listOf(
            KeySpec(label = alphaLabel, commitText = "", type = KeyType.MODE_ALPHA, weight = 1.45f),
            KeySpec(label = langLabel, commitText = "", type = KeyType.LANG_SWITCH, weight = 1.25f),
            charKey("،", weight = 1.0f, longPress = listOf(",")),
            KeySpec(label = "Space", commitText = " ", type = KeyType.SPACE, weight = 3.9f),
            charKey("۔", weight = 1.0f, longPress = listOf(".")),
            KeySpec(label = "↵", commitText = "\n", type = KeyType.ENTER, weight = 1.4f)
        )
        return listOf(row1, row2, row3, row4, row5)
    }
}
