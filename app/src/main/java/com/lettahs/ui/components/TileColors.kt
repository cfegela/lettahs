package com.lettahs.ui.components

import androidx.compose.ui.graphics.Color
import com.lettahs.game.LetterState
import com.lettahs.ui.theme.MonotoneColors

/** Reveal timing shared by the grid, keyboard and game-over dialog. */
object RevealTiming {
    const val FLIP_HALF_MS = 250
    const val STAGGER_MS = 250
    const val TOTAL_MS = STAGGER_MS * 4 + FLIP_HALF_MS * 2
}

fun LetterState.fill(): Color = when (this) {
    LetterState.CORRECT -> MonotoneColors.TileCorrect
    LetterState.PRESENT -> MonotoneColors.TilePresent
    LetterState.ABSENT -> MonotoneColors.TileAbsent
}

fun LetterState.onFill(): Color = when (this) {
    LetterState.CORRECT -> MonotoneColors.OnTileCorrect
    LetterState.PRESENT -> MonotoneColors.OnTilePresent
    LetterState.ABSENT -> MonotoneColors.OnTileAbsent
}
