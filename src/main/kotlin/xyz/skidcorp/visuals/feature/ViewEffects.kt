package xyz.skidcorp.visuals.feature

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.entity.EntityLivingBase
import org.lwjgl.opengl.GL11
import xyz.skidcorp.visuals.config.Compat
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.render.Draw
import xyz.skidcorp.visuals.util.Theme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object AspectRatio {
    private val PRESETS = floatArrayOf(0f, 4f / 3f, 5f / 4f, 16f / 10f, 16f / 9f, 21f / 9f)

    fun apply(aspect: Float): Float = when {
        !VisualsConfig.enabled || !VisualsConfig.aspect -> aspect
        VisualsConfig.aspectPreset == 0 -> aspect * VisualsConfig.aspectFactor
        else -> PRESETS[VisualsConfig.aspectPreset]
    }
}

object LowFire {
    private val active get() = VisualsConfig.enabled && VisualsConfig.fire
    val hidden: Boolean get() = active && VisualsConfig.fireHidden
    val offset: Float get() = if (active) -VisualsConfig.fireDrop else 0f
    val opacity: Float get() = if (active) VisualsConfig.fireOpacity / 100f else 1f
}

object Crosshair {
    val active: Boolean get() = VisualsConfig.enabled && VisualsConfig.crosshair && !Compat.crosshair

    fun draw() {
        val mc = Minecraft.getMinecraft()
        if (mc.gameSettings.thirdPersonView != 0 && !VisualsConfig.crossThird) return
        val screen = ScaledResolution(mc)
        val sinceHit = (System.nanoTime() - Targets.lastHitNanos) / 1e9f
        val kick = if (Targets.lastHitNanos == 0L || sinceHit > 0.3f) 0f else VisualsConfig.crossHit * (1f - sinceHit / 0.3f)
        val onTarget = VisualsConfig.crossTarget && mc.pointedEntity is EntityLivingBase && !mc.pointedEntity.isInvisible
        val color = if (onTarget) VisualsConfig.crossTargetColor.argb else Theme.color(VisualsConfig.crossTheme, VisualsConfig.crossColor, 0f)

        GlStateManager.pushMatrix()
        GlStateManager.translate(screen.scaledWidth / 2f, screen.scaledHeight / 2f, 0f)
        GlStateManager.disableTexture2D()
        GlStateManager.disableAlpha()
        GlStateManager.disableCull()
        GlStateManager.enableBlend()
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
        if (VisualsConfig.crossOutline) shape(kick, 0.5f, color ushr 24 shl 24)
        shape(kick, 0f, color)
        GlStateManager.enableCull()
        GlStateManager.enableAlpha()
        GlStateManager.enableTexture2D()
        GlStateManager.popMatrix()
        Draw.resetColor()
    }

    private fun shape(kick: Float, grow: Float, argb: Int) {
        val half = VisualsConfig.crossWidth / 2f
        val size = VisualsConfig.crossSize
        val style = VisualsConfig.crossStyle
        GlStateManager.color((argb shr 16 and 255) / 255f, (argb shr 8 and 255) / 255f, (argb and 255) / 255f, (argb ushr 24) / 255f)
        if (style == 1) {
            val inner = size + kick - half - grow
            val outer = size + kick + half + grow
            GL11.glBegin(GL11.GL_QUAD_STRIP)
            for (i in 0..48) {
                val angle = i / 48f * 2f * PI.toFloat()
                GL11.glVertex2f(cos(angle) * inner, sin(angle) * inner)
                GL11.glVertex2f(cos(angle) * outer, sin(angle) * outer)
            }
            GL11.glEnd()
            return
        }
        GL11.glBegin(GL11.GL_QUADS)
        if (style == 0 || style == 3) {
            val from = VisualsConfig.crossGap + kick - grow
            val to = VisualsConfig.crossGap + kick + size + grow
            rect(from, -half - grow, to, half + grow)
            rect(-to, -half - grow, -from, half + grow)
            rect(-half - grow, from, half + grow, to)
            rect(-half - grow, -to, half + grow, -from)
        }
        if (style >= 2) {
            val dot = (if (style == 2) size / 2f + kick / 2f else half) + grow
            rect(-dot, -dot, dot, dot)
        }
        GL11.glEnd()
    }

    private fun rect(left: Float, top: Float, right: Float, bottom: Float) {
        GL11.glVertex2f(left, bottom)
        GL11.glVertex2f(right, bottom)
        GL11.glVertex2f(right, top)
        GL11.glVertex2f(left, top)
    }
}
