package xyz.skidcorp.visuals.render

import net.minecraft.client.Minecraft
import net.minecraft.world.World
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.feature.*

/** Something drawn in the world after everything else, but before the hand. */
interface WorldEffect {
    val active: Boolean
    fun tick() {}
    fun render(partialTicks: Float)

    /** Forgets everything. Called when the effect is turned off and when the world changes. */
    fun clear() {}
}

object WorldEffects {
    private val effects = listOf(Hitboxes, JumpCircles, Trails, ConeHat, TargetEffect, AmbientParticles, HitParticles, HitBubbles, KillEffect)
    private var world: World? = null

    fun tick() {
        val mc = Minecraft.getMinecraft()
        if (mc.theWorld !== world) {
            world = mc.theWorld
            Targets.clear()
            effects.forEach(WorldEffect::clear)
        }
        if (mc.theWorld == null || mc.thePlayer == null || mc.isGamePaused) return
        Targets.tick()
        for (effect in effects) if (VisualsConfig.enabled && effect.active) effect.tick() else effect.clear()
    }

    fun render(partialTicks: Float) {
        val mc = Minecraft.getMinecraft()
        val view = mc.renderViewEntity ?: return
        if (!VisualsConfig.enabled || mc.theWorld !== world) return
        val visible = effects.filter(WorldEffect::active)
        if (visible.isEmpty()) return
        Draw.frame(view, partialTicks)
        for (effect in visible) {
            Draw.begin()
            effect.render(partialTicks)
            Draw.end()
        }
    }
}
