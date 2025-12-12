package com.openkfc.okfreecam.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.MoverType;
import net.minecraft.stats.RecipeBook;
import net.minecraft.stats.StatisticsManager;
import net.minecraft.util.MovementInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class EntityPlayerCamera extends EntityPlayerSP {
    @Nullable private static EntityPlayerCamera camera;
    private static float forwardRamped;
    private static float strafeRamped;
    private static float verticalRamped;

    @Nullable public static EntityPlayerCamera getCamera() {
        return camera;
    }

    public static void createCamera() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        camera = new EntityPlayerCamera(mc, mc.world, player.connection, player.getStatFileWriter(), player.getRecipeBook());
    }

    public static void removeCamera() {
        camera = null;
    }

    public EntityPlayerCamera(Minecraft mc, World world, NetHandlerPlayClient netHandler, StatisticsManager stats, RecipeBook recipeBook) {
        super(mc, world, netHandler, stats, recipeBook);
        noClip = true;
        EntityPlayerSP player = mc.player;
        setLocationAndAngles(player.posX, player.posY, player.posZ, player.rotationYaw, player.rotationPitch);
        setRotations(rotationYaw, rotationPitch);
    }

    @Override public boolean isSpectator() {
        return true;
    }

    public static void movementTick() {
        if (camera == null)
            return;
        camera.updateLastTickPosition();
        MovementInput input = Minecraft.getMinecraft().player.movementInput;
        input.updatePlayerMoveState();
        float forward = 0, strafe = 0, vertical = 0;
        if (input.forwardKeyDown) forward++;
        if (input.backKeyDown) forward--;
        if (input.leftKeyDown) strafe++;
        if (input.rightKeyDown) strafe--;
        if (input.jump) vertical++;
        if (input.sneak) vertical--;
        float rampAmount = 0.15f;
        float speed = strafe * strafe + forward * forward;
        speed = forward != 0 && strafe != 0 ? (float) Math.sqrt(speed * 0.6f) : 1;
        forwardRamped = getRampedMotion(forwardRamped, forward, rampAmount) / speed;
        verticalRamped = getRampedMotion(verticalRamped, vertical, rampAmount);
        strafeRamped = getRampedMotion(strafeRamped, strafe, rampAmount) / speed;
        camera.handleMotion(Minecraft.getMinecraft().gameSettings.keyBindSprint.isKeyDown() ? forwardRamped * 2 : forwardRamped, verticalRamped, strafeRamped);
    }

    private void updateLastTickPosition() {
        lastTickPosX = posX;
        lastTickPosY = posY;
        lastTickPosZ = posZ;
    }

    private static float getRampedMotion(float current, float input, float rampAmount) {
        if (input != 0) {
            if (input < 0) rampAmount *= -1;
            if (input < 0 != current < 0) current = 0;
            current = MathHelper.clamp(current + rampAmount, -1, 1);
        } else {
            current *= 0.5f;
        }
        return current;
    }

    private void handleMotion(float forward, float vertical, float strafe) {
        double xFactor = Math.sin(this.rotationYaw * Math.PI / 180);
        double zFactor = Math.cos(this.rotationYaw * Math.PI / 180);
        double scale = getMoveSpeed();
        motionX = (strafe * zFactor - forward * xFactor) * scale;
        motionY = vertical * scale;
        motionZ = (forward * zFactor + strafe * xFactor) * scale;
        move(MoverType.SELF, motionX, motionY, motionZ);
        chunkCoordX = (int) Math.floor(posX) >> 4;
        chunkCoordY = (int) Math.floor(posY) >> 4;
        chunkCoordZ = (int) Math.floor(posZ) >> 4;
    }

    private static double getMoveSpeed() {
        return 0.07 * 6;
    }

    private void setRotations(float yaw, float pitch) {
        rotationYaw = yaw;
        rotationPitch = pitch;
        prevRotationYaw = rotationYaw;
        prevRotationPitch = rotationPitch;
        setRotationYawHead(rotationYaw);
        setRenderYawOffset(rotationYaw);
    }
}
