package io.bluebeaker.bettersplitstack;

import java.io.File;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import io.bluebeaker.bettersplitstack.mixin.AccessorGuiContainer;
import io.bluebeaker.bettersplitstack.network.SplitStackMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Mouse;

public final class SplitManagerClient {
    private static GuiSplitStack active;

    static void init(File config) {
        BetterSplitStackConfig.load(config);
        FMLCommonHandler.instance().bus().register(new AvailabilityChecker());
        MinecraftForge.EVENT_BUS.register(new SplitManagerClient());
        if (BetterSplitStackMod.modularUI) MinecraftForge.EVENT_BUS.register(new ModularUICompat());
    }

    public static boolean isSplitting(GuiScreen screen) {
        return active != null && active.getContainer() == screen;
    }

    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        active = null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void drawGUI(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!isSplitting(event.gui)) return;
        if (!Mouse.isButtonDown(1)) {
            active = null;
            return;
        }
        active.draw(event.mouseX, event.mouseY);
    }

    public static boolean handleMouse(GuiScreen screen) {
        if (Mouse.getEventButton() != 1) return isSplitting(screen);
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        if (!(screen instanceof GuiContainer) || screen != mc.currentScreen || player == null
                || mc.getNetHandler() == null
                || !AvailabilityChecker.isAvailableAndEnabled(mc.getNetHandler().getNetworkManager())) return false;

        GuiContainer gui = (GuiContainer) screen;
        int x = Mouse.getEventX() * gui.width / mc.displayWidth;
        int y = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;
        if (!Mouse.getEventButtonState()) {
            if (!isSplitting(screen)) return false;
            GuiSplitStack selection = active;
            active = null;
            selection.updateCount(x, y);
            release(mc, selection);
            return true;
        }

        AccessorGuiContainer access = (AccessorGuiContainer) gui;
        if (GuiScreen.isShiftKeyDown() || mc.gameSettings.touchscreen || player.openContainer != gui.inventorySlots
                || access.bss$isDragSplitting() || access.bss$getDraggedStack() != null) return false;

        // Both vanilla and MUI2 publish their topmost visible slot here.
        Slot slot = access.bss$getHoveredSlot();
        if (gui instanceof GuiContainerCreative) slot = creativeSlot(player, slot);
        else if (slot != null && ActionSplitStack.getSlot(gui.inventorySlots, slot.slotNumber) != slot) return false;

        if (!ActionSplitStack.canSplit(player, slot)) return false;
        if (MinecraftForge.EVENT_BUS.post(new ClientSplitSlotEvent.OpenGui(gui, slot))) return false;
        active = new GuiSplitStack(x, y - 8, gui, slot);
        return true;
    }

    private static Slot creativeSlot(EntityPlayer player, Slot hovered) {
        if (hovered == null || hovered.inventory != player.inventory) return null;
        // The inventory tab wraps slots, while other tabs expose the hotbar directly.
        for (Object entry : player.inventoryContainer.inventorySlots) {
            Slot slot = (Slot) entry;
            if (hovered.isSlotInInventory(slot.inventory, slot.getSlotIndex())) return slot;
        }
        return null;
    }

    private static void release(Minecraft mc, GuiSplitStack selection) {
        GuiContainer gui = selection.getContainer();
        EntityPlayer player = mc.thePlayer;
        Slot slot = selection.getSlot();
        boolean creative = gui instanceof GuiContainerCreative;
        Container container = creative ? player.inventoryContainer : gui.inventorySlots;
        if (player.openContainer != gui.inventorySlots || ActionSplitStack.getSlot(container, slot.slotNumber) != slot
                || !selection.isCurrent()) return;

        ClientSplitSlotEvent.Split event = new ClientSplitSlotEvent.Split(gui, slot, selection, slot.slotNumber);
        event.syncToServer = !creative;
        if (MinecraftForge.EVENT_BUS.post(event)) return;

        int count = selection.getCount();
        Slot target = ActionSplitStack.getSlot(container, event.slotID);
        if (count <= 0 || !ActionSplitStack.canSplit(player, target)) return;
        if (creative || !event.syncToServer) {
            if (ActionSplitStack.apply(player, target, count) && creative) container.detectAndSendChanges();
            return;
        }
        if (target == slot && (count == selection.getTotalCount() || count == selection.half())) {
            int button = count == selection.getTotalCount() ? 0 : 1;
            mc.playerController.windowClick(container.windowId, event.slotID, button, 0, player);
            return;
        }

        SplitStackMessage request = new SplitStackMessage(container.windowId, event.slotID, count, target.getStack());
        if (ActionSplitStack.apply(player, target, count)) BetterSplitStackMod.NETWORK.sendToServer(request);
    }
}
