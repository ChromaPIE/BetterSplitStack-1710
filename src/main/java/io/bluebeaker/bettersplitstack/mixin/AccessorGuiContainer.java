package io.bluebeaker.bettersplitstack.mixin;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiContainer.class)
public interface AccessorGuiContainer {
    @Accessor("field_147007_t")
    boolean bss$isDragSplitting();

    @Accessor("draggedStack")
    ItemStack bss$getDraggedStack();

    @Accessor("theSlot")
    Slot bss$getHoveredSlot();
}
