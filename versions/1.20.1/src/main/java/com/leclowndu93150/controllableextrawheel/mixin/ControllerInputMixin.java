package com.leclowndu93150.controllableextrawheel.mixin;

import com.leclowndu93150.controllableextrawheel.ExtraRadialMenuHandler;
import com.leclowndu93150.controllableextrawheel.ExtraWheelBindings;
import com.leclowndu93150.controllableextrawheel.WheelManager;
import com.mrcrayfish.controllable.client.ControllerInput;
import com.mrcrayfish.controllable.client.RadialMenuHandler;
import com.mrcrayfish.controllable.client.input.Buttons;
import com.mrcrayfish.controllable.client.input.Controller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ControllerInput.class, remap = false)
public class ControllerInputMixin {

    @Inject(method = "handleButtonInput", at = @At("HEAD"), cancellable = true)
    private void onHandleButtonInput(Controller controller, int button, boolean state, boolean virtual, CallbackInfo ci) {
        if (virtual) return;

        boolean anyExtraWheelOpen = false;
        for (ExtraRadialMenuHandler wheel : WheelManager.getWheels()) {
            if (wheel.isVisible()) {
                anyExtraWheelOpen = true;
                break;
            }
        }
        boolean anyWheelOpen = RadialMenuHandler.instance().isVisible() || anyExtraWheelOpen;

        if (anyWheelOpen && (button == Buttons.LEFT_TRIGGER || button == Buttons.RIGHT_TRIGGER)) {
            ci.cancel();
            return;
        }
    }

    @Inject(method = "handleButtonInput", at = @At("TAIL"))
    private void onHandleButtonInputTail(Controller controller, int button, boolean state, boolean virtual, CallbackInfo ci) {
        if (!virtual && state && ExtraWheelBindings.EXTRA_RADIAL_MENU.isButtonPressed()) {
            WheelManager.init();
            if (WheelManager.getWheelCount() > 0) {
                WheelManager.getWheel(0).interact();
            }
        }
    }
}
