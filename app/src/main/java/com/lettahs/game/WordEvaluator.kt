package com.lettahs.game

enum class LetterState {
    CORRECT,
    PRESENT,
    ABSENT;

    /** Higher rank wins when merging keyboard hints. */
    val rank: Int
        get() = when (this) {
            CORRECT -> 3
            PRESENT -> 2
            ABSENT -> 1
        }
}

object WordEvaluator {

    /**
     * Scores [guess] against [answer] using the standard rules: exact matches first, then
     * misplaced letters are marked present only as many times as they remain unmatched in the answer.
     */
    fun evaluate(guess: String, answer: String): List<LetterState> {
        require(guess.length == answer.length) { "Guess and answer must be the same length" }
        val result = MutableList(guess.length) { LetterState.ABSENT }
        val remaining = mutableMapOf<Char, Int>()

        for (i in guess.indices) {
            if (guess[i] == answer[i]) {
                result[i] = LetterState.CORRECT
            } else {
                remaining[answer[i]] = (remaining[answer[i]] ?: 0) + 1
            }
        }
        for (i in guess.indices) {
            if (result[i] == LetterState.CORRECT) continue
            val count = remaining[guess[i]] ?: 0
            if (count > 0) {
                result[i] = LetterState.PRESENT
                remaining[guess[i]] = count - 1
            }
        }
        return result
    }
}
