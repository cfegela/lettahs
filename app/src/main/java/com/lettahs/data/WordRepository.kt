package com.lettahs.data

import android.content.Context

class WordRepository(
    answers: List<String>,
    validGuesses: Collection<String>
) {
    val answers: List<String> = answers.map { it.lowercase() }.distinct()
    private val valid: Set<String> = (validGuesses.map { it.lowercase() } + this.answers).toHashSet()

    init {
        require(this.answers.isNotEmpty()) { "Answer list must not be empty" }
    }

    fun isValid(word: String): Boolean = word.lowercase() in valid

    companion object {
        const val WORD_LENGTH = 5

        fun fromAssets(context: Context): WordRepository {
            fun read(name: String): List<String> =
                context.assets.open(name).bufferedReader().useLines { lines ->
                    lines.map { it.trim() }
                        .filter { it.length == WORD_LENGTH && it.all(Char::isLetter) }
                        .toList()
                }
            return WordRepository(
                answers = read("answers.txt"),
                validGuesses = read("valid_guesses.txt")
            )
        }
    }
}
