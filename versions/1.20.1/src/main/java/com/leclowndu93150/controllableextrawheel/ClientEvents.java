package com.leclowndu93150.controllableextrawheel;

import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.RadialMenuHandler;
import com.mrcrayfish.controllable.client.input.Controller;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientEvents {

    private boolean ltWasDown;
    private boolean rtWasDown;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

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
    public void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen != null) return;

        for (ExtraRadialMenuHandler wheel : WheelManager.getWheels()) {
            wheel.onRenderTick(event.getPartialTick());
        }

        if (RadialMenuHandler.instance().isVisible()) {
            String hint = WheelManager.buildSwitchHint(-1);
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            event.getGuiGraphics().drawCenteredString(mc.font, Component.literal(hint).withStyle(ChatFormatting.GRAY), screenWidth / 2, screenHeight / 2 + 95, 0xFFFFFF);
        }
    }
}
