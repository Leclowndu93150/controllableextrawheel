package com.leclowndu93150.controllableextrawheel.mixin;

import com.leclowndu93150.controllableextrawheel.ExtraRadialMenuHandler;
import com.leclowndu93150.controllableextrawheel.WheelManager;
import com.mrcrayfish.controllable.client.RadialMenuHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RadialMenuHandler.class, remap = false)
public class RadialMenuHandlerMixin {

    @Inject(method = "isVisible", at = @At("RETURN"), cancellable = true)
    private void onIsVisible(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            for (ExtraRadialMenuHandler wheel : WheelManager.getWheels()) {
                if (wheel.isVisible()) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void onInteract(CallbackInfo ci) {
        for (ExtraRadialMenuHandler wheel : WheelManager.getWheels()) {
            if (wheel.isVisible()) {
                wheel.interact();
                ci.cancel();
                return;
            }
        }
    }
}
