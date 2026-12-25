package xyz.skidcorp.visuals.feature

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.effect.EntityLightningBolt
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.BlockPos
import net.minecraft.util.Vec3
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.render.Draw
import xyz.skidcorp.visuals.render.Sprite
import xyz.skidcorp.visuals.render.WorldEffect
import xyz.skidcorp.visuals.util.Colors
import xyz.skidcorp.visuals.util.Easing
import xyz.skidcorp.visuals.util.Theme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/** Where the player's crosshair meets the entity, or its middle when it doesn't. */
private fun hitPoint(entity: EntityLivingBase): Vec3 {
    val over = Minecraft.getMinecraft().objectMouseOver
    if (over != null && over.entityHit === entity && over.hitVec != null) return over.hitVec
    return Vec3(entity.posX, entity.posY + entity.height * 0.6, entity.posZ)
}

object HitParticles : WorldEffect {
    private class Number(val x: Double, val y: Double, val z: Double, val text: String, val color: Int) { var age = 0 }

    private const val NUMBER_TICKS = 24

    private val particles = Particles()
    private val numbers = ArrayList<Number>()

    override val active: Boolean get() = VisualsConfig.hitParticles

    fun onHit(entity: EntityLivingBase, critical: Boolean) {
        if (!VisualsConfig.enabled || !active || VisualsConfig.hitCrits && !critical) return
        val at = hitPoint(entity)
        particles.burst(at.xCoord, at.yCoord, at.zCoord, VisualsConfig.hitAmount, VisualsConfig.hitSpeed, VisualsConfig.hitShapes, VisualsConfig.hitSize, VisualsConfig.hitLife)
    }

    fun onHealthChange(entity: EntityLivingBase, change: Float) {
        if (!VisualsConfig.enabled || !active || !VisualsConfig.hitNumbers || abs(change) < 0.05f || entity.isInvisible) return
        val text = (if (change > 0) "+" else "-") + (abs(change) * 10).roundToInt() / 10f
        numbers += Number(
            entity.posX + Random.nextDouble(-0.3, 0.3), entity.posY + entity.height + 0.35, entity.posZ + Random.nextDouble(-0.3, 0.3),
            text, if (change > 0) 0xFF55FF7F.toInt() else 0xFFFF5555.toInt()
        )
    }

    override fun tick() {
        particles.tick(VisualsConfig.hitMotion)
        numbers.removeIf { ++it.age >= NUMBER_TICKS }
    }

    override fun render(partialTicks: Float) {
        particles.render(partialTicks, VisualsConfig.hitLink) { Theme.color(VisualsConfig.hitTheme, VisualsConfig.hitColor, it) }
        if (numbers.isEmpty()) return
        val mc = Minecraft.getMinecraft()
        val font = mc.fontRendererObj
        val view = mc.renderViewEntity
        GlStateManager.enableTexture2D()
        for (number in numbers) {
            val age = number.age + partialTicks
            val alpha = Easing.envelope(age, 3f, NUMBER_TICKS - 11f, 8f)
            // The font renderer draws nearly transparent text as opaque
            if (alpha < 0.05f) continue
            GlStateManager.pushMatrix()
            GlStateManager.translate(
                number.x - Draw.lerp(view.lastTickPosX, view.posX, partialTicks),
                number.y + age * 0.025 - Draw.lerp(view.lastTickPosY, view.posY, partialTicks),
                number.z - Draw.lerp(view.lastTickPosZ, view.posZ, partialTicks)
            )
            GlStateManager.rotate(-mc.renderManager.playerViewY, 0f, 1f, 0f)
            GlStateManager.rotate(mc.renderManager.playerViewX * if (mc.gameSettings.thirdPersonView == 2) -1 else 1, 1f, 0f, 0f)
            GlStateManager.scale(-0.025f, -0.025f, 0.025f)
            font.drawString(number.text, -font.getStringWidth(number.text) / 2, 0, Colors.fade(number.color, alpha))
            GlStateManager.popMatrix()
        }
    }

    override fun clear() {
        particles.list.clear()
        numbers.clear()
    }
}

object HitBubbles : WorldEffect {
    private class Bubble(val at: Vec3) { var age = 0; val turn = Random.nextFloat() * 6.28f }

    private val bubbles = ArrayList<Bubble>()

    override val active: Boolean get() = VisualsConfig.bubbles

    fun onHit(entity: EntityLivingBase, critical: Boolean) {
        if (!VisualsConfig.enabled || !active || VisualsConfig.bubbleCrits && !critical) return
        bubbles += Bubble(hitPoint(entity))
    }

    override fun tick() {
        bubbles.removeIf { ++it.age >= VisualsConfig.bubbleTime * 20 }
    }

    override fun render(partialTicks: Float) {
        for (bubble in bubbles) {
            val progress = (bubble.age + partialTicks) / (VisualsConfig.bubbleTime * 20)
            val alpha = Easing.envelope(progress, 0.15f, 0.25f, 0.6f)
            Draw.disc(
                Sprite.RINGS[VisualsConfig.bubbleStyle], bubble.at.xCoord, bubble.at.yCoord, bubble.at.zCoord,
                VisualsConfig.bubbleSize * Easing.apply(0, progress), bubble.turn + progress, false
            ) { Colors.fade(Theme.color(VisualsConfig.bubbleTheme, VisualsConfig.bubbleColor, it), alpha) }
        }
    }

    override fun clear() = bubbles.clear()
}

object KillEffect : WorldEffect {
    private val particles = Particles()

    override val active: Boolean get() = VisualsConfig.kill

    fun onKill(entity: EntityLivingBase) {
        val isPlayer = entity is EntityPlayer
        if (!VisualsConfig.enabled || !active || VisualsConfig.killWho == 0 && !isPlayer || VisualsConfig.killWho == 1 && isPlayer) return
        if (VisualsConfig.killStyle != 1) particles.burst(
            entity.posX, entity.posY + entity.height / 2, entity.posZ,
            VisualsConfig.killAmount, 1.4f, VisualsConfig.killShapes, VisualsConfig.killSize, VisualsConfig.killLife
        )
        // Only exists on this client: no fire, no damage, no sound
        if (VisualsConfig.killStyle != 0) entity.worldObj.addWeatherEffect(EntityLightningBolt(entity.worldObj, entity.posX, entity.posY, entity.posZ))
    }

    override fun tick() = particles.tick(VisualsConfig.killMotion)

    override fun render(partialTicks: Float) =
        particles.render(partialTicks, 0f) { Theme.color(VisualsConfig.killTheme, VisualsConfig.killColor, it) }

    override fun clear() = particles.list.clear()
}

object AmbientParticles : WorldEffect {
    private val particles = Particles()

    override val active: Boolean get() = VisualsConfig.ambient

    override fun tick() {
        val mc = Minecraft.getMinecraft()
        val player = mc.thePlayer
        val radius = VisualsConfig.ambientRadius.toDouble()
        particles.list.removeIf { player.getDistanceSq(it.x, it.y, it.z) > radius * radius * 2.5 }
        val missing = VisualsConfig.ambientAmount - particles.list.size
        // Spread over about a second, so they don't all appear and vanish together
        repeat(minOf(missing, VisualsConfig.ambientAmount / 20 + 1)) {
            val x = player.posX + Random.nextDouble(-radius, radius)
            val y = player.posY + Random.nextDouble(-1.0, radius * 0.5)
            val z = player.posZ + Random.nextDouble(-radius, radius)
            if (mc.theWorld.isAirBlock(BlockPos(x, y, z))) particles.add(
                x, y, z, Random.nextDouble(-0.02, 0.02), Random.nextDouble(-0.01, 0.02), Random.nextDouble(-0.02, 0.02),
                VisualsConfig.ambientShapes, VisualsConfig.ambientSize, VisualsConfig.ambientLife
            )
        }
        particles.tick(VisualsConfig.ambientMotion)
    }

    override fun render(partialTicks: Float) =
        particles.render(partialTicks, VisualsConfig.ambientLink) { Theme.color(VisualsConfig.ambientTheme, VisualsConfig.ambientColor, it) }

    override fun clear() = particles.list.clear()
}
