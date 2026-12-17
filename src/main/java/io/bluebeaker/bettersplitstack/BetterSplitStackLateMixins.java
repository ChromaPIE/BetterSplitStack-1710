package io.bluebeaker.bettersplitstack;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import cpw.mods.fml.relauncher.FMLLaunchHandler;

@LateMixin
public class BetterSplitStackLateMixins implements ILateMixinLoader {
    @Override
    public String getMixinConfig() {
        return "mixins.bettersplitstack.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        return FMLLaunchHandler.side().isClient() && loadedMods.contains("MouseTweaks")
                ? Collections.singletonList("MouseTweaksMixin")
                : Collections.emptyList();
    }
}
