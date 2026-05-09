package com.leclowndu93150.controllableextrawheel;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Controllableextrawheel.MODID, dist = Dist.CLIENT)
public class Controllableextrawheel {

    public static final String MODID = "controllableextrawheel";

    public Controllableextrawheel(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, com.leclowndu93150.controllableextrawheel.ModConfig.SPEC);
        modEventBus.addListener(this::onClientSetup);
        NeoForge.EVENT_BUS.register(new ClientEvents());
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ExtraWheelBindings::register);
    }
}
