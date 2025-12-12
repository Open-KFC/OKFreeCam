package com.openkfc.okfreecam.mixin;

import com.openkfc.okfreecam.OKFreeCam;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.debug.DebugRendererChunkBorder;
import net.minecraft.entity.Entity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DebugRendererChunkBorder.class)
public abstract class DebugRendererChunkBorderMixin {
    @Redirect(
            method = "render",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/entity/EntityPlayerSP;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private EntityPlayerSP useCameraEntity(Minecraft mc) {
        Entity entity;
        if (OKFreeCam.isEnabled() && (entity = mc.getRenderViewEntity()) instanceof EntityPlayerSP) {
            return (EntityPlayerSP) entity;
        }
        return mc.player;
    }
}
