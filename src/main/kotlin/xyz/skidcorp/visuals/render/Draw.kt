package xyz.skidcorp.visuals.render

import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.WorldRenderer
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.entity.Entity
import net.minecraft.util.AxisAlignedBB
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import java.util.EnumMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Drawing in the world. Positions are world coordinates and [frame] sets where the camera is. */
object Draw {
    private const val TAU = 2f * PI.toFloat()

    val buffer: WorldRenderer get() = Tessellator.getInstance().worldRenderer

    private val textures = EnumMap<Sprite, DynamicTexture>(Sprite::class.java)
    private val matrix = BufferUtils.createFloatBuffer(16)

    private var cameraX = 0.0
    private var cameraY = 0.0
    private var cameraZ = 0.0

    /** The screen's right and up directions in the world, for sprites that face the camera. */
    private val right = FloatArray(3)
    private val up = FloatArray(3)

    fun frame(view: Entity, partialTicks: Float) {
        cameraX = lerp(view.lastTickPosX, view.posX, partialTicks)
        cameraY = lerp(view.lastTickPosY, view.posY, partialTicks)
        cameraZ = lerp(view.lastTickPosZ, view.posZ, partialTicks)
        matrix.clear()
        GlStateManager.getFloat(GL11.GL_MODELVIEW_MATRIX, matrix)
        for (i in 0..2) {
            right[i] = matrix.get(i * 4)
            up[i] = matrix.get(i * 4 + 1)
        }
    }

    fun lerp(from: Double, to: Double, t: Float): Double = from + (to - from) * t

    fun begin(additive: Boolean = false) {
        GlStateManager.disableLighting()
        GlStateManager.disableAlpha()
        GlStateManager.disableCull()
        GlStateManager.enableBlend()
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, if (additive) GL11.GL_ONE else GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
        GlStateManager.depthMask(false)
        GlStateManager.shadeModel(GL11.GL_SMOOTH)
        GlStateManager.disableTexture2D()
    }

    /** Back to the state the world renderer leaves behind. */
    fun end() {
        GlStateManager.enableTexture2D()
        GlStateManager.shadeModel(GL11.GL_FLAT)
        GlStateManager.depthMask(true)
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
        GlStateManager.disableBlend()
        GlStateManager.enableCull()
        GlStateManager.enableAlpha()
        GL11.glLineWidth(1f)
        resetColor()
    }

    /** Vertex colors change the current color behind the state cache's back. */
    fun resetColor() {
        GlStateManager.resetColor()
        GlStateManager.color(1f, 1f, 1f, 1f)
    }

    private fun bind(sprite: Sprite) {
        val texture = textures.getOrPut(sprite) {
            DynamicTexture(sprite.size, sprite.size).also {
                sprite.pixels().copyInto(it.textureData)
                it.updateDynamicTexture()
                it.setBlurMipmap(true, false)
            }
        }
        GlStateManager.enableTexture2D()
        GlStateManager.bindTexture(texture.glTextureId)
        // Updating a dynamic texture resets its filter
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR)
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR)
    }

    inline fun colored(mode: Int, body: Draw.() -> Unit) {
        buffer.begin(mode, DefaultVertexFormats.POSITION_COLOR)
        body()
        Tessellator.getInstance().draw()
    }

    fun vertex(x: Double, y: Double, z: Double, argb: Int) {
        buffer.pos(x - cameraX, y - cameraY, z - cameraZ)
            .color(argb shr 16 and 255, argb shr 8 and 255, argb and 255, argb ushr 24).endVertex()
    }

    private fun vertex(x: Double, y: Double, z: Double, u: Double, v: Double, argb: Int) {
        buffer.pos(x - cameraX, y - cameraY, z - cameraZ).tex(u, v)
            .color(argb shr 16 and 255, argb shr 8 and 255, argb and 255, argb ushr 24).endVertex()
    }

    /** Draws all [billboard]s added in [body] with one texture. */
    fun sprites(sprite: Sprite, body: Draw.() -> Unit) {
        bind(sprite)
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR)
        body()
        Tessellator.getInstance().draw()
        GlStateManager.disableTexture2D()
    }

    fun billboard(x: Double, y: Double, z: Double, radius: Float, rotation: Float, argb: Int) {
        val c = cos(rotation) * radius
        val s = sin(rotation) * radius
        fun corner(a: Float, b: Float, u: Double, v: Double) = vertex(
            x + right[0] * a + up[0] * b, y + right[1] * a + up[1] * b, z + right[2] * a + up[2] * b, u, v, argb
        )
        corner(-c + s, -s - c, 0.0, 1.0)
        corner(c + s, s - c, 1.0, 1.0)
        corner(c - s, s + c, 1.0, 0.0)
        corner(-c - s, -s + c, 0.0, 0.0)
    }

    /** A round sprite whose [color] changes around it, lying [flat] on the ground or facing the camera. */
    fun disc(sprite: Sprite, x: Double, y: Double, z: Double, radius: Float, rotation: Float, flat: Boolean, color: (Float) -> Int) {
        bind(sprite)
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_TEX_COLOR)
        vertex(x, y, z, 0.5, 0.5, color(0f))
        val steps = 48
        for (i in 0..steps) {
            val turn = i.toFloat() / steps
            val u = 0.5 + 0.5 * cos(turn * TAU)
            val v = 0.5 + 0.5 * sin(turn * TAU)
            val a = cos(turn * TAU + rotation) * radius
            val b = sin(turn * TAU + rotation) * radius
            if (flat) vertex(x + a, y, z + b, u, v, color(turn))
            else vertex(x + right[0] * a + up[0] * b, y + right[1] * a + up[1] * b, z + right[2] * a + up[2] * b, u, v, color(turn))
        }
        Tessellator.getInstance().draw()
        GlStateManager.disableTexture2D()
    }

    fun boxOutline(box: AxisAlignedBB, width: Float, color: (Float) -> Int) {
        GL11.glLineWidth(width)
        colored(GL11.GL_LINES) {
            for (i in 0..3) {
                val (x, z, t) = corner(box, i)
                val (nextX, nextZ, nextT) = corner(box, (i + 1) % 4)
                vertex(x, box.minY, z, color(t)); vertex(nextX, box.minY, nextZ, color(nextT))
                vertex(x, box.maxY, z, color(t)); vertex(nextX, box.maxY, nextZ, color(nextT))
                vertex(x, box.minY, z, color(t)); vertex(x, box.maxY, z, color(t))
            }
        }
    }

    fun boxFill(box: AxisAlignedBB, color: (Float) -> Int) {
        colored(GL11.GL_QUADS) {
            for (y in doubleArrayOf(box.minY, box.maxY)) for (i in 0..3) {
                val (x, z, t) = corner(box, i)
                vertex(x, y, z, color(t))
            }
            for (i in 0..3) {
                val (x, z, t) = corner(box, i)
                val (nextX, nextZ, nextT) = corner(box, (i + 1) % 4)
                vertex(x, box.minY, z, color(t)); vertex(nextX, box.minY, nextZ, color(nextT))
                vertex(nextX, box.maxY, nextZ, color(nextT)); vertex(x, box.maxY, z, color(t))
            }
        }
    }

    private fun corner(box: AxisAlignedBB, i: Int): Triple<Double, Double, Float> = Triple(
        if (i == 0 || i == 3) box.minX else box.maxX,
        if (i < 2) box.minZ else box.maxZ,
        i / 4f
    )
}
