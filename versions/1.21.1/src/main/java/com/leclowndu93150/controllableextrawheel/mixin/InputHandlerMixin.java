package com.leclowndu93150.controllableextrawheel.mixin;

import com.leclowndu93150.controllableextrawheel.ExtraRadialMenuHandler;
import com.leclowndu93150.controllableextrawheel.WheelManager;
import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.InputHandler;
import com.mrcrayfish.controllable.client.input.Buttons;
import com.mrcrayfish.controllable.client.input.Controller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InputHandler.class, remap = false)
public class InputHandlerMixin {

    @Inject(method = "handleButtonInput", at = @At("HEAD"), cancellable = true)
    private void onHandleButtonInput(Controller controller, int button, boolean state, CallbackInfo ci) {
        boolean anyExtraWheelOpen = false;
        for (ExtraRadialMenuHandler wheel : WheelManager.getWheels()) {
            if (wheel.isVisible()) {
                anyExtraWheelOpen = true;
                break;
            }
        }
        boolean anyWheelOpen = Controllable.getRadialMenu().isVisible() || anyExtraWheelOpen;

        if (anyWheelOpen && (button == Buttons.LEFT_TRIGGER || button == Buttons.RIGHT_TRIGGER)) {
            ci.cancel();
        }
    }
}
