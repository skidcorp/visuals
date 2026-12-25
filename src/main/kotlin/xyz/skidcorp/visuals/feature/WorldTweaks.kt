package xyz.skidcorp.visuals.feature

import net.minecraft.block.material.Material
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.ActiveRenderInfo
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.entity.EntityLivingBase
import net.minecraft.potion.Potion
import xyz.skidcorp.visuals.config.Compat
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.util.Colors
import xyz.skidcorp.visuals.util.Theme

object WorldTweaks {
    val fogColor: Int get() = VisualsConfig.fogColor.argb

    fun customFogColor(partialTicks: Float): Boolean =
        VisualsConfig.enabled && VisualsConfig.fog && VisualsConfig.fogColored && seesNormally(partialTicks)

    fun applyFogDistance(startCoords: Int, farPlane: Float, partialTicks: Float) {
        if (!VisualsConfig.enabled || !VisualsConfig.fog || !seesNormally(partialTicks)) return
        val end = VisualsConfig.fogDistance.coerceAtMost(farPlane)
        // -1 is the sky, which is fogged from the camera on
        GlStateManager.setFogStart(if (startCoords == -1) 0f else end * VisualsConfig.fogStart / 100f)
        GlStateManager.setFogEnd(end)
    }

    /** Water, lava and blindness limit what players can see, so their fog is left alone. */
    private fun seesNormally(partialTicks: Float): Boolean {
        val mc = Minecraft.getMinecraft()
        val view = mc.renderViewEntity ?: return false
        if (view is EntityLivingBase && view.isPotionActive(Potion.blindness)) return false
        val material = ActiveRenderInfo.getBlockAtEntityViewpoint(mc.theWorld, view, partialTicks).material
        return material !== Material.water && material !== Material.lava
    }

    /** Every entry is the color of one combination of sky and block light. */
    fun applyLight(colors: IntArray) {
        if (!VisualsConfig.enabled || !VisualsConfig.bright && !VisualsConfig.light) return
        val level = if (VisualsConfig.bright) VisualsConfig.brightLevel / 100f else 0f
        val tint = if (VisualsConfig.light) VisualsConfig.lightColor.argb else -1
        for (i in colors.indices) colors[i] = Colors.multiply(Colors.mix(colors[i], -1, level), tint)
    }

    fun skyTime(worldTime: Long): Long {
        // A singleplayer server asks the same class how dark it is, to decide about mobs and sleeping
        if (!VisualsConfig.enabled || !VisualsConfig.time || Compat.time || !Minecraft.getMinecraft().isCallingFromMinecraftThread) return worldTime
        val hour = VisualsConfig.timeHour + Theme.seconds * VisualsConfig.timeCycle
        // The game's day starts at 6 in the morning
        return ((hour + 18f) * 1000f).toLong() % 24000L
    }
}
