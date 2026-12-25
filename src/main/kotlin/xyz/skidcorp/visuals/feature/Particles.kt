package xyz.skidcorp.visuals.feature

import net.minecraft.client.Minecraft
import net.minecraft.util.BlockPos
import org.lwjgl.opengl.GL11
import xyz.skidcorp.visuals.render.Draw
import xyz.skidcorp.visuals.render.Sprite
import xyz.skidcorp.visuals.util.Colors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** One group of particles that move and look alike. */
class Particles {
    companion object {
        const val FALL = 0
        const val FLY = 1
        const val FLOAT = 2

        private const val LIMIT = 1000
        /** Lines are checked for every pair, so only this many particles take part. */
        private const val LINK_LIMIT = 200

        /** In the order of the Shapes option. The last shape, a cube, has no sprite. */
        private val SHAPES = arrayOf(Sprite.STAR, Sprite.HEART, Sprite.GLOW, Sprite.SNOWFLAKE, Sprite.SPARK, null)

        private val CUBE_EDGES = intArrayOf(0, 1, 1, 3, 3, 2, 2, 0, 4, 5, 5, 7, 7, 6, 6, 4, 0, 4, 1, 5, 2, 6, 3, 7)
    }

    class Particle(var x: Double, var y: Double, var z: Double, var mx: Double, var my: Double, var mz: Double, val shape: Int, val size: Float, val life: Int) {
        var lastX = x; var lastY = y; var lastZ = z
        var age = 0
        val tint = Random.nextFloat()
        val spin = (Random.nextFloat() - 0.5f) * 0.15f
        val phase = Random.nextFloat() * 6.28f
    }

    val list = ArrayList<Particle>()

    fun add(x: Double, y: Double, z: Double, mx: Double, my: Double, mz: Double, shapes: BooleanArray, size: Float, seconds: Float) {
        val enabled = shapes.indices.filter { shapes[it] && it < SHAPES.size }
        if (enabled.isEmpty() || list.size >= LIMIT) return
        val life = (seconds * 20 * (0.7f + Random.nextFloat() * 0.6f)).toInt().coerceAtLeast(2)
        list += Particle(x, y, z, mx, my, mz, enabled.random(), size * 0.13f * (0.7f + Random.nextFloat() * 0.6f), life)
    }

    /** [amount] particles flying apart from one point. */
    fun burst(x: Double, y: Double, z: Double, amount: Int, speed: Float, shapes: BooleanArray, size: Float, seconds: Float) {
        repeat(amount) {
            val up = Random.nextDouble(-0.4, 1.0)
            val turn = Random.nextDouble(6.2832)
            val flat = sqrt(1 - up * up)
            val force = speed * Random.nextDouble(0.06, 0.2)
            add(x, y, z, cos(turn) * flat * force, up * force, sin(turn) * flat * force, shapes, size, seconds)
        }
    }

    fun tick(motion: Int) {
        val iterator = list.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            if (++p.age >= p.life) { iterator.remove(); continue }
            p.lastX = p.x; p.lastY = p.y; p.lastZ = p.z
            when (motion) {
                FALL -> p.my -= 0.012
                FLY -> p.my += 0.002
                FLOAT -> {
                    val t = p.age * 0.06f + p.phase
                    p.mx += cos(t) * 0.0012; p.my += sin(t * 1.3f) * 0.0008; p.mz += sin(t) * 0.0012
                }
            }
            if (solid(p.x + p.mx, p.y, p.z)) p.mx *= -0.5
            if (solid(p.x, p.y, p.z + p.mz)) p.mz *= -0.5
            if (solid(p.x, p.y + p.my, p.z)) { p.my *= -0.45; p.mx *= 0.7; p.mz *= 0.7 }
            p.x += p.mx; p.y += p.my; p.z += p.mz
            val drag = if (motion == FALL) 0.98 else 0.95
            p.mx *= drag; p.my *= drag; p.mz *= drag
        }
    }

    private fun solid(x: Double, y: Double, z: Double): Boolean =
        Minecraft.getMinecraft().theWorld.getBlockState(BlockPos(x, y, z)).block.material.blocksMovement()

    fun render(partialTicks: Float, linkDistance: Float, color: (Float) -> Int) {
        if (list.isEmpty()) return
        for ((shape, sprite) in SHAPES.withIndex()) {
            val group = list.filter { it.shape == shape }
            if (group.isEmpty()) continue
            if (sprite == null) {
                GL11.glLineWidth(1.5f)
                Draw.colored(GL11.GL_LINES) { for (p in group) cube(p, partialTicks, color) }
            } else Draw.sprites(sprite) {
                for (p in group) billboard(
                    Draw.lerp(p.lastX, p.x, partialTicks), Draw.lerp(p.lastY, p.y, partialTicks), Draw.lerp(p.lastZ, p.z, partialTicks),
                    p.size * if (sprite == Sprite.GLOW) 1.6f else 1f, if (sprite == Sprite.GLOW) 0f else p.phase * 0.1f + p.spin * (p.age + partialTicks),
                    Colors.fade(color(p.tint), alpha(p, partialTicks))
                )
            }
        }
        if (linkDistance > 0f) links(partialTicks, linkDistance.toDouble(), color)
    }

    private fun alpha(p: Particle, partialTicks: Float): Float {
        val age = p.age + partialTicks
        return minOf(age / 4f, (p.life - age) / (p.life * 0.4f), 1f).coerceAtLeast(0f)
    }

    private fun cube(p: Particle, partialTicks: Float, color: (Float) -> Int) {
        val argb = Colors.fade(color(p.tint), alpha(p, partialTicks))
        val turn = p.phase + p.spin * (p.age + partialTicks)
        val c = cos(turn) * p.size; val s = sin(turn) * p.size
        val x = Draw.lerp(p.lastX, p.x, partialTicks); val y = Draw.lerp(p.lastY, p.y, partialTicks); val z = Draw.lerp(p.lastZ, p.z, partialTicks)
        for (i in CUBE_EDGES) {
            val a = if (i and 1 == 0) -1 else 1
            val b = if (i and 2 == 0) -1 else 1
            Draw.vertex(x + a * c - b * s, y + if (i and 4 == 0) -p.size else p.size, z + a * s + b * c, argb)
        }
    }

    private fun links(partialTicks: Float, distance: Double, color: (Float) -> Int) {
        GL11.glLineWidth(1f)
        val count = minOf(list.size, LINK_LIMIT)
        Draw.colored(GL11.GL_LINES) {
            for (i in 0 until count) for (j in i + 1 until count) {
                val a = list[i]; val b = list[j]
                val dx = a.x - b.x; val dy = a.y - b.y; val dz = a.z - b.z
                val apart = dx * dx + dy * dy + dz * dz
                if (apart >= distance * distance) continue
                val near = 0.6f * (1f - (sqrt(apart) / distance).toFloat())
                vertex(lerp(a.lastX, a.x, partialTicks), lerp(a.lastY, a.y, partialTicks), lerp(a.lastZ, a.z, partialTicks), Colors.fade(color(a.tint), near * alpha(a, partialTicks)))
                vertex(lerp(b.lastX, b.x, partialTicks), lerp(b.lastY, b.y, partialTicks), lerp(b.lastZ, b.z, partialTicks), Colors.fade(color(b.tint), near * alpha(b, partialTicks)))
            }
        }
    }
}
