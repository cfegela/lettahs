package com.lettahs.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.lettahs.data.GameStats
import com.lettahs.data.WordRepository
import com.lettahs.game.LetterState
import com.lettahs.ui.SubmittedGuess
import com.lettahs.ui.theme.MonotoneColors
import com.lettahs.ui.theme.PecitaFontFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val TileGap = 6.dp

@Composable
fun LetterGrid(
    guesses: List<SubmittedGuess>,
    currentInput: String,
    invalidAttempt: Int,
    modifier: Modifier = Modifier
) {
    val rows = GameStats.MAX_GUESSES
    val cols = WordRepository.WORD_LENGTH

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val tileSize: Dp = min(
            (maxWidth - TileGap * (cols - 1)) / cols,
            (maxHeight - TileGap * (rows - 1)) / rows
        ).coerceAtMost(68.dp)

        // Horizontal shake for the active row when a guess is rejected
        val shake = remember { Animatable(0f) }
        LaunchedEffect(invalidAttempt) {
            if (invalidAttempt == 0) return@LaunchedEffect
            for (x in listOf(-10f, 10f, -8f, 8f, -4f, 4f, 0f)) {
                shake.animateTo(x, tween(durationMillis = 45, easing = LinearEasing))
            }
        }
        val shakePx = with(LocalDensity.current) { shake.value.dp.toPx() }

        Column(verticalArrangement = Arrangement.spacedBy(TileGap)) {
            for (row in 0 until rows) {
                val submitted = guesses.getOrNull(row)
                val isActiveRow = row == guesses.size
                val rowModifier = if (isActiveRow) {
                    Modifier.offset { IntOffset(shakePx.roundToInt(), 0) }
                } else {
                    Modifier
                }
                Row(
                    modifier = rowModifier,
                    horizontalArrangement = Arrangement.spacedBy(TileGap)
                ) {
                    for (col in 0 until cols) {
                        val letter: Char? = when {
                            submitted != null -> submitted.word[col]
                            isActiveRow -> currentInput.getOrNull(col)
                            else -> null
                        }
                        LetterTile(
                            letter = letter,
                            state = submitted?.states?.get(col),
                            animateReveal = row == guesses.lastIndex,
                            revealDelayMs = col * RevealTiming.STAGGER_MS,
                            size = tileSize
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterTile(
    letter: Char?,
    state: LetterState?,
    animateReveal: Boolean,
    revealDelayMs: Int,
    size: Dp
) {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(state) {
        when {
            state == null -> rotation.snapTo(0f)
            animateReveal && rotation.value < 180f -> {
                delay(revealDelayMs.toLong())
                rotation.animateTo(180f, tween(RevealTiming.FLIP_HALF_MS * 2, easing = LinearEasing))
            }
            else -> rotation.snapTo(180f)
        }
    }

    // Small pop when a letter is typed into the tile
    val pop = remember { Animatable(1f) }
    LaunchedEffect(letter) {
        if (letter != null && state == null) {
            pop.snapTo(1.1f)
            pop.animateTo(1f, tween(100))
        }
    }

    val revealed = state != null && rotation.value >= 90f
    val shape = RoundedCornerShape(4.dp)
    val density = LocalDensity.current

    val base = Modifier
        .size(size)
        .graphicsLayer {
            val r = rotation.value
            rotationX = if (r < 90f) r else r - 180f
            cameraDistance = 12f * density.density
            scaleX = pop.value
            scaleY = pop.value
        }
        .clip(shape)

    val styled = if (revealed) {
        base.background(state!!.fill())
    } else {
        base
            .background(MonotoneColors.AppBackground)
            .border(
                width = 2.dp,
                color = if (letter != null) MonotoneColors.TileFilledBorder else MonotoneColors.TileEmptyBorder,
                shape = shape
            )
    }

    Box(modifier = styled, contentAlignment = Alignment.Center) {
        if (letter != null) {
            val fontSize = with(density) { (size * 0.62f).toSp() }
            Text(
                text = letter.uppercaseChar().toString(),
                color = if (revealed) state!!.onFill() else MonotoneColors.OnDarkPrimary,
                maxLines = 1,
                style = TextStyle(
                    fontFamily = PecitaFontFamily,
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
        }
    }
}
