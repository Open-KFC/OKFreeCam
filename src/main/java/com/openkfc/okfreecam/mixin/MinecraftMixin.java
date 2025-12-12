package com.openkfc.okfreecam.mixin;

import com.openkfc.okfreecam.OKFreeCam;
import com.openkfc.okfreecam.util.EntityPlayerCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(
            method = "runTick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/Minecraft;world:Lnet/minecraft/client/multiplayer/WorldClient;",
                    ordinal = 0,
                    opcode = Opcodes.GETFIELD
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/Minecraft;runTickKeyboard()V"
                    )
            )
    )
    private void onRunTick(CallbackInfo ci) {
        EntityPlayerCamera.movementTick();
    }

    @Inject(
            method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
            at = @At("HEAD")
    )
    private void onLoadWorldPre(WorldClient worldClientIn, String loadingMessage, CallbackInfo ci) {
        OKFreeCam.onLoadWorldPre();
    }
}
