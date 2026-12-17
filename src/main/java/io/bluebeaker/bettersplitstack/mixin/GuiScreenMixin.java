package io.bluebeaker.bettersplitstack.mixin;

import io.bluebeaker.bettersplitstack.SplitManagerClient;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {
    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void bss$mouseInput(CallbackInfo ci) {
        if (SplitManagerClient.handleMouse((GuiScreen) (Object) this)) ci.cancel();
    }

    @Inject(method = "renderToolTip", at = @At("HEAD"), cancellable = true)
    private void bss$hideTooltip(CallbackInfo ci) {
        if (SplitManagerClient.isSplitting((GuiScreen) (Object) this)) ci.cancel();
    }
}
