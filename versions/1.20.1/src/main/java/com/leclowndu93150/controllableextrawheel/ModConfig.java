package com.leclowndu93150.controllableextrawheel;

import net.minecraftforge.common.ForgeConfigSpec;

public class ModConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue EXTRA_WHEEL_COUNT = BUILDER
            .comment("Number of extra radial wheels to add (1-8)")
            .defineInRange("extraWheelCount", 1, 1, 8);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static int getExtraWheelCount() {
        return EXTRA_WHEEL_COUNT.get();
    }
}
