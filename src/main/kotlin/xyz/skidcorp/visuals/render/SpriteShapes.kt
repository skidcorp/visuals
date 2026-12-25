package xyz.skidcorp.visuals.render

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Every sprite is a formula: opacity at a point, where both coordinates run from -1 to 1 and y points down. */
enum class Sprite(val size: Int, private val shape: (Float, Float) -> Float) {
    STAR(64, { x, y ->
        val slice = 2f * PI.toFloat() / 5f
        val angle = atan2(x, -y)
        val local = abs(angle - slice * Math.round(angle / slice))
        // Straight edge from the tip at radius 0.9 to the notch at radius 0.38
        val r = hypot(x, y)
        val notchX = 0.38f * cos(slice / 2); val notchY = 0.38f * sin(slice / 2)
        val edgeX = notchX - 0.9f; val length = hypot(edgeX, notchY)
        solid(((r * cos(local) - 0.9f) * notchY - r * sin(local) * edgeX) / length)
    }),
    HEART(64, { x, y ->
        // Half a heart with its tip at the origin and its notch at (0, 1)
        val scale = 0.68f
        val hx = abs(x) * scale
        val hy = -y * scale + 0.55f
        val distance = if (hx + hy > 1f) hypot(hx - 0.25f, hy - 0.75f) - sqrt(2f) / 4f
        else {
            val along = 0.5f * maxOf(hx + hy, 0f)
            val edge = minOf(hypot(hx, hy - 1f), hypot(hx - along, hy - along))
            if (hx > hy) edge else -edge
        }
        solid(distance / scale)
    }),
    GLOW(64, { x, y ->
        val r = hypot(x, y)
        if (r >= 1f) 0f else ((exp(-4.5f * r * r) - exp(-4.5f)) / (1f - exp(-4.5f))).coerceIn(0f, 1f)
    }),
    SNOWFLAKE(64, { x, y ->
        val slice = PI.toFloat() / 3f
        val angle = atan2(y, x)
        val local = angle - slice * Math.round(angle / slice)
        val r = hypot(x, y)
        val along = r * cos(local); val across = abs(r * sin(local))
        val arm = segment(along, across, 0f, 0f, 0.88f, 0f)
        val outer = segment(along, across, 0.55f, 0f, 0.75f, 0.2f)
        val inner = segment(along, across, 0.3f, 0f, 0.45f, 0.15f)
        solid(minOf(arm, outer, inner) - 0.055f)
    }),
    SPARK(64, { x, y ->
        val spread = sqrt(abs(x)) + sqrt(abs(y))
        (1f - spread).coerceIn(0f, 1f).pow(0.6f)
    }),
    RING_THIN(128, { x, y -> ring(hypot(x, y), 0.88f, 0.02f, 0.10f) }),
    RING_BOLD(128, { x, y -> ring(hypot(x, y), 0.78f, 0.09f, 0.12f) }),
    RING_DOUBLE(128, { x, y -> val r = hypot(x, y); maxOf(ring(r, 0.88f, 0.02f, 0.08f), 0.7f * ring(r, 0.6f, 0.015f, 0.07f)) }),
    RING_PORTAL(128, { x, y ->
        val r = hypot(x, y)
        val arms = 0.5f + 0.5f * sin(atan2(y, x) * 5f + r * 9f)
        val body = if (r < 0.86f) r.pow(1.5f) * arms * 0.75f else 0f
        maxOf(body, ring(r, 0.88f, 0.025f, 0.09f))
    }),
    RING_DASHED(128, { x, y ->
        val r = hypot(x, y)
        val dash = ((sin(atan2(y, x) * 12f) + 0.25f) * 4f).coerceIn(0f, 1f)
        maxOf(ring(r, 0.86f, 0.035f, 0.06f) * dash, 0.6f * ring(r, 0.7f, 0.01f, 0.05f))
    }),
    /** Four curved corners pointing inwards. */
    MARKER(128, { x, y ->
        val r = hypot(x, y)
        val diagonal = abs(sin(2f * atan2(y, x)))
        val arc = ring(r, 0.84f, 0.035f, 0.05f) * ((diagonal - 0.6f) * 8f).coerceIn(0f, 1f)
        val ax = maxOf(abs(x), abs(y)); val ay = minOf(abs(x), abs(y))
        val tick = solid(maxOf(abs(ax - 0.62f) - 0.12f, ay - (ax - 0.5f) * 0.3f))
        maxOf(arc, tick)
    });

    /** White pixels, the shape is in the alpha channel, so vertex colors tint them. */
    fun pixels(): IntArray = IntArray(size * size) { i ->
        val x = (i % size + 0.5f) / size * 2f - 1f
        val y = (i / size + 0.5f) / size * 2f - 1f
        (shape(x, y).coerceIn(0f, 1f) * 255f).toInt() shl 24 or 0xFFFFFF
    }

    companion object {
        val RINGS = listOf(RING_THIN, RING_BOLD, RING_DOUBLE, RING_PORTAL, RING_DASHED)
    }
}

/** Opaque where the distance to the edge is negative, with one soft pixel at the edge. */
private fun solid(distance: Float): Float = (0.5f - distance * 24f).coerceIn(0f, 1f)

private fun ring(r: Float, radius: Float, halfWidth: Float, softness: Float): Float =
    (1f - (abs(r - radius) - halfWidth).coerceAtLeast(0f) / softness).coerceIn(0f, 1f).pow(2)

private fun segment(x: Float, y: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
    val dx = bx - ax; val dy = by - ay
    val t = (((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy)).coerceIn(0f, 1f)
    return hypot(x - ax - dx * t, y - ay - dy * t)
}
