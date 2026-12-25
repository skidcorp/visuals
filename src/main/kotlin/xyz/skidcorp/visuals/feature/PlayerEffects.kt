package xyz.skidcorp.visuals.feature

import net.minecraft.client.Minecraft
import net.minecraft.client.entity.AbstractClientPlayer
import net.minecraft.entity.player.EntityPlayer
import org.lwjgl.opengl.GL11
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

/** The players an effect applies to. Invisible and spectating players never get one, it would give them away. */
private fun players(everyone: Boolean): List<EntityPlayer> {
    val mc = Minecraft.getMinecraft()
    val all = if (everyone) mc.theWorld.playerEntities else listOf<EntityPlayer>(mc.thePlayer)
    return all.filter { it.isEntityAlive && !it.isInvisible && !(it is AbstractClientPlayer && it.isSpectator) }
}

object JumpCircles : WorldEffect {
    private class Circle(val x: Double, val y: Double, val z: Double) { var age = 0 }

    private val circles = ArrayList<Circle>()
    private var grounded = emptySet<Int>()

    override val active: Boolean get() = VisualsConfig.jumpCircles

    override fun tick() {
        val mc = Minecraft.getMinecraft()
        val everyone = players(VisualsConfig.jumpWho == 1)
        for (player in everyone) {
            // Only leaving the ground upwards is a jump, walking off an edge isn't
            if (player.onGround || player.entityId !in grounded || player.posY - player.prevPosY < 0.2) continue
            if (player === mc.thePlayer && !mc.thePlayer.movementInput.jump) continue
            circles += Circle(player.prevPosX, player.prevPosY + 0.02, player.prevPosZ)
        }
        grounded = everyone.filter { it.onGround }.mapTo(HashSet()) { it.entityId }
        val life = (VisualsConfig.jumpIn + VisualsConfig.jumpHold + VisualsConfig.jumpOut) * 20
        circles.removeIf { ++it.age >= life }
    }

    override fun render(partialTicks: Float) {
        for (circle in circles) {
            val age = (circle.age + partialTicks) / 20f
            val alpha = Easing.envelope(age, VisualsConfig.jumpIn, VisualsConfig.jumpHold, VisualsConfig.jumpOut)
            Draw.disc(
                Sprite.RINGS[VisualsConfig.jumpStyle], circle.x, circle.y, circle.z,
                VisualsConfig.jumpSize * Easing.apply(VisualsConfig.jumpEasing, age / VisualsConfig.jumpIn), age * VisualsConfig.jumpSpin, true
            ) { Colors.fade(Theme.color(VisualsConfig.jumpTheme, VisualsConfig.jumpColor, it), alpha) }
        }
    }

    override fun clear() {
        circles.clear()
        grounded = emptySet()
    }
}

object Trails : WorldEffect {
    private class Point(val x: Double, val y: Double, val z: Double, val time: Long)

    private const val STEP = 0.05
    private const val TELEPORT = 8.0

    private val trails = HashMap<Int, ArrayDeque<Point>>()

    override val active: Boolean get() = VisualsConfig.trails

    override fun tick() {
        val present = players(VisualsConfig.trailWho == 1).mapTo(HashSet()) { it.entityId }
        trails.keys.retainAll(present)
    }

    override fun render(partialTicks: Float) {
        val mc = Minecraft.getMinecraft()
        val now = System.nanoTime()
        val life = (VisualsConfig.trailTime * 1e9f).toLong()
        for (player in players(VisualsConfig.trailWho == 1)) {
            val points = trails.getOrPut(player.entityId) { ArrayDeque() }
            val x = Draw.lerp(player.lastTickPosX, player.posX, partialTicks)
            val y = Draw.lerp(player.lastTickPosY, player.posY, partialTicks)
            val z = Draw.lerp(player.lastTickPosZ, player.posZ, partialTicks)
            val moved = points.lastOrNull()?.let { (it.x - x) * (it.x - x) + (it.y - y) * (it.y - y) + (it.z - z) * (it.z - z) }
            if (moved != null && moved > TELEPORT * TELEPORT) points.clear()
            if (moved == null || moved > STEP * STEP) points.addLast(Point(x, y, z, now))
            while (points.isNotEmpty() && now - points.first().time > life) points.removeFirst()

            if (player === mc.renderViewEntity && mc.gameSettings.thirdPersonView == 0 && VisualsConfig.trailThirdPerson) continue
            if (points.size < 2) continue
            val height = player.height * VisualsConfig.trailHeight / 100.0
            val opacity = VisualsConfig.trailOpacity / 100f
            Draw.colored(GL11.GL_QUAD_STRIP) {
                for (point in points) {
                    val left = 1f - (now - point.time).toFloat() / life
                    val color = Colors.fade(Theme.color(VisualsConfig.trailTheme, VisualsConfig.trailColor, left), left * opacity)
                    vertex(point.x, point.y, point.z, if (VisualsConfig.trailStyle == 2) Colors.fade(color, 0f) else color)
                    vertex(point.x, point.y + height, point.z, if (VisualsConfig.trailStyle == 1) Colors.fade(color, 0f) else color)
                }
            }
        }
    }

    override fun clear() = trails.clear()
}

object ConeHat : WorldEffect {
    private const val STEPS = 48

    /** Of the player model: where the head turns, and from there to its top. */
    private const val NECK = 1.41
    private const val HEAD = 0.47

    override val active: Boolean get() = VisualsConfig.hat

    override fun render(partialTicks: Float) {
        val mc = Minecraft.getMinecraft()
        for (player in players(VisualsConfig.hatWho == 1)) {
            if (player === mc.renderViewEntity && mc.gameSettings.thirdPersonView == 0 || player.isPlayerSleeping) continue
            draw(player, partialTicks)
        }
    }

    private fun draw(player: EntityPlayer, partialTicks: Float) {
        val pitch = Math.toRadians((player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks).toDouble())
        var turned = (player.rotationYawHead - player.prevRotationYawHead) % 360f
        if (turned > 180f) turned -= 360f else if (turned < -180f) turned += 360f
        val yaw = Math.toRadians((player.prevRotationYawHead + turned * partialTicks).toDouble())

        val x = Draw.lerp(player.lastTickPosX, player.posX, partialTicks)
        val y = Draw.lerp(player.lastTickPosY, player.posY, partialTicks) + NECK - if (player.isSneaking) 0.2 else 0.0
        val z = Draw.lerp(player.lastTickPosZ, player.posZ, partialTicks)
        val base = HEAD + if (player.getCurrentArmor(3) != null) 0.06 else 0.0

        /** [a] is to the side of the head, [b] above the neck and [c] in front of it. */
        fun Draw.point(a: Double, b: Double, c: Double, argb: Int) {
            val up = b * cos(pitch) - c * sin(pitch)
            val front = c * cos(pitch) + b * sin(pitch)
            vertex(x + a * cos(yaw) - front * sin(yaw), y + up, z + a * sin(yaw) + front * cos(yaw), argb)
        }

        fun color(turn: Float) = Theme.color(VisualsConfig.hatTheme, VisualsConfig.hatColor, turn + Theme.seconds * VisualsConfig.hatSpin)
        val radius = VisualsConfig.hatRadius.toDouble()
        fun Draw.brim(i: Int, opacity: Float) {
            val angle = 2 * PI * i / STEPS
            point(cos(angle) * radius, base, sin(angle) * radius, Colors.fade(color(i.toFloat() / STEPS), opacity))
        }

        val edge = VisualsConfig.hatEdge / 100f
        Draw.colored(GL11.GL_TRIANGLE_FAN) {
            point(0.0, base + VisualsConfig.hatHeight, 0.0, Colors.fade(color(0f), VisualsConfig.hatCenter / 100f))
            for (i in 0..STEPS) brim(i, edge)
        }
        GL11.glLineWidth(2f)
        Draw.colored(GL11.GL_LINE_STRIP) { for (i in 0..STEPS) brim(i, (edge * 2f).coerceAtMost(1f)) }
    }
}
