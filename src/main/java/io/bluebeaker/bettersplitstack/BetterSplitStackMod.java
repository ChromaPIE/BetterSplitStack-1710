package io.bluebeaker.bettersplitstack;

import java.util.Map;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkCheckHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.versioning.DefaultArtifactVersion;
import cpw.mods.fml.common.versioning.VersionParser;
import cpw.mods.fml.common.versioning.VersionRange;
import cpw.mods.fml.relauncher.Side;
import io.bluebeaker.bettersplitstack.network.SplitStackMessage;

@Mod(modid = BetterSplitStackMod.MODID, name = "BetterSplitStack", version = Tags.VERSION,
        acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*")
public class BetterSplitStackMod {
    public static final String MODID = "bettersplitstack";
    private static final VersionRange COMPATIBLE = VersionParser.parseRange("[1.0,1.1)");
    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
    static boolean modularUI;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NETWORK.registerMessage(SplitStackMessage.Handler.class, SplitStackMessage.class, 1, Side.SERVER);
        modularUI = Loader.isModLoaded("modularui2");
        if (event.getSide().isClient()) {
            SplitManagerClient.init(event.getSuggestedConfigurationFile());
        }
    }

    @NetworkCheckHandler
    public boolean checkModLists(Map<String, String> modList, Side remoteSide) {
        String version = modList.get(MODID);
        return remoteSide == Side.SERVER || version == null || COMPATIBLE.containsVersion(new DefaultArtifactVersion(version));
    }
}
