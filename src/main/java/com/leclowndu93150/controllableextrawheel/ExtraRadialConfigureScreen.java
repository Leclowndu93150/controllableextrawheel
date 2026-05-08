package com.leclowndu93150.controllableextrawheel;

import com.leclowndu93150.controllableextrawheel.mixin.RadialMenuConfigureScreenAccessor;
import com.mrcrayfish.controllable.client.gui.ButtonBindingData;
import com.mrcrayfish.controllable.client.gui.RadialItemList;
import com.mrcrayfish.controllable.client.gui.screens.RadialMenuConfigureScreen;
import com.mrcrayfish.controllable.client.gui.screens.SelectButtonBindingScreen;
import com.mrcrayfish.controllable.client.util.ScreenHelper;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashSet;
import java.util.Objects;

public class ExtraRadialConfigureScreen extends RadialMenuConfigureScreen {

    private final ExtraRadialMenuHandler handler;

    public ExtraRadialConfigureScreen(LinkedHashSet<ButtonBindingData> bindings, ExtraRadialMenuHandler handler) {
        super(bindings);
        this.handler = handler;
    }

    @Override
    protected void init() {
        RadialItemList list = new RadialItemList(this.minecraft, this.width, this.height, 45, this.height - 44, this.getBindings());
        ((RadialMenuConfigureScreenAccessor) this).setList(list);
        this.addWidget(list);
        this.addRenderableWidget(ScreenHelper.button(this.width / 2 - 155, this.height - 29, 100, 20, CommonComponents.GUI_DONE, btn -> {
            this.handler.setBindings(new LinkedHashSet<>(this.getBindings()));
            Objects.requireNonNull(this.minecraft).setScreen(null);
        }));
        this.addRenderableWidget(ScreenHelper.button(this.width / 2 - 50, this.height - 29, 100, 20, Component.translatable("controllable.gui.add_binding"), btn -> {
            Objects.requireNonNull(this.minecraft).setScreen(new SelectButtonBindingScreen(this));
        }));
        this.addRenderableWidget(ScreenHelper.button(this.width / 2 + 55, this.height - 29, 100, 20, CommonComponents.GUI_CANCEL, btn -> {
            Objects.requireNonNull(this.minecraft).setScreen(null);
        }));
    }
}
