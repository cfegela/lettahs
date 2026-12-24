package com.lettahs.ui

import com.lettahs.data.InMemoryStatsStore
import com.lettahs.data.WordRepository
import com.lettahs.game.LetterState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    private fun vm(
        answers: List<String> = listOf("crane"),
        valid: List<String> = listOf("slate", "trace", "lolly"),
        store: InMemoryStatsStore = InMemoryStatsStore()
    ) = GameViewModel(WordRepository(answers, valid), store)

    private fun GameViewModel.type(word: String) = word.forEach(::onLetter)

    @Test
    fun `typing is capped at five letters and backspace removes one`() {
        val vm = vm()
        vm.type("slatex")
        assertEquals("slate", vm.uiState.value.currentInput)
        vm.onBackspace()
        assertEquals("slat", vm.uiState.value.currentInput)
    }

    @Test
    fun `short and unknown words are rejected without using a guess`() {
        val vm = vm()
        vm.type("sla")
        vm.onSubmit()
        assertEquals("Not enough letters", vm.uiState.value.message)

        vm.type("xx")
        vm.onSubmit()
        assertEquals("Not in word list", vm.uiState.value.message)
        assertEquals(2, vm.uiState.value.invalidAttempt)
        assertTrue(vm.uiState.value.guesses.isEmpty())
        assertEquals("slaxx", vm.uiState.value.currentInput)
    }

    @Test
    fun `valid guess is scored and keyboard keeps best state`() {
        val vm = vm()
        vm.type("trace")
        vm.onSubmit()
        val state = vm.uiState.value
        assertEquals(1, state.guesses.size)
        assertEquals("", state.currentInput)
        assertEquals(LetterState.CORRECT, state.keyStates['e'])
        assertEquals(LetterState.ABSENT, state.keyStates['t'])
        assertEquals(LetterState.CORRECT, state.keyStates['r'])
        assertEquals(LetterState.PRESENT, state.keyStates['c'])
    }

    @Test
    fun `solving the word wins and records stats`() {
        val store = InMemoryStatsStore()
        val vm = vm(store = store)
        vm.type("slate"); vm.onSubmit()
        vm.type("crane"); vm.onSubmit()

        assertEquals(GameStatus.WON, vm.uiState.value.status)
        val stats = store.load()
        assertEquals(1, stats.wins)
        assertEquals(1, stats.currentStreak)
        assertEquals(1, stats.guessDistribution[1])

        vm.onLetter('a')
        assertEquals("", vm.uiState.value.currentInput)
    }

    @Test
    fun `six misses loses and resets streak`() {
        val store = InMemoryStatsStore()
        val vm = vm(store = store)
        repeat(6) { vm.type("slate"); vm.onSubmit() }
        assertEquals(GameStatus.LOST, vm.uiState.value.status)
        assertEquals(1, store.load().played)
        assertEquals(0, store.load().wins)
    }

    @Test
    fun `abandoning an in-progress game counts as a loss`() {
        val store = InMemoryStatsStore()
        val vm = vm(answers = listOf("crane", "slate"), store = store)
        val firstAnswer = vm.uiState.value.answer
        vm.type("trace"); vm.onSubmit()
        vm.startNewGame()

        assertEquals(1, store.load().played)
        assertTrue(vm.uiState.value.guesses.isEmpty())
        assertNotEquals(firstAnswer, vm.uiState.value.answer)
    }
}
