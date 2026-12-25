package xyz.skidcorp.visuals.util

import org.polyfrost.compose.render.PolyColor
import xyz.skidcorp.visuals.config.VisualsConfig

object Theme {
    /** Seconds since start. Never large enough for a float to lose smoothness. */
    val seconds: Float get() = ((System.nanoTime() - START) / 1_000_000L % 3_600_000L) / 1000f

    private val START = System.nanoTime()

    /** The color for position [t] of a feature. [t] runs from 0 to 1 once around or along the effect. */
    fun color(useTheme: Boolean, custom: PolyColor, t: Float): Int {
        val moved = t + seconds * VisualsConfig.themeSpeed * 0.5f
        return when {
            useTheme -> Colors.cycle(themeColors(), moved)
            custom.gradientEnabled -> Colors.mix(custom.argb, custom.gradientArgb, Colors.pingPong(moved))
            else -> custom.argb
        }
    }

    private fun themeColors(): IntArray = with(VisualsConfig) {
        when (themeCount) {
            1 -> intArrayOf(themeColor1.argb)
            2 -> intArrayOf(themeColor1.argb, themeColor2.argb)
            3 -> intArrayOf(themeColor1.argb, themeColor2.argb, themeColor3.argb)
            else -> intArrayOf(themeColor1.argb, themeColor2.argb, themeColor3.argb, themeColor4.argb)
        }
    }
}
