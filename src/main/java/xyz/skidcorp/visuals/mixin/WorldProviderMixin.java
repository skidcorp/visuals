package xyz.skidcorp.visuals.mixin;

import net.minecraft.world.WorldProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import xyz.skidcorp.visuals.feature.WorldTweaks;

@Mixin(WorldProvider.class)
abstract class WorldProviderMixin {
    /** Moves only the sky. The world's own time, which game logic and other mods read, stays as the server sent it. */
    @ModifyVariable(method = "calculateCelestialAngle", at = @At("HEAD"), argsOnly = true)
    private long skidvisuals$skyTime(long worldTime) {
        return WorldTweaks.INSTANCE.skyTime(worldTime);
    }
}
