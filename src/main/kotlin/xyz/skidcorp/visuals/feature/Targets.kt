package xyz.skidcorp.visuals.feature

import net.minecraft.client.Minecraft
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.potion.Potion

/** What the player has hit recently. Shared by everything that reacts to hits. */
object Targets {
    /** A death this long after the last hit still counts as ours. */
    private const val KILL_TICKS = 100

    private class Hit(val entity: EntityLivingBase, var tick: Int, var health: Float)

    private val hits = HashMap<Int, Hit>()
    private var ticks = 0

    var current: EntityLivingBase? = null
        private set
    private var lastHitTick = 0
    var lastHitNanos = 0L
        private set

    fun onAttack(entity: Entity?) {
        if (entity !is EntityLivingBase || !entity.isEntityAlive) return
        val critical = isCritical()
        current = entity
        lastHitTick = ticks
        lastHitNanos = System.nanoTime()
        val known = hits[entity.entityId]
        if (known != null && known.entity === entity) known.tick = ticks
        else hits[entity.entityId] = Hit(entity, ticks, entity.health)
        HitParticles.onHit(entity, critical)
        HitBubbles.onHit(entity, critical)
    }

    /** The same conditions the game uses for a critical hit. */
    private fun isCritical(): Boolean {
        val player = Minecraft.getMinecraft().thePlayer ?: return false
        return player.fallDistance > 0f && !player.onGround && !player.isOnLadder && !player.isInWater &&
            !player.isPotionActive(Potion.blindness) && player.ridingEntity == null
    }

    /** Seconds since [current] was last hit. */
    fun age(partialTicks: Float): Float = (ticks - lastHitTick + partialTicks) / 20f

    fun tick() {
        ticks++
        val iterator = hits.values.iterator()
        while (iterator.hasNext()) {
            val hit = iterator.next()
            val health = hit.entity.health
            if (health != hit.health) {
                HitParticles.onHealthChange(hit.entity, health - hit.health)
                hit.health = health
            }
            if (health <= 0f) KillEffect.onKill(hit.entity)
            if (health <= 0f || hit.entity.isDead || ticks - hit.tick > KILL_TICKS) iterator.remove()
        }
        if (current?.let { it.isDead || it.health <= 0f } == true) current = null
    }

    fun clear() {
        hits.clear()
        current = null
    }
}
