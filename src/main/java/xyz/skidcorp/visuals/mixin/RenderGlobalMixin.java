package xyz.skidcorp.visuals.mixin;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.skidcorp.visuals.feature.BlockHighlight;

@Mixin(RenderGlobal.class)
abstract class RenderGlobalMixin {
    @Inject(method = "drawSelectionBox", at = @At("HEAD"), cancellable = true)
    private void skidvisuals$blockHighlight(EntityPlayer player, MovingObjectPosition hit, int execute, float partialTicks, CallbackInfo ci) {
        if (execute == 0 && BlockHighlight.INSTANCE.draw(player, hit, partialTicks)) ci.cancel();
    }
}
