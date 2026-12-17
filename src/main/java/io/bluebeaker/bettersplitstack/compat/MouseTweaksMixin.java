package io.bluebeaker.bettersplitstack.compat;

import io.bluebeaker.bettersplitstack.SplitManagerClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "yalter.mousetweaks.Main", remap = false)
public abstract class MouseTweaksMixin {
    // Mouse Tweaks polls the button each frame and can click the source when the cursor leaves a slot.
    @Inject(method = "onUpdateInGame", at = @At("HEAD"), cancellable = true, require = 0)
    private static void bss$skipSplitDrag(CallbackInfo ci) {
        if (SplitManagerClient.isSplitting(Minecraft.getMinecraft().currentScreen)) ci.cancel();
    }
}
