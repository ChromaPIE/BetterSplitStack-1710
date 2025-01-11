package io.bluebeaker.bettersplitstack.utils;

import io.bluebeaker.bettersplitstack.mixin.AccessorGuiContainer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ContainerUtils {
    public static ItemStack getHeldStack(GuiContainer container, EntityPlayer player){
        ItemStack draggedStack = ((AccessorGuiContainer) container).getDraggedStack();
        if(player==null) return ItemStack.EMPTY;
        return draggedStack.isEmpty() ? player.inventory.getItemStack() : draggedStack;
    }
}
