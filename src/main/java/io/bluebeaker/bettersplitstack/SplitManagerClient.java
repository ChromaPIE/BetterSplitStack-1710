package io.bluebeaker.bettersplitstack;

import io.bluebeaker.bettersplitstack.mixin.AccessorGuiContainer;
import io.bluebeaker.bettersplitstack.network.SplitHandler;
import io.bluebeaker.bettersplitstack.utils.ContainerUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;

import javax.annotation.Nullable;

/**
 * Manager class for handling split operations on client.
 */
@SideOnly(Side.CLIENT)
public class SplitManagerClient {
    static Minecraft mc = Minecraft.getMinecraft();
    public static @Nullable GuiSplitStack guiSplitStack;
    static int mouseX;
    static int mouseY;

    @SubscribeEvent
    public static void drawGUI(GuiScreenEvent.DrawScreenEvent.Post event){
        if(!AvailabilityChecker.isAvailableAndEnabled()) return;
        mouseX=event.getMouseX();
        mouseY=event.getMouseY();
        if(guiSplitStack!=null){
            guiSplitStack.draw(event.getMouseX(), event.getMouseY());
        }
    }
    @SubscribeEvent
    public static void cancelTooltip(RenderTooltipEvent.Pre event){
        if(!AvailabilityChecker.isAvailableAndEnabled()) return;
        if(guiSplitStack!=null){
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void onMouse(GuiScreenEvent.MouseInputEvent.Pre event){

        if(!AvailabilityChecker.isAvailableAndEnabled()) return;
        if(guiSplitStack!=null){
            event.setCanceled(true);
        }
        //Right Click only
        if(Mouse.getEventButton()!=1) return;

        GuiScreen gui = event.getGui();
        if(!(gui instanceof GuiContainer)) return;
        GuiContainer container = (GuiContainer) gui;
        AccessorGuiContainer accessor = (AccessorGuiContainer) container;

        if(Mouse.getEventButtonState()){
            //Press
            if(accessor.getDragSplitting() || !ContainerUtils.getHeldStack(container,mc.player).isEmpty()) return;
            Slot slot = container.getSlotUnderMouse();
            if(slot==null || !slot.canTakeStack(mc.player)) return;
            ItemStack stack = slot.getStack();
            if(stack.getCount()<=1) return;
            // Check whether to cancel
            ClientSplitSlotEvent.Pre splitSlotEvent = new ClientSplitSlotEvent.Pre(container, slot);
            MinecraftForge.EVENT_BUS.post(splitSlotEvent);
            if(splitSlotEvent.isCanceled()) return;

            guiSplitStack=new GuiSplitStack(mouseX,mouseY-8,container,slot);
            event.setCanceled(true);

        }else {
            //Release
            if(guiSplitStack!=null){
                // Check whether to cancel
                ClientSplitSlotEvent.Post splitSlotEvent = new ClientSplitSlotEvent.Post(container, guiSplitStack.getSlot(), guiSplitStack);
                MinecraftForge.EVENT_BUS.post(splitSlotEvent);
                if(splitSlotEvent.isCanceled()){
                    guiSplitStack=null;
                    return;
                }

                if(container instanceof GuiContainerCreative){
                    splitCreative((GuiContainerCreative) container,guiSplitStack);
                }
                else{
                    splitCommon(container,guiSplitStack);
                }
            }
            guiSplitStack=null;
        }
    }

    private static void splitCommon(GuiContainer container,GuiSplitStack guiSplitStack){
        int newCount = guiSplitStack.getCount();
        int totalCount = guiSplitStack.getTotalCount();
        Slot slot = guiSplitStack.getSlot();
        int slotID = slot.slotNumber;
        int windowId = container.inventorySlots.windowId;
        // Use vanilla behaviours when splitting 100% or 50%
        if(newCount == totalCount){
            mc.playerController.windowClick(windowId, slotID,0,ClickType.PICKUP,mc.player);
            return;
        }
        if(newCount == (int) Math.ceil((float)totalCount/2)){
            mc.playerController.windowClick(windowId, slotID,1,ClickType.PICKUP,mc.player);
            return;
        }

        ActionSplitStack action = new ActionSplitStack(container.inventorySlots, mc.player, slotID,newCount);
        boolean applied = action.apply();
        if(applied){
            SplitHandler.handleSplitClient(windowId,slotID,newCount);
        }
    }

    private static void splitCreative(GuiContainerCreative container, GuiSplitStack guiSplitStack){
        Slot slot = guiSplitStack.getSlot();
        int slotID = slot.slotNumber;
        int newCount = guiSplitStack.getCount();

        if(slot instanceof GuiContainerCreative.CreativeSlot){
            slotID = ((GuiContainerCreative.CreativeSlot)slot).slot.slotNumber;
        }

        ActionSplitStack action = new ActionSplitStack(container.inventorySlots, mc.player, slotID,newCount);
        boolean applied = action.apply();
    }
}
