package xyz.skidcorp.visuals

import net.ornithemc.osl.entrypoints.api.ModInitializer
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.AttackEntityEvent
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.internal.legacy.command.ClientCommandRegistrationCallback
import org.polyfrost.oneconfig.api.commands.v1.CommandManager.literal
import org.polyfrost.oneconfig.utils.v1.dsl.openUI
import net.minecraft.entity.Entity
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.feature.TargetHud
import xyz.skidcorp.visuals.feature.Targets
import xyz.skidcorp.visuals.render.WorldEffects

class SkidVisuals : ModInitializer {
    companion object {
        const val ID = "skidvisuals"
        const val NAME = "Skid Visuals"
        const val ICON = "/assets/$ID/icon.png"
    }

    private var openConfig = false

    override fun init() {
        VisualsConfig.register()
        HudManager.register(TargetHud(), ID, ICON)

        EventManager.register(AttackEntityEvent::class.java) { event: AttackEntityEvent ->
            Targets.onAttack(event.getTarget<Entity>())
        }
        EventManager.register(TickEvent.End::class.java) { _: TickEvent.End ->
            WorldEffects.tick()
            // Opened a tick late, because the chat screen closes after the command has run
            if (openConfig) {
                openConfig = false
                VisualsConfig.openUI()
            }
        }
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(literal(ID).executes { openConfig = true; 1 })
        }
    }
}
