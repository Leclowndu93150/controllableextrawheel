package com.leclowndu93150.controllableextrawheel;

import com.leclowndu93150.controllableextrawheel.mixin.RadialMenuConfigureScreenAccessor;
import com.mrcrayfish.controllable.client.gui.RadialItemList;
import com.mrcrayfish.controllable.client.gui.RadialMenuAction;
import com.mrcrayfish.controllable.client.gui.screens.RadialMenuAddBindingsScreen;
import com.mrcrayfish.controllable.client.gui.screens.RadialMenuConfigureScreen;
import com.mrcrayfish.controllable.client.util.ScreenHelper;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashSet;
import java.util.Objects;

public class ExtraRadialConfigureScreen extends RadialMenuConfigureScreen {

    private final ExtraRadialMenuHandler handler;

    public ExtraRadialConfigureScreen(LinkedHashSet<RadialMenuAction> bindings, ExtraRadialMenuHandler handler) {
        super(null);
        this.handler = handler;
        this.getActions().clear();
        this.getActions().addAll(bindings);
    }

    @Override
    protected void init() {
        RadialMenuConfigureScreenAccessor accessor = (RadialMenuConfigureScreenAccessor) this;

        LinearLayout headerLayout = this.layout.addToHeader(LinearLayout.vertical());
        headerLayout.addChild(new StringWidget(Component.literal(this.handler.getDisplayName()), this.font));

        RadialItemList list = new RadialItemList(this.minecraft, this.getActions());
        accessor.setList(list);
        this.layout.addToContents(list);

        LinearLayout footerLayout = this.layout.addToFooter(LinearLayout.horizontal().spacing(4));
        footerLayout.addChild(ScreenHelper.button(this.width / 2 - 155, this.height - 29, 100, 20, CommonComponents.GUI_DONE, btn -> {
            this.handler.setBindings(new LinkedHashSet<>(this.getActions()));
            Objects.requireNonNull(this.minecraft).setScreen(null);
        }));
        footerLayout.addChild(ScreenHelper.button(this.width / 2 - 50, this.height - 29, 100, 20, Component.translatable("controllable.gui.add_binding"), btn -> {
            Objects.requireNonNull(this.minecraft).setScreen(new RadialMenuAddBindingsScreen(this));
        }));
        footerLayout.addChild(ScreenHelper.button(this.width / 2 + 55, this.height - 29, 100, 20, CommonComponents.GUI_CANCEL, btn -> {
            Objects.requireNonNull(this.minecraft).setScreen(null);
        }));

        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }
}
