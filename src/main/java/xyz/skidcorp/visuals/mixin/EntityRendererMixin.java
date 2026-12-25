package xyz.skidcorp.visuals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.skidcorp.visuals.feature.AspectRatio;
import xyz.skidcorp.visuals.feature.HandShader;
import xyz.skidcorp.visuals.feature.WorldTweaks;
import xyz.skidcorp.visuals.render.WorldEffects;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
    @Shadow @Final private int[] lightmapColors;
    @Shadow private float fogColorRed;
    @Shadow private float fogColorGreen;
    @Shadow private float fogColorBlue;
    @Shadow private float farPlaneDistance;
    @Shadow private boolean cloudFog;

    /** Everything in the world is drawn, the hand is not, and the GL state is back at its defaults. */
    @Inject(method = "renderWorldPass", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/EntityRenderer;renderHand:Z", opcode = Opcodes.GETFIELD))
    private void skidvisuals$renderEffects(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
        WorldEffects.INSTANCE.render(partialTicks);
    }

    @WrapOperation(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItemInFirstPerson(F)V"))
    private void skidvisuals$shadeHand(ItemRenderer renderer, float partialTicks, Operation<Void> original) {
        boolean shading = HandShader.INSTANCE.begin();
        try {
            original.call(renderer, partialTicks);
        } finally {
            if (shading) HandShader.INSTANCE.end();
        }
    }

    @ModifyArg(
        method = {"setupCameraTransform", "renderHand", "renderWorldPass", "renderCloudsCheck"},
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V", remap = false),
        index = 1
    )
    private float skidvisuals$aspectRatio(float aspect) {
        return AspectRatio.INSTANCE.apply(aspect);
    }

    @Inject(method = "updateLightmap", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;updateDynamicTexture()V"))
    private void skidvisuals$lightmap(float partialTicks, CallbackInfo ci) {
        WorldTweaks.INSTANCE.applyLight(lightmapColors);
    }

    @Inject(method = "updateFogColor", at = @At("RETURN"))
    private void skidvisuals$fogColor(float partialTicks, CallbackInfo ci) {
        if (cloudFog || !WorldTweaks.INSTANCE.customFogColor(partialTicks)) return;
        int color = WorldTweaks.INSTANCE.getFogColor();
        fogColorRed = (color >> 16 & 255) / 255f;
        fogColorGreen = (color >> 8 & 255) / 255f;
        fogColorBlue = (color & 255) / 255f;
        GlStateManager.clearColor(fogColorRed, fogColorGreen, fogColorBlue, 0f);
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void skidvisuals$fogDistance(int startCoords, float partialTicks, CallbackInfo ci) {
        if (!cloudFog) WorldTweaks.INSTANCE.applyFogDistance(startCoords, farPlaneDistance, partialTicks);
    }
}
