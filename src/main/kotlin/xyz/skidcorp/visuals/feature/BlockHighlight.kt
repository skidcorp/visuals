package xyz.skidcorp.visuals.feature

import net.minecraft.block.material.Material
import net.minecraft.client.Minecraft
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.MovingObjectPosition
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.render.Draw
import xyz.skidcorp.visuals.util.Colors
import xyz.skidcorp.visuals.util.Theme
import kotlin.math.exp

object BlockHighlight {
    private var shown: AxisAlignedBB? = null
    private var drawnAt = 0L

    /** Returns false to leave the outline to the game. */
    fun draw(player: EntityPlayer, hit: MovingObjectPosition, partialTicks: Float): Boolean {
        if (!VisualsConfig.enabled || !VisualsConfig.block || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return false
        val world = Minecraft.getMinecraft().theWorld
        val block = world.getBlockState(hit.blockPos).block
        if (block.material === Material.air || !world.worldBorder.contains(hit.blockPos)) return true

        block.setBlockBoundsBasedOnState(world, hit.blockPos)
        val target = block.getSelectedBoundingBox(world, hit.blockPos).expand(0.003, 0.003, 0.003)
        val now = System.nanoTime()
        val seconds = (now - drawnAt) / 1e9
        drawnAt = now
        val from = shown
        // After looking away there is nothing to glide from
        val box = if (from == null || !VisualsConfig.blockSmooth || seconds > 0.25 || from.minX.minus(target.minX).let { it * it } > 64) target
        else (1 - exp(-seconds * 22)).let { t ->
            AxisAlignedBB(
                from.minX + (target.minX - from.minX) * t, from.minY + (target.minY - from.minY) * t, from.minZ + (target.minZ - from.minZ) * t,
                from.maxX + (target.maxX - from.maxX) * t, from.maxY + (target.maxY - from.maxY) * t, from.maxZ + (target.maxZ - from.maxZ) * t
            )
        }
        shown = box

        val color = { t: Float -> Theme.color(VisualsConfig.blockTheme, VisualsConfig.blockColor, t) }
        Draw.frame(player, partialTicks)
        Draw.begin()
        if (VisualsConfig.blockMode != 0) Draw.boxFill(box) { Colors.fade(color(it), VisualsConfig.blockFill / 100f) }
        if (VisualsConfig.blockMode != 1) Draw.boxOutline(box, VisualsConfig.blockWidth, color)
        Draw.end()
        // The game calls this with the alpha test off and turns it on again itself
        net.minecraft.client.renderer.GlStateManager.disableAlpha()
        return true
    }
}
