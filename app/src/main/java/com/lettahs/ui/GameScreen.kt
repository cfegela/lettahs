package com.lettahs.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lettahs.game.LetterState
import com.lettahs.ui.components.GameOverDialog
import com.lettahs.ui.components.Keyboard
import com.lettahs.ui.components.LetterGrid
import com.lettahs.ui.components.RestartConfirmDialog
import com.lettahs.ui.components.RevealTiming
import com.lettahs.ui.theme.MonotoneColors
import com.lettahs.ui.theme.PecitaFontFamily
import kotlinx.coroutines.delay

private const val MESSAGE_DURATION_MS = 1500L

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showRestartConfirm by remember { mutableStateOf(false) }

    // Hold keyboard colors until the tile flip finishes, so the answer isn't spoiled early.
    var shownKeyStates by remember { mutableStateOf<Map<Char, LetterState>>(emptyMap()) }
    LaunchedEffect(uiState.keyStates) {
        if (uiState.keyStates.isNotEmpty()) delay(RevealTiming.TOTAL_MS.toLong())
        shownKeyStates = uiState.keyStates
    }

    // Game-over dialog appears after the final row has flipped
    var showGameOver by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.gameId, uiState.status) {
        showGameOver = false
        if (uiState.isGameOver) {
            delay(RevealTiming.TOTAL_MS.toLong() + 300)
            showGameOver = true
        }
    }

    // Transient toast-style message
    var visibleMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(uiState.messageId) {
        val msg = uiState.message ?: return@LaunchedEffect
        visibleMessage = msg
        delay(MESSAGE_DURATION_MS)
        visibleMessage = null
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MonotoneColors.AppBackground)
            .safeDrawingPadding()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Enter, Key.NumPadEnter -> { viewModel.onSubmit(); true }
                    Key.Backspace, Key.Delete -> { viewModel.onBackspace(); true }
                    else -> {
                        val c = event.utf16CodePoint.toChar()
                        if (c.isLetter()) { viewModel.onLetter(c); true } else false
                    }
                }
            }
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        // Top bar: "Lettahs" title in Pecita + new word button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Lettahs",
                color = MonotoneColors.OnDarkPrimary,
                maxLines = 1,
                style = TextStyle(
                    fontFamily = PecitaFontFamily,
                    fontSize = 28.sp,
                    lineHeight = 32.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        if (!uiState.isGameOver && uiState.guesses.isNotEmpty()) {
                            showRestartConfirm = true
                        } else {
                            viewModel.startNewGame()
                        }
                    }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "New Word",
                    tint = MonotoneColors.OnDarkPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(thickness = 1.dp, color = MonotoneColors.Divider)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            LetterGrid(
                guesses = uiState.guesses,
                currentInput = uiState.currentInput,
                invalidAttempt = uiState.invalidAttempt,
                modifier = Modifier.fillMaxSize()
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = visibleMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Text(
                    text = visibleMessage.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MonotoneColors.AppBackground,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MonotoneColors.OnDarkPrimary)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        Keyboard(
            keyStates = shownKeyStates,
            onLetter = viewModel::onLetter,
            onBackspace = viewModel::onBackspace,
            onSubmit = viewModel::onSubmit
        )
    }

    if (showRestartConfirm) {
        RestartConfirmDialog(
            onConfirm = {
                showRestartConfirm = false
                viewModel.startNewGame()
            },
            onDismiss = { showRestartConfirm = false }
        )
    }

    if (showGameOver && uiState.isGameOver) {
        GameOverDialog(
            won = uiState.status == GameStatus.WON,
            answer = uiState.answer,
            guessCount = uiState.guesses.size,
            stats = uiState.stats,
            onNewGame = viewModel::startNewGame,
            onDismiss = { showGameOver = false }
        )
    }
}
