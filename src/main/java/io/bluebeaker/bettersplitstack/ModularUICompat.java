package io.bluebeaker.bettersplitstack;

import com.cleanroommc.modularui.api.event.MouseInputEvent;
import com.cleanroommc.modularui.screen.ModularContainer;
import com.cleanroommc.modularui.screen.RichTooltipEvent;
import com.cleanroommc.modularui.widgets.slot.ModularCraftingSlot;
import com.cleanroommc.modularui.widgets.slot.ModularSlot;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

public final class ModularUICompat {
    static boolean isModularSlot(Slot slot) {
        return slot instanceof ModularSlot;
    }

    static boolean isUnavailable(Slot slot) {
        if (!(slot instanceof ModularSlot)) return false;
        ModularSlot modular = (ModularSlot) slot;
        return modular instanceof ModularCraftingSlot || !modular.isInitialized()
                || modular.isPhantom() || !modular.func_111238_b();
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onTooltip(RichTooltipEvent.Pre event) {
        if (SplitManagerClient.isSplitting(Minecraft.getMinecraft().currentScreen)) event.setCanceled(true);
    }

    // MUI2 dispatches widget clicks before GuiScreen.handleMouseInput.
    @SideOnly(Side.CLIENT)
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouse(MouseInputEvent.Pre event) {
        if (!(event.gui instanceof GuiContainer)) return;
        Container container = ((GuiContainer) event.gui).inventorySlots;
        if (container instanceof ModularContainer && !((ModularContainer) container).isClientOnly()
                && SplitManagerClient.handleMouse(event.gui)) event.setCanceled(true);
    }
}
