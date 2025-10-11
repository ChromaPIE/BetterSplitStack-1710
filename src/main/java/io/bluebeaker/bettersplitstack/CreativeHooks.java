package io.bluebeaker.bettersplitstack;

import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(Side.CLIENT)
@SideOnly(Side.CLIENT)
public class CreativeHooks {
    @SubscribeEvent
    public static void ignoreCreativeSlots(ClientSplitSlotEvent.OpenGui event){
        if(event.container instanceof GuiContainerCreative && event.slot.getClass()==GuiContainerCreative.LockedSlot.class){
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void handleCreativeSlotNumber(ClientSplitSlotEvent.Split event){
        if(!(event.container instanceof GuiContainerCreative)) return;
        if(event.slot instanceof GuiContainerCreative.CreativeSlot){
            event.slotID=((GuiContainerCreative.CreativeSlot) event.slot).slot.slotNumber;
        }
        event.syncToServer=false;
    }
}
