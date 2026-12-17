package io.bluebeaker.bettersplitstack.network;

import java.util.Objects;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.bluebeaker.bettersplitstack.ActionSplitStack;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SplitStackMessage implements IMessage {
    private int windowID = -1;
    private int slotID, count, size, itemID, damage, tagHash;

    public SplitStackMessage() {}

    public SplitStackMessage(int windowID, int slotID, int count, ItemStack source) {
        this.windowID = windowID;
        this.slotID = slotID;
        this.count = count;
        size = source.stackSize;
        itemID = Item.getIdFromItem(source.getItem());
        damage = source.getItemDamage();
        tagHash = sharedTagHash(source);
    }

    private static int sharedTagHash(ItemStack stack) {
        Item item = stack.getItem();
        return item.isDamageable() || item.getShareTag() ? Objects.hashCode(stack.stackTagCompound) : 0;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(windowID);
        buf.writeInt(slotID);
        buf.writeInt(count);
        buf.writeInt(size);
        buf.writeInt(itemID);
        buf.writeInt(damage);
        buf.writeInt(tagHash);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        if (buf.readableBytes() != 7 * Integer.BYTES) return;
        windowID = buf.readInt();
        slotID = buf.readInt();
        count = buf.readInt();
        size = buf.readInt();
        itemID = buf.readInt();
        damage = buf.readInt();
        tagHash = buf.readInt();
    }

    private boolean matches(ItemStack stack) {
        return stack != null && stack.getItem() != null && stack.stackSize == size
                && Item.getIdFromItem(stack.getItem()) == itemID && stack.getItemDamage() == damage
                && sharedTagHash(stack) == tagHash;
    }

    private boolean trySplit(EntityPlayerMP player, Container container) {
        if (!container.isPlayerNotUsingContainer(player) || !container.canInteractWith(player)) return false;
        Slot slot = ActionSplitStack.getSlot(container, slotID);
        if (slot == null || !matches(slot.getStack()) || !ActionSplitStack.apply(player, slot, count)) return false;

        ItemStack held = player.inventory.getItemStack();
        return held != null && held.stackSize == count;
    }

    public static class Handler implements IMessageHandler<SplitStackMessage, IMessage> {
        @Override
        public IMessage onMessage(SplitStackMessage message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            Container container = player.openContainer;
            if (container == null || !player.isEntityAlive() || container.windowId != message.windowID) return null;

            if (!message.trySplit(player, container)) {
                player.sendContainerToPlayer(player.openContainer);
                return null;
            }

            player.func_143004_u();
            // Like a confirmed window click, avoid echoing the predicted pickup over a subsequent placement.
            boolean previous = player.isChangingQuantityOnly;
            player.isChangingQuantityOnly = true;
            try {
                container.detectAndSendChanges();
            } finally {
                player.isChangingQuantityOnly = previous;
            }
            return null;
        }
    }
}
