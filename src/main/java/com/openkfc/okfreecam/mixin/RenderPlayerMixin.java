package com.openkfc.okfreecam.mixin;

import com.openkfc.okfreecam.OKFreeCam;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderPlayer.class)
public abstract class RenderPlayerMixin {
    @Redirect(
            method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/AbstractClientPlayer;isUser()Z"
            )
    )
    private boolean forceRenderEntity(AbstractClientPlayer entity) {
        if (OKFreeCam.isEnabled() && entity == Minecraft.getMinecraft().player)
            return false;
        return entity.isUser();
    }
}
