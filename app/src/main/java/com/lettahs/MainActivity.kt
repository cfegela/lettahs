package com.lettahs

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lettahs.ui.GameScreen
import com.lettahs.ui.GameViewModel
import com.lettahs.ui.theme.LettahsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkBlueSystemBar = Color.parseColor("#070D19")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBlueSystemBar),
            navigationBarStyle = SystemBarStyle.dark(darkBlueSystemBar)
        )
        setContent {
            LettahsTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.factory(applicationContext)
                )
                GameScreen(viewModel = gameViewModel)
            }
        }
    }
}
