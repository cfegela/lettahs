package com.lettahs.ui.theme

import androidx.compose.ui.graphics.Color

object MonotoneColors {
    // Very dark midnight blue app backdrop & chrome (shared with Yazqueen)
    val AppBackground = Color(0xFF070D19)
    val DialogSurface = Color(0xFF0F192E)
    val DialogBorder = Color(0xFF2B3E63)
    val ControlBorder = Color(0xFF364B73)
    val OnDarkPrimary = Color(0xFFEEF3FA)
    val OnDarkSecondary = Color(0xFF8FA3C4)
    val Divider = Color(0xFF1A2842)
    val InkPrimary = Color(0xFF0B1528)

    // Letter tile states, kept within the cool blue monotone palette.
    // Each state is separated by lightness so they stay readable without hue.
    val TileEmptyBorder = Color(0xFF283A5C)
    val TileFilledBorder = Color(0xFF8FA3C4)
    val TileCorrect = Color(0xFFEAF0F8)      // paper: letter in the right spot
    val TilePresent = Color(0xFF5A77A8)      // mid blue: letter elsewhere in word
    val TileAbsent = Color(0xFF1C2A45)       // deep blue: letter not in word
    val OnTileCorrect = InkPrimary
    val OnTilePresent = Color(0xFFFFFFFF)
    val OnTileAbsent = Color(0xFF8FA3C4)

    val KeyDefault = Color(0xFF34497A)
}
