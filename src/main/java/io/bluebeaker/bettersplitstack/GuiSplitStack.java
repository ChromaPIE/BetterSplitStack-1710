package io.bluebeaker.bettersplitstack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class GuiSplitStack extends Gui {
    private final GuiContainer container;
    private final Slot slot;
    private final int windowID;
    private final ItemStack original;
    private final int totalCount;
    private final int x, y, left, width;
    private final long startTime = Minecraft.getSystemTime();
    private int count;

    public GuiSplitStack(int x, int y, GuiContainer container, Slot slot) {
        this.container = container;
        this.slot = slot;
        this.windowID = container.inventorySlots.windowId;
        this.original = slot.getStack().copy();
        this.totalCount = ActionSplitStack.limit(slot, original);
        this.count = half();
        this.x = x;
        this.y = y;

        long scale = Math.max(BetterSplitStackConfig.scale,
                (BetterSplitStackConfig.minSize + (long) totalCount - 1) / totalCount);
        width = (int) Math.min(BetterSplitStackConfig.maxSize, scale * totalCount);
        left = x - width / 2 - width % 2;
    }

    int half() {
        return totalCount - totalCount / 2;
    }

    boolean isCurrent() {
        return container.inventorySlots.windowId == windowID && ItemStack.areItemStacksEqual(original, slot.getStack());
    }

    public void updateCount(int mouseX, int mouseY) {
        if (Minecraft.getSystemTime() - startTime < BetterSplitStackConfig.delay) return;
        int position = Math.max(0, Math.min(mouseX - left, width));
        count = mouseX == x ? half() : (int) Math.ceil((double) position * totalCount / width);
    }

    public void draw(int mouseX, int mouseY) {
        updateCount(mouseX, mouseY);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            drawRect(left, y - 11, left + width, y + 1, BetterSplitStackConfig.borderColor);
            drawRect(left - 1, y - 10, left + width + 1, y, BetterSplitStackConfig.borderColor);
            drawRect(left, y - 10, left + width, y, BetterSplitStackConfig.bgColor);
            int filled = (int) ((long) count * width / totalCount);
            drawRect(left, y - 10, left + filled, y, BetterSplitStackConfig.fgColor);
            drawCenteredString(Minecraft.getMinecraft().fontRenderer, count + "/" + totalCount, x, y - 9, -1);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    public int getCount() {
        return count;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public Slot getSlot() {
        return slot;
    }

    public GuiContainer getContainer() {
        return container;
    }
}
