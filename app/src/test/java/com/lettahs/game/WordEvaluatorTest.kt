package com.lettahs.game

import com.lettahs.game.LetterState.ABSENT
import com.lettahs.game.LetterState.CORRECT
import com.lettahs.game.LetterState.PRESENT
import org.junit.Assert.assertEquals
import org.junit.Test

class WordEvaluatorTest {

    @Test
    fun `exact match is all correct`() {
        assertEquals(List(5) { CORRECT }, WordEvaluator.evaluate("crane", "crane"))
    }

    @Test
    fun `misplaced letters are present and placed letters are correct`() {
        assertEquals(
            listOf(PRESENT, PRESENT, CORRECT, CORRECT, PRESENT),
            WordEvaluator.evaluate("react", "trace")
        )
    }

    @Test
    fun `duplicate guess letter marked present only once when answer has one`() {
        assertEquals(
            listOf(PRESENT, ABSENT, PRESENT, ABSENT, ABSENT),
            WordEvaluator.evaluate("lloyd", "hotel")
        )
    }

    @Test
    fun `correct matches consume letters before misplaced duplicates`() {
        assertEquals(
            listOf(ABSENT, PRESENT, CORRECT, CORRECT, ABSENT),
            WordEvaluator.evaluate("lolly", "hello")
        )
    }

    @Test
    fun `duplicate answer letters allow two presents`() {
        assertEquals(
            listOf(PRESENT, PRESENT, ABSENT, ABSENT, ABSENT),
            WordEvaluator.evaluate("eerie", "speed")
        )
    }
}
