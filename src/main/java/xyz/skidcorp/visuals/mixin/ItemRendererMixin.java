package xyz.skidcorp.visuals.mixin;

import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.skidcorp.visuals.feature.LowFire;

@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin {
    @Inject(method = "renderFireInFirstPerson", at = @At("HEAD"), cancellable = true)
    private void skidvisuals$hideFire(float partialTicks, CallbackInfo ci) {
        if (LowFire.INSTANCE.getHidden()) ci.cancel();
    }

    @ModifyArg(method = "renderFireInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V"), index = 1)
    private float skidvisuals$fireHeight(float y) {
        return y + LowFire.INSTANCE.getOffset();
    }

    @ModifyArg(method = "renderFireInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V", ordinal = 0), index = 3)
    private float skidvisuals$fireOpacity(float alpha) {
        return alpha * LowFire.INSTANCE.getOpacity();
    }
}
