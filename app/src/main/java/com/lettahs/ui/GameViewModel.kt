package com.lettahs.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lettahs.data.GameStats
import com.lettahs.data.SharedPrefsStatsStore
import com.lettahs.data.StatsStore
import com.lettahs.data.WordRepository
import com.lettahs.game.LetterState
import com.lettahs.game.WordEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class SubmittedGuess(
    val word: String,
    val states: List<LetterState>
)

enum class GameStatus { PLAYING, WON, LOST }

data class LettahsUiState(
    val gameId: Int = 0,
    val answer: String = "",
    val guesses: List<SubmittedGuess> = emptyList(),
    val currentInput: String = "",
    val keyStates: Map<Char, LetterState> = emptyMap(),
    val status: GameStatus = GameStatus.PLAYING,
    val message: String? = null,
    /** Increments every time a message is posted so identical messages re-trigger the UI. */
    val messageId: Int = 0,
    /** Increments on every rejected submission to drive the row shake animation. */
    val invalidAttempt: Int = 0,
    val stats: GameStats = GameStats()
) {
    val isGameOver: Boolean get() = status != GameStatus.PLAYING
    val canType: Boolean get() = !isGameOver && currentInput.length < WordRepository.WORD_LENGTH
}

class GameViewModel(
    private val words: WordRepository,
    private val statsStore: StatsStore,
    private val random: Random = Random.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LettahsUiState(answer = pickAnswer(previous = null), stats = statsStore.load())
    )
    val uiState: StateFlow<LettahsUiState> = _uiState.asStateFlow()

    fun onLetter(letter: Char) {
        val c = letter.lowercaseChar()
        if (c !in 'a'..'z') return
        _uiState.update { if (it.canType) it.copy(currentInput = it.currentInput + c) else it }
    }

    fun onBackspace() {
        _uiState.update {
            if (it.isGameOver || it.currentInput.isEmpty()) it
            else it.copy(currentInput = it.currentInput.dropLast(1))
        }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isGameOver) return
        val guess = state.currentInput

        when {
            guess.length < WordRepository.WORD_LENGTH -> reject("Not enough letters")
            !words.isValid(guess) -> reject("Not in word list")
            else -> accept(guess)
        }
    }

    /**
     * Starts a fresh puzzle. Abandoning a puzzle that already has guesses counts as a loss
     * so streaks can't be protected by restarting.
     */
    fun startNewGame() {
        _uiState.update {
            val abandoned = !it.isGameOver && it.guesses.isNotEmpty()
            val stats = if (abandoned) it.stats.recordLoss().also(statsStore::save) else it.stats
            LettahsUiState(
                gameId = it.gameId + 1,
                answer = pickAnswer(previous = it.answer),
                stats = stats
            )
        }
    }

    private fun accept(guess: String) {
        _uiState.update { state ->
            val evaluation = WordEvaluator.evaluate(guess, state.answer)
            val guesses = state.guesses + SubmittedGuess(guess, evaluation)
            val keyStates = state.keyStates.toMutableMap()
            guess.forEachIndexed { i, c ->
                val existing = keyStates[c]
                if (existing == null || evaluation[i].rank > existing.rank) keyStates[c] = evaluation[i]
            }

            val status = when {
                guess == state.answer -> GameStatus.WON
                guesses.size >= GameStats.MAX_GUESSES -> GameStatus.LOST
                else -> GameStatus.PLAYING
            }
            val stats = when (status) {
                GameStatus.WON -> state.stats.recordWin(guesses.size)
                GameStatus.LOST -> state.stats.recordLoss()
                GameStatus.PLAYING -> state.stats
            }
            if (status != GameStatus.PLAYING) statsStore.save(stats)

            state.copy(
                guesses = guesses,
                currentInput = "",
                keyStates = keyStates,
                status = status,
                stats = stats
            )
        }
    }

    private fun reject(message: String) {
        _uiState.update {
            it.copy(
                message = message,
                messageId = it.messageId + 1,
                invalidAttempt = it.invalidAttempt + 1
            )
        }
    }

    private fun pickAnswer(previous: String?): String {
        val pool = words.answers
        if (pool.size == 1) return pool.first()
        var next: String
        do {
            next = pool[random.nextInt(pool.size)]
        } while (next == previous)
        return next
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = GameViewModel(
                words = WordRepository.fromAssets(context),
                statsStore = SharedPrefsStatsStore(context)
            ) as T
        }
    }
}
