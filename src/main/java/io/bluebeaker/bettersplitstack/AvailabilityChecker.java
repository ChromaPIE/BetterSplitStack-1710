package io.bluebeaker.bettersplitstack;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.network.NetworkManager;

public final class AvailabilityChecker {
    private static volatile NetworkManager registered;

    @SubscribeEvent
    public void onRegistration(FMLNetworkEvent.CustomPacketRegistrationEvent<?> event) {
        if (event.side == Side.CLIENT && event.registrations.contains(BetterSplitStackMod.MODID)) {
            registered = "REGISTER".equals(event.operation) ? event.manager : null;
        }
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        if (registered == event.manager) registered = null;
    }

    static boolean isAvailableAndEnabled(NetworkManager connection) {
        return BetterSplitStackConfig.enabled && (connection.isLocalChannel() || connection == registered);
    }
}
