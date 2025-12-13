package com.openkfc.okfreecam.mixin;

import com.openkfc.okfreecam.OKFreeCam;
import com.openkfc.okfreecam.util.EntityPlayerCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Shadow @Final private Minecraft mc;
    @Nullable @Unique Entity OKFreeCam$renderViewEntityOriginal;

    @Inject(
            method = "getFOVModifier",
            at = @At("HEAD"),
            cancellable = true
    )
    private void forceFOV(float partialTicks, boolean useFOVSetting, CallbackInfoReturnable<Float> cir) {
        if (OKFreeCam.isEnabled())
            cir.setReturnValue(mc.gameSettings.fovSetting);
    }

    @Inject(
            method = "renderWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/EntityRenderer;getMouseOver(F)V",
                    shift = At.Shift.AFTER
            )
    )
    private void overrideRenderViewEntityPre(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (OKFreeCam.isEnabled()) {
            EntityPlayerCamera camera = EntityPlayerCamera.getCamera();
            if (camera != null) {
                OKFreeCam$renderViewEntityOriginal = mc.getRenderViewEntity();
                mc.setRenderViewEntity(camera);
            }
        }
    }

    @Inject(
            method = "renderWorld",
            at = @At("RETURN")
    )
    private void overrideRenderViewEntityPost(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (OKFreeCam.isEnabled() && OKFreeCam$renderViewEntityOriginal != null) {
            mc.setRenderViewEntity(OKFreeCam$renderViewEntityOriginal);
            OKFreeCam$renderViewEntityOriginal = null;
        }
    }

    @Inject(
            method = "renderHand",
            at = @At("HEAD"),
            cancellable = true
    )
    private void removeHandRendering(float partialTicks, int pass, CallbackInfo ci) {
        if (OKFreeCam.isEnabled())
            ci.cancel();
    }

    @Inject(
            method = "renderWorldPass",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderGlobal;setupTerrain(Lnet/minecraft/entity/Entity;DLnet/minecraft/client/renderer/culling/ICamera;IZ)V"
            )
    )
    private void preSetupTerrain(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
        OKFreeCam.setFreeCameraSpectator(true);
    }

    @Inject(
            method = "renderWorldPass",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderGlobal;setupTerrain(Lnet/minecraft/entity/Entity;DLnet/minecraft/client/renderer/culling/ICamera;IZ)V",
                    shift = At.Shift.AFTER
            )
    )
    private void postSetupTerrain(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
        OKFreeCam.setFreeCameraSpectator(false);
    }

    @Redirect(
            method = "updateCameraAndRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;turn(FF)V"
            )
    )
    private void redirectTurnInput(EntityPlayerSP instance, float yaw, float pitch) {
        if (OKFreeCam.isEnabled() && instance == Minecraft.getMinecraft().player) {
            EntityPlayerCamera camera = EntityPlayerCamera.getCamera();
            if (camera != null) camera.turn(yaw, pitch);
        } else {
            instance.turn(yaw, pitch);
        }
    }
}
