package com.sindhi.keyboard

enum class KeyType {
    CHARACTER,
    BACKSPACE,
    ENTER,
    SPACE,
    SHIFT,
    MODE_SYMBOLS,
    MODE_ALPHA,
    LANG_SWITCH,
    STICKERS
}

enum class KeyboardLanguage {
    SINDHI,
    ENGLISH
}

enum class KeyboardPage {
    ALPHA,
    SYMBOLS,
    STICKERS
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

    val SINDHI_DIGITS: List<String> = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠")
    val ENGLISH_DIGITS: List<String> = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    private fun charKey(
        ch: String,
        weight: Float = 1f,
        longPress: List<String> = emptyList()
    ) = KeySpec(label = ch, commitText = ch, type = KeyType.CHARACTER, weight = weight, longPressOptions = longPress)

    private fun getTopNumberRow(includeSindhiLongPress: Boolean): List<KeySpec> {
        return ENGLISH_DIGITS.mapIndexed { idx, digit ->
            val lp = if (includeSindhiLongPress) listOf(SINDHI_DIGITS[idx]) else emptyList()
            charKey(digit, longPress = lp)
        }
    }

    /**
     * MB Sindhi (Abdul-Majid Bhurgri) QWERTY phonetic layout with top number row.
     */
    fun getSindhiRows(isShifted: Boolean = false): List<List<KeySpec>> {
        val numberRow = getTopNumberRow(includeSindhiLongPress = true)

        if (!isShifted) {
            val row1 = listOf(
                charKey("ق", longPress = listOf("َ", "ً")),
                charKey("ص", longPress = listOf("ض")),
                charKey("ي", longPress = listOf("ِ", "ى", "ے")),
                charKey("ر", longPress = listOf("ڙ")),
                charKey("ت", longPress = listOf("ٽ", "ة")),
                charKey("ٿ", longPress = listOf("ث")),
                charKey("ع", longPress = listOf("غ")),
                charKey("ڳ", longPress = listOf("ھ")),
                charKey("و", longPress = listOf("ُ", "ؤ")),
                charKey("پ", longPress = listOf("ڦ")),
                charKey("چ", longPress = listOf("ڇ"))
            )
            val row2 = listOf(
                charKey("ا", longPress = listOf("آ", "أ", "إ")),
                charKey("س", longPress = listOf("ش")),
                charKey("د", longPress = listOf("ڊ", "ڌ", "ڍ", "ڏ")),
                charKey("ف", longPress = listOf("ڦ")),
                charKey("گ", longPress = listOf("گھ", "ڳ")),
                charKey("ه", longPress = listOf("ح", "ھ", "ة")),
                charKey("ج", longPress = listOf("جھ", "ڄ", "ڃ")),
                charKey("ڪ", longPress = listOf("ک")),
                charKey("ل", longPress = listOf("ٺ")),
                charKey("ک", longPress = listOf("؛")),
                charKey("ڱ", longPress = listOf("ٺ"))
            )
            val row3 = listOf(
                KeySpec(label = "⇧", commitText = "", type = KeyType.SHIFT, weight = 1.3f),
                charKey("ز", longPress = listOf("ذ")),
                charKey("خ", longPress = listOf("ّ")),
                charKey("ط", longPress = listOf("ظ")),
                charKey("ڀ", longPress = listOf("ء", "ؤ")),
                charKey("ب", longPress = listOf("ٻ")),
                charKey("ن", longPress = listOf("ڻ")),
                charKey("م", longPress = listOf("۾")),
                charKey("ڏ", longPress = listOf("ڊ")),
                charKey("ڌ", longPress = listOf("ڍ")),
                charKey("ڍ", longPress = listOf("ٺ")),
                KeySpec(label = "⌫", commitText = "", type = KeyType.BACKSPACE, weight = 1.3f)
            )
            val row4 = listOf(
                KeySpec(label = "?123", commitText = "", type = KeyType.MODE_SYMBOLS, weight = 1.35f),
                KeySpec(label = "😊", commitText = "", type = KeyType.STICKERS, weight = 1.05f),
                KeySpec(label = "🌐", commitText = "", type = KeyType.LANG_SWITCH, weight = 1.05f),
                KeySpec(label = "سنڌي (MB)", commitText = " ", type = KeyType.SPACE, weight = 4.1f),
                charKey("۔", weight = 1.0f, longPress = listOf("،", ".", "؟", "!")),
                KeySpec(label = "↵", commitText = "\n", type = KeyType.ENTER, weight = 1.45f)
            )
            return listOf(numberRow, row1, row2, row3, row4)
        } else {
            val row1 = listOf(
                charKey("َ", longPress = listOf("ً")),
                charKey("ض"),
                charKey("ِ", longPress = listOf("ٍ")),
                charKey("ڙ"),
                charKey("ٽ"),
                charKey("ث"),
                charKey("غ"),
                charKey("ھ"),
                charKey("ُ", longPress = listOf("ٌ")),
                charKey("ڦ"),
                charKey("ڇ")
            )
            val row2 = listOf(
                charKey("آ", longPress = listOf("أ", "إ")),
                charKey("ش"),
                charKey("ڊ"),
                charKey("ڦ"),
                charKey("گھ"),
                charKey("ح"),
                charKey("جھ"),
                charKey("ڄ"),
                charKey("ڃ"),
                charKey("؛"),
                charKey("ٺ")
            )
            val row3 = listOf(
                KeySpec(label = "⬆", commitText = "", type = KeyType.SHIFT, weight = 1.3f),
                charKey("ذ"),
                charKey("ّ", longPress = listOf("ْ")),
                charKey("ظ"),
                charKey("ء"),
                charKey("ٻ"),
                charKey("ڻ"),
                charKey("۾"),
                charKey("ۂ"),
                charKey("ؤ"),
                charKey("ئ", longPress = listOf("؟")),
                KeySpec(label = "⌫", commitText = "", type = KeyType.BACKSPACE, weight = 1.3f)
            )
            val row4 = listOf(
                KeySpec(label = "?123", commitText = "", type = KeyType.MODE_SYMBOLS, weight = 1.35f),
                KeySpec(label = "😊", commitText = "", type = KeyType.STICKERS, weight = 1.05f),
                KeySpec(label = "🌐", commitText = "", type = KeyType.LANG_SWITCH, weight = 1.05f),
                KeySpec(label = "سنڌي (MB)", commitText = " ", type = KeyType.SPACE, weight = 4.1f),
                charKey("؟", weight = 1.0f, longPress = listOf("۔", "،", ".", "!")),
                KeySpec(label = "↵", commitText = "\n", type = KeyType.ENTER, weight = 1.45f)
            )
            return listOf(numberRow, row1, row2, row3, row4)
        }
    }

    fun getEnglishRows(isShifted: Boolean): List<List<KeySpec>> {
        fun e(ch: String): KeySpec {
            val out = if (isShifted) ch.uppercase() else ch
            return charKey(out)
        }

        val numberRow = getTopNumberRow(includeSindhiLongPress = false)
        val row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map(::e)
        val row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map(::e)
        val row3 = buildList {
            add(KeySpec(label = if (isShifted) "⬆" else "⇧", commitText = "", type = KeyType.SHIFT, weight = 1.45f))
            listOf("z", "x", "c", "v", "b", "n", "m").forEach { add(e(it)) }
            add(KeySpec(label = "⌫", commitText = "", type = KeyType.BACKSPACE, weight = 1.45f))
        }
        val row4 = listOf(
            KeySpec(label = "?123", commitText = "", type = KeyType.MODE_SYMBOLS, weight = 1.35f),
            KeySpec(label = "😊", commitText = "", type = KeyType.STICKERS, weight = 1.05f),
            KeySpec(label = "🌐", commitText = "", type = KeyType.LANG_SWITCH, weight = 1.05f),
            KeySpec(label = "English", commitText = " ", type = KeyType.SPACE, weight = 4.1f),
            charKey(".", weight = 1.0f, longPress = listOf(",", "?", "!", ";", ":")),
            KeySpec(label = "↵", commitText = "\n", type = KeyType.ENTER, weight = 1.45f)
        )
        return listOf(numberRow, row1, row2, row3, row4)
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
        val row5 = listOf(
            KeySpec(label = alphaLabel, commitText = "", type = KeyType.MODE_ALPHA, weight = 1.35f),
            KeySpec(label = "😊", commitText = "", type = KeyType.STICKERS, weight = 1.05f),
            KeySpec(label = "🌐", commitText = "", type = KeyType.LANG_SWITCH, weight = 1.05f),
            KeySpec(label = "Space", commitText = " ", type = KeyType.SPACE, weight = 4.1f),
            charKey("۔", weight = 1.0f, longPress = listOf(".", "،", ",")),
            KeySpec(label = "↵", commitText = "\n", type = KeyType.ENTER, weight = 1.45f)
        )
        return listOf(row1, row2, row3, row4, row5)
    }
}
