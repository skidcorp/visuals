package xyz.skidcorp.visuals.feature

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import org.polyfrost.compose.composables.PolyCanvas
import org.polyfrost.compose.composables.PolyModifier
import org.polyfrost.compose.composables.size
import org.polyfrost.compose.mc.McFontQueue
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import net.minecraft.client.Minecraft
import net.minecraft.util.EnumChatFormatting
import xyz.skidcorp.visuals.SkidVisuals
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.util.Colors
import xyz.skidcorp.visuals.util.Theme
import kotlin.math.abs
import kotlin.math.roundToInt

/** Name, health and distance of what the player hit last. */
class TargetHud : Hud("${SkidVisuals.ID}_target.json", "Target HUD", Category.COMBAT) {
    @Slider(title = "Stay Time", description = "Seconds after your last hit.", min = 0.5f, max = 10f, step = 0.5f)
    var stayTime = 3f

    @Switch(title = "Show Distance", description = "How many blocks away the target is.")
    var showDistance = true

    @Switch(title = "Smooth Health Bar", description = "The bar slides to its new length.")
    var smoothBar = true

    private data class View(val name: String, val health: String, val detail: String, val bar: Float, val from: Int, val to: Int)

    private var view: MutableState<View?> = mutableStateOf(null)
    private var bar = 1f
    private var barOwner = 0

    init {
        padLeft = 6f; padRight = 6f; padTop = 5f; padBottom = 6f
        staticWidth = false
    }

    override val description: String = "Health and distance of the last thing you hit."

    override fun update(): Boolean {
        view.value = if (!isReal || HudManager.isEditing) sample() else read()
        return true
    }

    override fun updateFrequency(): Long = 16_000_000L

    override fun setup() {
        super.setup()
        update()
    }

    private fun sample() = View("Steve", "14.5", if (showDistance) "2.8m" else "", 0.725f, themed(0f), themed(0.5f))

    private fun themed(t: Float) = Theme.color(true, PolyColor.WHITE, t)

    private fun read(): View? {
        val player = Minecraft.getMinecraft().thePlayer ?: return null
        val target = Targets.current ?: return null
        if (!VisualsConfig.enabled || target.isInvisible || Targets.age(0f) > stayTime) return null
        val share = if (target.maxHealth > 0f) (target.health / target.maxHealth).coerceIn(0f, 1f) else 0f
        bar = if (!smoothBar || barOwner != target.entityId || abs(share - bar) < 0.003f) share else bar + (share - bar) * 0.2f
        barOwner = target.entityId
        return View(
            EnumChatFormatting.getTextWithoutFormattingCodes(target.displayName.formattedText).trim(),
            tenths(target.health), if (showDistance) tenths(player.getDistanceToEntity(target)) + "m" else "",
            bar, themed(0f), themed(0.5f)
        )
    }

    private fun tenths(value: Float) = ((value * 10).roundToInt() / 10f).toString()

    override fun hasBackground(): Boolean = view.value != null

    @Composable
    override fun Content() {
        val shown = view.value ?: return
        val scale = textScale
        val shadow = showShadow
        val line = 9f * scale
        val space = McFontQueue.measureTextWidth("  ", scale)
        val healthWidth = McFontQueue.measureTextWidth(shown.health, scale)
        val detailWidth = McFontQueue.measureTextWidth(shown.detail, scale)
        val inner = maxOf(McFontQueue.measureTextWidth(shown.name, scale), healthWidth + space + detailWidth, 90f * scale)
        val height = line * 2 + 2f * scale + 5f * scale

        PolyCanvas(modifier = hudBackground().size(padLeft + inner + padRight, padTop + height + padBottom)) { x, y, _, _ ->
            val left = x + padLeft
            val top = y + padTop
            mcText(shown.name, left, top, textColor, shadow, scale)
            mcText(shown.health, left, top + line + scale, shown.from, shadow, scale)
            if (shown.detail.isNotEmpty()) mcText(shown.detail, left + inner - detailWidth, top + line + scale, Colors.fade(textColor, 0.7f), shadow, scale)
            val barTop = top + line * 2 + 3f * scale
            val barHeight = 3f * scale
            rect(left, barTop, inner, barHeight, PolyColor(0x60000000), barHeight / 2)
            // Drawn in slices, each with its own color of the gradient
            val slices = 24
            val filled = inner * shown.bar
            for (i in 0 until slices) {
                val from = filled * i / slices
                rect(left + from, barTop, filled / slices + 0.2f, barHeight, PolyColor(Colors.mix(shown.from, shown.to, i / (slices - 1f))))
            }
        }
    }

    override fun minimumSize(): Pair<Float, Float> = (padLeft + padRight + 2f) to (padTop + padBottom + 2f)
    override fun defaultPosition(): Pair<Float, Float> = 5f to 100f
    override fun multipleInstancesAllowed(): Boolean = false
    override fun deletable(): Boolean = true

    override fun clone(): Hud = (super.clone() as TargetHud).also { it.view = mutableStateOf(view.value) }
}
