package com.openkfc.okfreecam.mixin;

import com.openkfc.okfreecam.OKFreeCam;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.ViewFrustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {
    @Redirect(
            method = "setupTerrain",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ViewFrustum;updateChunkPositions(DD)V"
            )
    )
    private void preventRenderChunkPositionUpdates(ViewFrustum instance, double viewEntityX, double viewEntityZ) {
        if (OKFreeCam.isEnabled())
            return;
        instance.updateChunkPositions(viewEntityX, viewEntityZ);
    }
}
