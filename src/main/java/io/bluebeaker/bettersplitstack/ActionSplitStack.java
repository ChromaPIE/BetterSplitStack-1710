package io.bluebeaker.bettersplitstack;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.inventory.SlotMerchantResult;
import net.minecraft.item.ItemStack;

public final class ActionSplitStack {
    public static Slot getSlot(Container container, int id) {
        if (id < 0 || id >= container.inventorySlots.size()) return null;
        Slot slot = container.getSlot(id);
        return slot != null && slot.slotNumber == id ? slot : null;
    }

    public static boolean canSplit(EntityPlayer player, Slot slot) {
        if (slot == null || player.inventory.getItemStack() != null) return false;
        // Recipe and trade outputs consume a complete recipe on pickup.
        if (slot instanceof SlotCrafting || slot instanceof SlotMerchantResult
                || slot.inventory instanceof InventoryCraftResult) return false;
        if (BetterSplitStackMod.modularUI && ModularUICompat.isUnavailable(slot)) return false;
        ItemStack stack = slot.getStack();
        return stack != null && stack.getItem() != null && stack.stackSize > 1
                && limit(slot, stack) > 1 && slot.canTakeStack(player);
    }

    static int limit(Slot slot, ItemStack stack) {
        if (BetterSplitStackMod.modularUI && ModularUICompat.isModularSlot(slot)) {
            // ModularContainer limits a single pickup even for bulk storage.
            return Math.min(stack.stackSize, stack.getMaxStackSize());
        }
        return stack.stackSize;
    }

    public static boolean apply(EntityPlayer player, Slot slot, int count) {
        if (count <= 0 || !canSplit(player, slot)) return false;
        ItemStack source = slot.getStack();
        if (count > limit(slot, source)) return false;

        int before = source.stackSize;
        ItemStack taken = slot.decrStackSize(count);
        if (taken == null || taken.stackSize <= 0) return false;

        ItemStack remaining = slot.getStack();
        // A virtual slot can return a copy without actually removing any items.
        int removed = before - (remaining == null ? 0 : Math.max(0, remaining.stackSize));
        if (removed <= 0 || remaining == taken) return false;
        taken.stackSize = Math.min(taken.stackSize, removed);
        player.inventory.setItemStack(taken);
        slot.onPickupFromSlot(player, taken);
        slot.onSlotChanged();
        return true;
    }
}
