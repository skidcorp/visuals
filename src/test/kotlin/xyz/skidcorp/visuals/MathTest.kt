package xyz.skidcorp.visuals

import xyz.skidcorp.visuals.render.Sprite
import xyz.skidcorp.visuals.util.Colors
import xyz.skidcorp.visuals.util.Easing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MathTest {
    private val red = 0xFFFF0000.toInt()
    private val blue = 0xFF0000FF.toInt()

    @Test
    fun `cycle starts and ends on the first color`() {
        val colors = intArrayOf(red, blue)
        assertEquals(red, Colors.cycle(colors, 0f))
        assertEquals(blue, Colors.cycle(colors, 0.5f))
        assertEquals(red, Colors.cycle(colors, 1f))
        assertEquals(blue, Colors.cycle(colors, -0.5f))
        assertEquals(red, Colors.cycle(intArrayOf(red), 0.7f))
    }

    @Test
    fun `fade and multiply keep the other channels`() {
        assertEquals(0x80FF0000.toInt(), Colors.fade(red, 0.5f))
        assertEquals(red, Colors.fade(red, 3f))
        assertEquals(red, Colors.multiply(red, -1))
        assertEquals(0xFF000000.toInt(), Colors.multiply(red, blue))
    }

    @Test
    fun `envelope rises, holds and falls`() {
        assertEquals(0.5f, Easing.envelope(0.5f, 1f, 1f, 1f))
        assertEquals(1f, Easing.envelope(1.5f, 1f, 1f, 1f))
        assertEquals(0.5f, Easing.envelope(2.5f, 1f, 1f, 1f))
        assertEquals(0f, Easing.envelope(9f, 1f, 1f, 1f))
        assertEquals(1f, Easing.envelope(0f, 0f, 1f, 1f))
    }

    @Test
    fun `easings start at zero and end at one`() {
        for (kind in 0..2) {
            assertEquals(0f, Easing.apply(kind, 0f), 1e-4f)
            assertEquals(1f, Easing.apply(kind, 1f), 1e-4f)
        }
    }

    @Test
    fun `every sprite is visible and doesn't touch its border`() {
        for (sprite in Sprite.entries) {
            val alpha = sprite.pixels().map { it ushr 24 }
            assertTrue(alpha.max() > 200, "$sprite is too faint")
            val size = sprite.size
            val border = (0 until size).flatMap { listOf(it, it + size * (size - 1), it * size, it * size + size - 1) }
            assertTrue(border.all { alpha[it] < 30 }, "$sprite is cut off at its border")
        }
    }
}
