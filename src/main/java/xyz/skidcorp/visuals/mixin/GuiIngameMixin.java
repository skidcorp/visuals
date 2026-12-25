package xyz.skidcorp.visuals.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.skidcorp.visuals.feature.Crosshair;

@Mixin(GuiIngame.class)
abstract class GuiIngameMixin {
    /** Draws ours where vanilla would draw its own, so whatever hides the vanilla crosshair hides this one too. */
    @ModifyExpressionValue(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiIngame;showCrosshair()Z"))
    private boolean skidvisuals$crosshair(boolean show) {
        if (!show || !Crosshair.INSTANCE.getActive()) return show;
        Crosshair.INSTANCE.draw();
        return false;
    }
}
