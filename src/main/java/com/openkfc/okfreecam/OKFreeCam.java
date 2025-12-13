package com.openkfc.okfreecam;

import com.openkfc.okfreecam.util.EntityPlayerCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Mod(
        modid = Tags.MOD_ID,
        name = Tags.MOD_NAME,
        version = Tags.VERSION,
        clientSideOnly = true,
        acceptableRemoteVersions = "*"
)
@Mod.EventBusSubscriber
public class OKFreeCam {
    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);
    private static boolean enabled = false;
    private static boolean freeCameraSpectator = false;
    public static KeyBinding toggleHotkey = new KeyBinding("Toggle free camera on/off", Keyboard.KEY_V, "key.categories.misc");

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        if (value == enabled)
            return;
        enabled = value;
        onEnabledChanged();
    }

    public static boolean isFreeCameraSpectator() {
        return freeCameraSpectator;
    }

    public static void setFreeCameraSpectator(boolean value) {
        freeCameraSpectator = value;
    }

    @Mod.EventHandler
    public static void onInit(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(toggleHotkey);
    }

    private static void onEnabledChanged() {
        if (isEnabled()) {
            EntityPlayerCamera.createCamera();
        } else {
            EntityPlayerCamera.removeCamera();
        }
    }

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.getEntity() == Minecraft.getMinecraft().player)
            setEnabled(false);
    }

    @SubscribeEvent
    public static void onKeyboardInput(InputEvent.KeyInputEvent event) {
        if (toggleHotkey.isKeyDown())
            setEnabled(!isEnabled());
    }

    @SubscribeEvent
    public static void onInputUpdate(InputUpdateEvent event) {
        EntityPlayerCamera.onInputUpdate();
    }
}
