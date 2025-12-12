package com.openkfc.okfreecam.mixin;

import com.openkfc.okfreecam.OKFreeCam;
import com.openkfc.okfreecam.util.EntityPlayerCamera;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow public float rotationYaw;
    @Shadow public float rotationPitch;
    @Shadow public float prevRotationYaw;
    @Shadow public float prevRotationPitch;
    @Unique private float OKFreeCam$forcedYaw;
    @Unique private float OKFreeCam$forcedPitch;

    @Inject(
            method = "turn",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;prevRotationPitch:F",
                    opcode = Opcodes.GETFIELD,
                    ordinal = 0
            )
    )
    private void overrideYaw(float yaw, float pitch, CallbackInfo ci) {
        if (!((Entity) (Object) this instanceof EntityPlayerSP))
            return;
        if (OKFreeCam.isEnabled()) {
            rotationYaw = prevRotationYaw;
            rotationPitch = prevRotationPitch;
            OKFreeCam$updateCustomRotations(yaw, pitch);
            EntityPlayerCamera camera = EntityPlayerCamera.getCamera();
            if (camera != null)
                camera.setRotations(OKFreeCam$forcedYaw, OKFreeCam$forcedPitch);
        } else {
            OKFreeCam$forcedYaw = rotationYaw;
            OKFreeCam$forcedPitch = rotationPitch;
        }
    }

    @Unique
    private void OKFreeCam$updateCustomRotations(float yaw, float pitch) {
        OKFreeCam$forcedYaw += yaw * 0.15f;
        OKFreeCam$forcedPitch = MathHelper.clamp(OKFreeCam$forcedPitch - pitch * 0.15f, -90, 90);
    }
}
