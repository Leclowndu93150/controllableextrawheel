package com.leclowndu93150.controllableextrawheel;

import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.binding.ButtonBinding;
import com.mrcrayfish.controllable.client.binding.context.InGameContext;
import com.mrcrayfish.controllable.client.binding.handlers.OnPressHandler;

import java.util.Optional;

public class ExtraWheelBindings {

    public static final ButtonBinding EXTRA_RADIAL_MENU = new ButtonBinding(
            -1,
            "controllableextrawheel.key.extra_radial_menu",
            "key.categories.gameplay",
            InGameContext.INSTANCE,
            OnPressHandler.create(context -> Optional.of(() -> {
                if (context.simulated()) return;
                WheelManager.init();
                if (WheelManager.getWheelCount() > 0) {
                    WheelManager.getWheel(0).interact();
                }
            }))
    );

    public static void register() {
        Controllable.getBindingRegistry().register(EXTRA_RADIAL_MENU);
    }
}
