package io.bluebeaker.bettersplitstack;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public abstract class ClientSplitSlotEvent extends Event {
    public final GuiContainer container;
    public final Slot slot;
    public ClientSplitSlotEvent(GuiContainer container, Slot slot) {
        this.container = container;
        this.slot = slot;
    }

    @Override
    public boolean isCancelable() {
        return true;
    }

    /**
     * Fired when right-clicking on a splittable stack, before opening the split GUI
     * Cancel to skip this mod's advanced split action and do the normal click action
     */
    public static class OpenGui extends ClientSplitSlotEvent{
        public OpenGui(GuiContainer container, Slot slot) {
            super(container, slot);
        }
    }

    /**
     * Fired when releasing mouse in the split GUI, before the actual split action
     * Cancel to cancel the split
     */
    public static class Split extends ClientSplitSlotEvent{
        public final GuiSplitStack guiSplitStack;
        public int slotID;
        public boolean syncToServer = true;
        public Split(GuiContainer container, Slot slot, GuiSplitStack guiSplitStack, int slotID) {
            super(container, slot);
            this.guiSplitStack = guiSplitStack;
            // Cancel when split trying to split 0 item
            if(guiSplitStack.getCount()==0)
                this.setCanceled(true);
            this.slotID = slotID;
        }
    }

}
