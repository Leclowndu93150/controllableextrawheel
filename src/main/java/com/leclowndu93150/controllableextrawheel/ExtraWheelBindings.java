package com.leclowndu93150.controllableextrawheel;

import com.mrcrayfish.controllable.client.binding.BindingContext;
import com.mrcrayfish.controllable.client.binding.BindingRegistry;
import com.mrcrayfish.controllable.client.binding.ButtonBinding;

public class ExtraWheelBindings {

    public static final ButtonBinding EXTRA_RADIAL_MENU = new ButtonBinding(
            -1,
            "controllableextrawheel.key.extra_radial_menu",
            "key.categories.gameplay",
            BindingContext.IN_GAME
    );

    public static void register() {
        BindingRegistry.getInstance().register(EXTRA_RADIAL_MENU);
    }
}
