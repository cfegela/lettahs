package com.lettahs.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.lettahs.data.GameStats
import com.lettahs.ui.theme.MonotoneColors
import com.lettahs.ui.theme.PecitaFontFamily

@Composable
private fun DialogCard(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MonotoneColors.DialogSurface)
                .border(1.5.dp, MonotoneColors.DialogBorder, RoundedCornerShape(8.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
        }
    }
}

@Composable
private fun RowScope.SecondaryButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, MonotoneColors.ControlBorder, RoundedCornerShape(6.dp))
            .background(MonotoneColors.AppBackground)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = MonotoneColors.OnDarkPrimary)
    }
}

@Composable
private fun RowScope.PrimaryButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(MonotoneColors.OnDarkPrimary)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MonotoneColors.AppBackground
        )
    }
}

@Composable
fun GameOverDialog(
    won: Boolean,
    answer: String,
    guessCount: Int,
    stats: GameStats,
    onNewGame: () -> Unit,
    onDismiss: () -> Unit
) {
    DialogCard(onDismiss = onDismiss) {
        Text(
            text = if (won) "Solved" else "So close",
            style = MaterialTheme.typography.titleLarge,
            color = MonotoneColors.OnDarkPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (won) {
                if (guessCount == 1) "Got it in 1 guess." else "Got it in $guessCount guesses."
            } else {
                "The word was"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MonotoneColors.OnDarkSecondary,
            textAlign = TextAlign.Center
        )
        if (!won) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = answer.uppercase(),
                color = MonotoneColors.OnDarkPrimary,
                style = TextStyle(
                    fontFamily = PecitaFontFamily,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    letterSpacing = 3.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }

        Spacer(Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatCell(stats.played.toString(), "Played")
            StatCell(stats.winPercent.toString(), "Win %")
            StatCell(stats.currentStreak.toString(), "Streak")
            StatCell(stats.maxStreak.toString(), "Best")
        }

        Spacer(Modifier.height(18.dp))
        GuessDistribution(stats = stats, highlightRow = if (won) guessCount - 1 else null)

        Spacer(Modifier.height(22.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton(text = "View Board", onClick = onDismiss)
            PrimaryButton(text = "New Game", onClick = onNewGame)
        }
    }
}

@Composable
private fun StatCell(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = MonotoneColors.OnDarkPrimary,
            style = TextStyle(
                fontFamily = PecitaFontFamily,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MonotoneColors.OnDarkSecondary)
    }
}

@Composable
private fun GuessDistribution(stats: GameStats, highlightRow: Int?) {
    val max = (stats.guessDistribution.maxOrNull() ?: 0).coerceAtLeast(1)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        stats.guessDistribution.forEachIndexed { i, count ->
            val highlighted = i == highlightRow
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${i + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MonotoneColors.OnDarkSecondary,
                    modifier = Modifier.width(16.dp)
                )
                Row(modifier = Modifier.weight(1f)) {
                    val fraction = count.toFloat() / max
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceAtLeast(0.08f))
                            .widthIn(min = 22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (highlighted) MonotoneColors.TileCorrect else MonotoneColors.TileAbsent)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (highlighted) MonotoneColors.InkPrimary else MonotoneColors.OnDarkPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RestartConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    DialogCard(onDismiss = onDismiss) {
        Text(text = "New Word?", style = MaterialTheme.typography.titleLarge, color = MonotoneColors.OnDarkPrimary)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Abandon this puzzle and start a new one? It will count as a loss.",
            style = MaterialTheme.typography.bodyMedium,
            color = MonotoneColors.OnDarkSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(text = "Cancel", onClick = onDismiss)
            PrimaryButton(text = "New Word", onClick = onConfirm)
        }
    }
}
