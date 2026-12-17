package io.bluebeaker.bettersplitstack;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

public abstract class ClientSplitSlotEvent extends Event {
    public final GuiContainer container;
    public final Slot slot;

    protected ClientSplitSlotEvent(GuiContainer container, Slot slot) {
        this.container = container;
        this.slot = slot;
    }

    @Override
    public boolean isCancelable() {
        return true;
    }

    /** Cancel to let the screen process the original right click. */
    public static class OpenGui extends ClientSplitSlotEvent {
        public OpenGui(GuiContainer container, Slot slot) {
            super(container, slot);
        }
    }

    /** Cancel to discard the selection on release. */
    public static class Split extends ClientSplitSlotEvent {
        public final GuiSplitStack guiSplitStack;
        public int slotID;
        public boolean syncToServer = true;

        public Split(GuiContainer container, Slot slot, GuiSplitStack guiSplitStack, int slotID) {
            super(container, slot);
            this.guiSplitStack = guiSplitStack;
            this.slotID = slotID;
            if (guiSplitStack.getCount() == 0) setCanceled(true);
        }
    }
}
