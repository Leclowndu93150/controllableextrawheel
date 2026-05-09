package com.leclowndu93150.controllableextrawheel;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;

@Mod(Controllableextrawheel.MODID)
public class Controllableextrawheel {

    public static final String MODID = "controllableextrawheel";

    public Controllableextrawheel() {
        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT, com.leclowndu93150.controllableextrawheel.ModConfig.SPEC);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            ExtraWheelBindings.register();
            MinecraftForge.EVENT_BUS.register(new ClientEvents());
        });
    }
}
