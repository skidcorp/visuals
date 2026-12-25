package xyz.skidcorp.visuals.smoke

import net.minecraft.client.Minecraft
import net.minecraft.client.settings.KeyBinding
import net.minecraft.entity.passive.EntityCow
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.ScreenShotHelper
import net.minecraft.world.WorldSettings
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import xyz.skidcorp.visuals.feature.TargetHud
import xyz.skidcorp.visuals.render.Sprite
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import net.minecraft.world.WorldType
import net.ornithemc.osl.entrypoints.api.ModInitializer
import org.apache.logging.log4j.LogManager
import org.lwjgl.opengl.GL11
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent
import org.polyfrost.oneconfig.utils.v1.dsl.openUI
import xyz.skidcorp.visuals.config.VisualsConfig as C

/** Loads a flat world, shows every effect once, takes screenshots and quits. */
class Smoke : ModInitializer {
    private val log = LogManager.getLogger("SMOKE")
    private val mc get() = Minecraft.getMinecraft()
    private var menuTicks = 0
    private var ticks = 0
    private var started = false
    private var errors = 0

    private fun say(command: String) = mc.thePlayer.sendChatMessage(command)
    private fun key(binding: KeyBinding, down: Boolean) = KeyBinding.setKeyBindState(binding.keyCode, down)
    private fun mob() = mc.theWorld.loadedEntityList.filterIsInstance<EntityCow>().firstOrNull { it.isEntityAlive }
    private fun hit() = mob()?.let { mc.playerController.attackEntity(mc.thePlayer, it) } ?: log.error("SMOKE no mob to hit")
    private fun shot(name: String) = log.info("SMOKE shot {} {}", name, ScreenShotHelper.saveScreenshot(mc.mcDataDir, "$name.png", mc.displayWidth, mc.displayHeight, mc.framebuffer).unformattedText)

    private val steps = sortedMapOf<Int, () -> Unit>(
        20 to {
            log.info("SMOKE loaded: killStyle={} killShapes={} timeHour={} enabled={}", C.killStyle, C.killShapes.toList(), C.timeHour, C.enabled)
            mc.gameSettings.chatVisibility = EntityPlayer.EnumChatVisibility.HIDDEN; mc.gameSettings.guiScale = 2
            C.enabled = true; C.shader = false; C.time = false; C.bright = false; C.light = false; C.crosshair = false; C.targetStyle = 0; C.jumpStyle = 3; C.hitboxEyes = true
            addHud(); say("/gamemode 1"); say("/time set 6000"); say("/gamerule doMobSpawning false"); say("/kill @e[type=!Player]")
            say("/give @p diamond_sword 1 0 {ench:[{id:16,lvl:1}]}")
            mc.thePlayer.rotationYaw = 0f; mc.thePlayer.rotationPitch = 12f
        },
        35 to { say("/summon Cow ~ ~ ~3.5 {NoAI:1,Attributes:[{Name:generic.maxHealth,Base:100}],HealF:100}") },
        45 to { shot("0-defaults") },
        50 to {
            mc.gameSettings.thirdPersonView = 1
            C.hat = true; C.trails = true; C.hitboxes = true; C.hitboxMobs = true; C.hitboxMode = 2; C.ambient = true; C.ambientLink = 3f
            C.jumpOut = 2f; C.hitNumbers = true
            key(mc.gameSettings.keyBindLeft, true)
        },
        60 to { key(mc.gameSettings.keyBindJump, true) },
        62 to { key(mc.gameSettings.keyBindJump, false) },
        68 to { hit() },
        73 to { shot("1-third-person"); key(mc.gameSettings.keyBindLeft, false) },
        80 to {
            mc.gameSettings.thirdPersonView = 0; mc.thePlayer.rotationPitch = 24f
            C.hat = false; C.trails = false; C.hitboxes = false; C.ambient = false
            C.targetStyle = 1; C.block = true; C.bubbles = true; C.bubbleTime = 2f; C.crosshair = true
            C.hitShapes = booleanArrayOf(true, true, true, true, true, true); C.hitAmount = 30
        },
        88 to { hit() },
        94 to { shot("2-ghosts-first-person") },
        100 to {
            C.targetStyle = 2; C.crossStyle = 1; C.block = false; C.bubbles = false
            C.shader = true; C.shaderFirst = 3; C.time = true; C.timeHour = 18f; C.fog = true; C.fogColored = true; C.fogDistance = 60f
        },
        106 to { hit(); mc.thePlayer.swingItem() },
        109 to { shot("3-crystals-shader-fog") },
        115 to { C.shader = false; C.time = true; C.timeHour = 0f; C.fog = false; C.bright = true; C.light = true; C.targetStyle = 3; C.aspect = true; C.killStyle = 2; C.killShapes = booleanArrayOf(false, true, false, true, false, true); say("/setblock ~ ~ ~ fire"); C.fire = true },
        125 to { hit() },
        128 to { shot("4-marker-light-fire") },
        132 to { say("/kill @e[type=Cow]") },
        137 to { shot("5-kill") },
    ).apply {
        // Every hand effect once, to see that all shader branches draw
        for (i in 0..8) put(140 + i * 3) { C.shader = true; C.fire = false; C.aspect = false; C.shaderFirst = i; C.shaderSecond = if (i == 0) 0 else i }
        for (i in 0..8) put(142 + i * 3) { shot("6-hand-$i") }
        put(170) { C.enabled = false; mc.thePlayer.rotationPitch = 5f }
        put(176) { shot("7-master-off") }
        put(180) { C.enabled = true; C.openUI() }
        put(200) { shot("8-config") }
        put(205) { log.info("SMOKE done, GL errors: {}", errors); mc.shutdown() }
    }

    /** What the HUD editor does when a HUD is dragged onto the screen. */
    private fun addHud() {
        // Saved by an earlier run
        if (HudManager.hasHudOfType(TargetHud::class.java)) return
        val hud = HudManager.getProvider(TargetHud::class.java)!!.make()
        hud.setAbsolutePosition(260f, 160f)
        HudManager.activeInstances.add(hud)
        hud.setup()
    }

    private fun spriteSheet() {
        val image = BufferedImage(Sprite.entries.size * 128, 128, BufferedImage.TYPE_INT_ARGB)
        for ((i, sprite) in Sprite.entries.withIndex()) image.setRGB(i * 128, 0, sprite.size, sprite.size, sprite.pixels(), 0, sprite.size)
        ImageIO.write(image, "png", File("sprites.png"))
    }

    override fun init() {
        spriteSheet()
        EventManager.register(TickEvent.End::class.java) { _: TickEvent.End -> tick() }
    }

    private fun tick() {
        generateSequence { GL11.glGetError().takeIf { it != 0 } }.take(10).forEach { errors++; log.error("SMOKE GL error {} at tick {}", it, ticks) }
        mc.gameSettings.pauseOnLostFocus = false
        if (mc.theWorld == null || mc.thePlayer == null) {
            if (!started && ++menuTicks > 40) {
                started = true
                mc.launchIntegratedServer("smoke-${System.currentTimeMillis()}", "smoke", WorldSettings(1L, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT).enableCommands())
            }
            return
        }
        steps[++ticks]?.invoke()
    }
}
