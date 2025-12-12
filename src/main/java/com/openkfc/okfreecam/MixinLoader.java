package com.openkfc.okfreecam;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.mixin.Mixins;

import javax.annotation.Nullable;
import java.util.Map;

public class MixinLoader implements IFMLLoadingPlugin {
    @Override public void injectData(Map<String, Object> data) {
        Mixins.addConfiguration("mixins.okfreecam.json");
    }

    @Override public String[] getASMTransformerClass() { return null; }

    @Override public String getModContainerClass() { return null; }

    @Nullable @Override public String getSetupClass() { return null; }

    @Override public String getAccessTransformerClass() { return null; }
}
