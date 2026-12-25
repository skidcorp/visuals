package xyz.skidcorp.visuals.util

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

object Colors {
    fun mix(from: Int, to: Int, t: Float): Int {
        val f = t.coerceIn(0f, 1f)
        fun channel(shift: Int): Int {
            val a = from ushr shift and 255
            val b = to ushr shift and 255
            return (a + (b - a) * f).roundToInt() shl shift
        }
        return channel(24) or channel(16) or channel(8) or channel(0)
    }

    /** Multiplies the color channels and keeps the alpha of [argb]. */
    fun multiply(argb: Int, tint: Int): Int {
        fun channel(shift: Int) = (argb ushr shift and 255) * (tint ushr shift and 255) / 255 shl shift
        return argb and 0xFF000000.toInt() or channel(16) or channel(8) or channel(0)
    }

    fun fade(argb: Int, factor: Float): Int {
        val alpha = ((argb ushr 24) * factor.coerceIn(0f, 1f)).roundToInt()
        return argb and 0xFFFFFF or (alpha shl 24)
    }

    /** Position [t] on an endless gradient through [colors]. Whole numbers all give the first color. */
    fun cycle(colors: IntArray, t: Float): Int {
        val at = (t - floor(t)) * colors.size
        val index = at.toInt().coerceAtMost(colors.size - 1)
        return mix(colors[index], colors[(index + 1) % colors.size], at - index)
    }

    /** Runs 0, 1, 0 while [t] goes from one whole number to the next. */
    fun pingPong(t: Float): Float = 1f - abs((t - floor(t)) * 2f - 1f)
}
