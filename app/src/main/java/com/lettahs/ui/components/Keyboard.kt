package com.lettahs.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lettahs.game.LetterState
import com.lettahs.ui.theme.MonotoneColors
import com.lettahs.ui.theme.PecitaFontFamily

private val KeyRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
private val KeyGap = 5.dp
private val KeyHeight = 56.dp

/**
 * On-screen keyboard. Unlike the classic layout, Backspace sits bottom-left and
 * Enter (submit) sits bottom-right.
 */
@Composable
fun Keyboard(
    keyStates: Map<Char, LetterState>,
    onLetter: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(KeyGap + 2.dp)
    ) {
        KeyRows.forEachIndexed { index, letters ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(KeyGap)
            ) {
                when (index) {
                    1 -> Spacer(Modifier.weight(0.5f))
                    2 -> SpecialKey(weight = 1.5f, onClick = onBackspace) {
                        Icon(
                            imageVector = BackspaceIcon,
                            contentDescription = "Backspace",
                            tint = MonotoneColors.OnDarkPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                letters.forEach { c ->
                    LetterKey(letter = c, state = keyStates[c], onClick = { onLetter(c) })
                }

                when (index) {
                    1 -> Spacer(Modifier.weight(0.5f))
                    2 -> SpecialKey(weight = 1.5f, onClick = onSubmit) {
                        Text(
                            text = "Enter",
                            color = MonotoneColors.OnDarkPrimary,
                            maxLines = 1,
                            style = KeyTextStyle.copy(fontSize = 15.sp)
                        )
                    }
                }
            }
        }
    }
}

private val KeyTextStyle = TextStyle(
    fontFamily = PecitaFontFamily,
    fontSize = 22.sp,
    lineHeight = 24.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

@Composable
private fun RowScope.LetterKey(letter: Char, state: LetterState?, onClick: () -> Unit) {
    val background = state?.fill() ?: MonotoneColors.KeyDefault
    val content = state?.onFill() ?: MonotoneColors.OnDarkPrimary
    Box(
        modifier = Modifier
            .weight(1f)
            .height(KeyHeight)
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.uppercaseChar().toString(),
            color = content,
            maxLines = 1,
            style = KeyTextStyle
        )
    }
}

@Composable
private fun RowScope.SpecialKey(
    weight: Float,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .height(KeyHeight)
            .clip(RoundedCornerShape(6.dp))
            .background(MonotoneColors.KeyDefault)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private val BackspaceIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Backspace",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(22f, 3f)
            horizontalLineTo(7f)
            curveTo(6.31f, 3f, 5.77f, 3.35f, 5.41f, 3.88f)
            lineTo(0f, 12f)
            lineTo(5.41f, 20.11f)
            curveTo(5.77f, 20.64f, 6.31f, 21f, 7f, 21f)
            horizontalLineTo(22f)
            curveTo(23.1f, 21f, 24f, 20.1f, 24f, 19f)
            verticalLineTo(5f)
            curveTo(24f, 3.9f, 23.1f, 3f, 22f, 3f)
            close()
            moveTo(19f, 15.59f)
            lineTo(17.59f, 17f)
            lineTo(14f, 13.41f)
            lineTo(10.41f, 17f)
            lineTo(9f, 15.59f)
            lineTo(12.59f, 12f)
            lineTo(9f, 8.41f)
            lineTo(10.41f, 7f)
            lineTo(14f, 10.59f)
            lineTo(17.59f, 7f)
            lineTo(19f, 8.41f)
            lineTo(15.41f, 12f)
            lineTo(19f, 15.59f)
            close()
        }
    }.build()
}
