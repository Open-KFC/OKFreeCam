package com.openkfc.okfreecam.mixin;

import com.mojang.authlib.GameProfile;
import com.openkfc.okfreecam.OKFreeCam;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MovementInput;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMixin extends AbstractClientPlayer {
    @Unique private final MovementInput OKFreeCam$movementInput = new MovementInput();

    public EntityPlayerSPMixin(World worldIn, GameProfile playerProfile) { super(worldIn, playerProfile); }

    @Override
    public boolean isSpectator() {
        return super.isSpectator() || OKFreeCam.isFreeCameraSpectator();
    }

    @Redirect(
            method = {"onUpdate", "isSneaking", "updateEntityActionState", "onLivingUpdate", "updateRidden", "updateAutoJump"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;movementInput:Lnet/minecraft/util/MovementInput;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private MovementInput removeMovementInput(EntityPlayerSP instance) {
        if (OKFreeCam.isEnabled())
            return OKFreeCam$movementInput;
        return instance.movementInput;
    }
}
