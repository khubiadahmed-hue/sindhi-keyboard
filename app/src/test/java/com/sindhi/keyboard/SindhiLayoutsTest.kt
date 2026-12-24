package com.sindhi.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SindhiLayoutsTest {

    @Test
    fun sindhiAlphabetCountIs52AndUnique() {
        assertEquals(52, SindhiLayouts.SINDHI_52_ALPHABETS.size)
        assertEquals(52, SindhiLayouts.SINDHI_52_ALPHABETS.toSet().size)
    }

    @Test
    fun all52SindhiAlphabetsAppearOnSingleScreen() {
        val rows = SindhiLayouts.getSindhiRows()
        val charKeys = rows.flatten()
            .filter { it.type == KeyType.CHARACTER }
            .map { it.commitText }

        for (letter in SindhiLayouts.SINDHI_52_ALPHABETS) {
            assertTrue("Missing Sindhi alphabet: $letter", charKeys.contains(letter))
        }
    }

    @Test
    fun symbolsPageContainsBothSindhiAndEnglishDigits() {
        val rows = SindhiLayouts.getSymbolsRows(KeyboardLanguage.SINDHI)
        val charKeys = rows.flatten()
            .filter { it.type == KeyType.CHARACTER }
            .map { it.commitText }

        for (d in SindhiLayouts.SINDHI_DIGITS) {
            assertTrue("Missing Sindhi digit: $d", charKeys.contains(d))
        }
        for (d in SindhiLayouts.ENGLISH_DIGITS) {
            assertTrue("Missing English digit: $d", charKeys.contains(d))
        }
    }

    @Test
    fun englishLayoutHas26LettersInLowerAndUpperCase() {
        val lower = SindhiLayouts.getEnglishRows(isShifted = false)
            .flatten()
            .filter { it.type == KeyType.CHARACTER && it.commitText.length == 1 && it.commitText[0].isLetter() }
            .map { it.commitText }
        assertEquals(('a'..'z').map { it.toString() }.toSet(), lower.toSet())

        val upper = SindhiLayouts.getEnglishRows(isShifted = true)
            .flatten()
            .filter { it.type == KeyType.CHARACTER && it.commitText.length == 1 && it.commitText[0].isLetter() }
            .map { it.commitText }
        assertEquals(('A'..'Z').map { it.toString() }.toSet(), upper.toSet())
    }
}
