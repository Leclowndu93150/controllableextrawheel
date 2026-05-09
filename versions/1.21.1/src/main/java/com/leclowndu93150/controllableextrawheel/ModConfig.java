package com.leclowndu93150.controllableextrawheel;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ModConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.IntValue EXTRA_WHEEL_COUNT = BUILDER
            .comment("Number of extra radial wheels to add (1-8)")
            .defineInRange("extraWheelCount", 1, 1, 8);

    static final ModConfigSpec SPEC = BUILDER.build();

    public static int getExtraWheelCount() {
        return EXTRA_WHEEL_COUNT.get();
    }
}
