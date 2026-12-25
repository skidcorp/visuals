package xyz.skidcorp.visuals.feature

import net.minecraft.client.Minecraft
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import org.lwjgl.opengl.GL11
import xyz.skidcorp.visuals.config.Compat
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.render.Draw
import xyz.skidcorp.visuals.render.Sprite
import xyz.skidcorp.visuals.render.WorldEffect
import xyz.skidcorp.visuals.util.Colors
import xyz.skidcorp.visuals.util.Easing
import xyz.skidcorp.visuals.util.Theme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object Hitboxes : WorldEffect {
    override val active: Boolean get() = VisualsConfig.hitboxes && !Compat.hitboxes

    override fun render(partialTicks: Float) {
        val mc = Minecraft.getMinecraft()
        val color = { t: Float -> Theme.color(VisualsConfig.hitboxTheme, VisualsConfig.hitboxColor, t) }
        for (entity in mc.theWorld.loadedEntityList) {
            if (entity === mc.renderViewEntity || entity.isInvisible || !wanted(entity) || !entity.isInRangeToRender3d(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ)) continue
            val dx = Draw.lerp(entity.lastTickPosX, entity.posX, partialTicks) - entity.posX
            val dy = Draw.lerp(entity.lastTickPosY, entity.posY, partialTicks) - entity.posY
            val dz = Draw.lerp(entity.lastTickPosZ, entity.posZ, partialTicks) - entity.posZ
            val box = entity.entityBoundingBox.offset(dx, dy, dz)
            if (VisualsConfig.hitboxMode != 0) Draw.boxFill(box) { Colors.fade(color(it), 0.25f) }
            if (VisualsConfig.hitboxMode != 1) Draw.boxOutline(box, VisualsConfig.hitboxWidth, color)
            if (VisualsConfig.hitboxEyes && entity is EntityLivingBase) {
                val look = entity.getLook(partialTicks)
                val x = entity.posX + dx; val y = entity.posY + dy + entity.eyeHeight; val z = entity.posZ + dz
                GL11.glLineWidth(VisualsConfig.hitboxWidth)
                Draw.colored(GL11.GL_LINES) {
                    vertex(x, y, z, color(0f))
                    vertex(x + look.xCoord * 1.5, y + look.yCoord * 1.5, z + look.zCoord * 1.5, color(0.5f))
                }
            }
        }
    }

    private fun wanted(entity: Entity): Boolean = when (entity) {
        is EntityPlayer -> VisualsConfig.hitboxPlayers
        is EntityLivingBase -> VisualsConfig.hitboxMobs
        else -> VisualsConfig.hitboxOther
    }
}

object TargetEffect : WorldEffect {
    private const val TAU = 2 * PI

    override val active: Boolean get() = VisualsConfig.target

    override fun render(partialTicks: Float) {
        val entity = Targets.current ?: return
        if (entity.isInvisible) return
        val visible = Easing.envelope(Targets.age(partialTicks), 0f, VisualsConfig.targetTime - 0.3f, 0.3f)
        if (visible <= 0f) return
        val x = Draw.lerp(entity.lastTickPosX, entity.posX, partialTicks)
        val y = Draw.lerp(entity.lastTickPosY, entity.posY, partialTicks)
        val z = Draw.lerp(entity.lastTickPosZ, entity.posZ, partialTicks)
        val time = Theme.seconds * VisualsConfig.targetSpeed.toDouble()
        val color = { t: Float -> Colors.fade(Theme.color(VisualsConfig.targetTheme, VisualsConfig.targetColor, t), visible) }
        val radius = (entity.width * 0.5 + 0.3) * VisualsConfig.targetSize
        when (VisualsConfig.targetStyle) {
            0 -> sweep(x, y, z, entity.height.toDouble(), radius, time, color)
            1 -> ghosts(x, y, z, entity.height.toDouble(), radius, time, color)
            2 -> crystals(x, y, z, entity.height.toDouble(), radius, time, color)
            else -> Draw.disc(Sprite.MARKER, x, y + entity.height / 2, z, (radius * 1.3).toFloat(), sin(time * 1.5).toFloat() * 1.5f, false, color)
        }
    }

    /** A ring that travels up and down and drags a veil behind it. */
    private fun sweep(x: Double, y: Double, z: Double, height: Double, radius: Double, time: Double, color: (Float) -> Int) {
        val at = (0.5 - 0.5 * cos(time * 3)) * height
        val veil = -sin(time * 3) * 0.45
        Draw.colored(GL11.GL_QUAD_STRIP) {
            for (i in 0..48) {
                val turn = i / 48f
                val px = x + cos(turn * TAU) * radius; val pz = z + sin(turn * TAU) * radius
                vertex(px, y + at, pz, Colors.fade(color(turn), 0.6f))
                vertex(px, (y + at + veil).coerceIn(y, y + height), pz, Colors.fade(color(turn), 0f))
            }
        }
        GL11.glLineWidth(3f)
        Draw.colored(GL11.GL_LINE_STRIP) {
            for (i in 0..48) {
                val turn = i / 48f
                vertex(x + cos(turn * TAU) * radius, y + at, z + sin(turn * TAU) * radius, color(turn))
            }
        }
    }

    private fun ghosts(x: Double, y: Double, z: Double, height: Double, radius: Double, time: Double, color: (Float) -> Int) {
        val count = VisualsConfig.targetCount
        val tail = 28
        Draw.sprites(Sprite.GLOW) {
            for (ghost in 0 until count) for (i in tail downTo 0) {
                val t = time * 4 - i * 0.045
                val angle = t + TAU * ghost / count
                val left = 1f - i.toFloat() / (tail + 1)
                val dx: Double; val dy: Double; val dz: Double
                when (VisualsConfig.targetPath) {
                    0 -> { dx = cos(angle) * radius; dy = height * (0.5 + 0.25 * sin(angle * 1.5 + ghost)); dz = sin(angle) * radius }
                    1 -> { dx = cos(angle) * radius; dy = height * (0.5 - 0.5 * cos(t * 0.5)); dz = sin(angle) * radius }
                    else -> {
                        // Each ghost has its own tilted orbit around the middle
                        val tilt = PI * ghost / count + PI / 6
                        dx = cos(angle) * radius; dy = height / 2 + sin(angle) * sin(tilt) * height * 0.5; dz = sin(angle) * cos(tilt) * radius
                    }
                }
                billboard(x + dx, y + dy, z + dz, (0.08f + 0.2f * left) * VisualsConfig.targetSize, 0f, Colors.fade(color(ghost.toFloat() / count + i * 0.01f), left * 0.7f))
            }
        }
    }

    private fun crystals(x: Double, y: Double, z: Double, height: Double, radius: Double, time: Double, color: (Float) -> Int) {
        val count = VisualsConfig.targetCount
        val long = 0.2 * VisualsConfig.targetSize; val wide = 0.09 * VisualsConfig.targetSize
        Draw.colored(GL11.GL_TRIANGLES) {
            for (i in 0 until count) {
                val angle = time * 1.5 + TAU * i / count
                val cx = x + cos(angle) * (radius + 0.15); val cz = z + sin(angle) * (radius + 0.15)
                val cy = y + height / 2 + sin(time * 2 + i * 1.7) * height * 0.2
                val argb = color(i.toFloat() / count)
                for (side in 0..3) {
                    val a = time * 2 + side * PI / 2; val b = a + PI / 2
                    // Every side has its own brightness, so the shape reads as solid
                    val shade = Colors.mix(argb, argb and 0xFF000000.toInt() or 0xFFFFFF, side * 0.15f)
                    for (tip in doubleArrayOf(long, -long)) {
                        vertex(cx, cy + tip, cz, Colors.fade(shade, 0.9f))
                        vertex(cx + cos(a) * wide, cy, cz + sin(a) * wide, Colors.fade(shade, 0.55f))
                        vertex(cx + cos(b) * wide, cy, cz + sin(b) * wide, Colors.fade(shade, 0.55f))
                    }
                }
            }
        }
    }
}
