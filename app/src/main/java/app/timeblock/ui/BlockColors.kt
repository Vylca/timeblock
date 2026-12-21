package app.timeblock.ui

import androidx.compose.ui.graphics.Color

object BlockColors {
    val all = listOf(
        Color(0xFFE5484D), // 0 red
        Color(0xFFF76B15), // 1 orange
        Color(0xFFFFC53D), // 2 amber
        Color(0xFF46A758), // 3 green
        Color(0xFF12A594), // 4 teal
        Color(0xFF0090FF), // 5 blue
        Color(0xFF6E56CF), // 6 violet
        Color(0xFFD6409F), // 7 pink
        Color(0xFF8D8D8D), // 8 grey
    )
    const val DEFAULT = 6

    operator fun get(index: Int): Color = all[index.mod(all.size)]
}
