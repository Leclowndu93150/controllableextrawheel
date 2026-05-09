package com.leclowndu93150.controllableextrawheel;

import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.RadialMenu;
import com.mrcrayfish.controllable.client.input.Controller;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

public class ClientEvents {

    private boolean ltWasDown;
    private boolean rtWasDown;

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        WheelManager.init();

        for (ExtraRadialMenuHandler wheel : WheelManager.getWheels()) {
            wheel.onClientTick();
        }

        Controller controller = Controllable.getController();
        if (controller == null) return;

        boolean ltDown = controller.getLTriggerValue() > 0.5F;
        boolean rtDown = controller.getRTriggerValue() > 0.5F;

        if (WheelManager.isAnyWheelVisible()) {
            if (rtDown && !rtWasDown) {
                WheelManager.cycleNext();
            } else if (ltDown && !ltWasDown) {
                WheelManager.cyclePrev();
            }
        }

        ltWasDown = ltDown;
        rtWasDown = rtDown;
    }

    @SubscribeEvent
    public void onRenderHudLayerPre(RenderGuiLayerEvent.Pre event) {
        if (WheelManager.isAnyWheelVisible()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen != null) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);

        for (ExtraRadialMenuHandler wheel : WheelManager.getWheels()) {
            wheel.onRenderTick(partialTick);
        }

        RadialMenu radialMenu = Controllable.getRadialMenu();
        if (radialMenu.isVisible() && !WheelManager.isAnyExtraWheelVisible()) {
            String hint = WheelManager.buildSwitchHint(-1);
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            GuiGraphics graphics = event.getGuiGraphics();
            graphics.drawCenteredString(mc.font, Component.literal(hint).withStyle(ChatFormatting.GRAY), screenWidth / 2, screenHeight / 2 + 95, 0xFFFFFF);
        }
    }
}
