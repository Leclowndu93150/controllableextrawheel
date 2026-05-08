package com.leclowndu93150.controllableextrawheel;

import com.google.common.base.Charsets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.Thumbstick;
import com.mrcrayfish.controllable.client.binding.BindingRegistry;
import com.mrcrayfish.controllable.client.binding.ButtonBinding;
import com.mrcrayfish.controllable.client.gui.ButtonBindingData;
import com.mrcrayfish.controllable.client.input.Controller;
import com.mrcrayfish.controllable.platform.ClientServices;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ExtraRadialMenuHandler {

    private static final ResourceLocation TEXTURE = new ResourceLocation("controllable", "textures/gui/controller.png");
    private static final int ANIMATE_DURATION = 5;

    private final int wheelIndex;
    private boolean loaded;
    private boolean visible;
    private int animateTicks;
    private int prevAnimateTicks;
    private Set<ButtonBindingData> bindings = new LinkedHashSet<>();
    private AbstractRadialItem settingsItem;
    private AbstractRadialItem closeItem;
    private List<AbstractRadialItem> allItems = new ArrayList<>();
    private List<AbstractRadialItem> leftItems = new ArrayList<>();
    private List<AbstractRadialItem> rightItems = new ArrayList<>();
    private AbstractRadialItem selected;

    public ExtraRadialMenuHandler(int wheelIndex) {
        this.wheelIndex = wheelIndex;
    }

    public int getWheelIndex() {
        return this.wheelIndex;
    }

    public String getDisplayName() {
        return "Wheel " + (wheelIndex + 2);
    }

    private String getFileName() {
        return "controllable/extra_radial_menu_" + wheelIndex + ".json";
    }

    private void load() {
        if (this.loaded) return;

        File file = new File(Controllable.getConfigFolder(), getFileName());
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), Charsets.UTF_8))) {
                JsonArray arr = new Gson().fromJson(reader, JsonArray.class);
                arr.forEach(element -> {
                    JsonObject object = element.getAsJsonObject();
                    String key = GsonHelper.getAsString(object, "key");
                    String colorName = GsonHelper.getAsString(object, "color");
                    ButtonBinding binding = BindingRegistry.getInstance().getBindingByDescriptionKey(key);
                    if (binding != null) {
                        ChatFormatting color = ChatFormatting.getByName(colorName);
                        if (color == null || color.getColor() == null) {
                            color = ChatFormatting.YELLOW;
                        }
                        this.bindings.add(new ButtonBindingData(binding, color));
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        this.loaded = true;
    }

    private void save() {
        JsonArray array = new JsonArray();
        this.bindings.forEach(data -> {
            JsonObject object = new JsonObject();
            object.addProperty("key", data.getBinding().getDescription());
            object.addProperty("color", data.getColor().name());
            array.add(object);
        });

        String json = new GsonBuilder().setPrettyPrinting().create().toJson(array);
        File file = new File(Controllable.getConfigFolder(), getFileName());
        file.getParentFile().mkdirs();
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file)))) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void interact() {
        if (this.visible) {
            if (this.selected != null) {
                this.selected.onUseItem(this);
            }
        } else {
            this.load();
            this.setVisibility(true);
            this.populateAndConstruct();
            Minecraft mc = Minecraft.getInstance();
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_LOOM_TAKE_RESULT, 1.5F));
        }
    }

    public AbstractRadialItem getSelected() {
        return this.selected;
    }

    public LinkedHashSet<ButtonBindingData> getBindings() {
        return new LinkedHashSet<>(this.bindings);
    }

    public void setBindings(Set<ButtonBindingData> bindings) {
        this.bindings = bindings;
        this.save();
        this.populateAndConstruct();
    }

    public void setVisibility(boolean visible) {
        this.visible = visible;
    }

    public void clearAnimation() {
        this.animateTicks = 0;
        this.prevAnimateTicks = 0;
    }

    private void populateAndConstruct() {
        this.rightItems.clear();
        this.leftItems.clear();

        List<AbstractRadialItem> items = new ArrayList<>();
        this.bindings.forEach(binding -> items.add(new ButtonBindingItem(binding)));

        int rightSize = items.size() / 2;
        for (int i = 0; i < rightSize; i++) {
            float gap = 180F / (rightSize + 1);
            AbstractRadialItem item = items.get(i);
            item.setAngle(gap * i + gap);
            this.rightItems.add(item);
        }

        int leftSize = items.size() - rightSize;
        for (int i = rightSize; i < items.size(); i++) {
            float gap = 180F / (leftSize + 1);
            AbstractRadialItem item = items.get(i);
            item.setAngle(360F - gap * (i - rightSize) - gap);
            this.leftItems.add(items.get(i));
        }

        this.settingsItem = new RadialSettingsItem(this);
        this.settingsItem.setAngle(0F);
        items.add(this.settingsItem);

        this.closeItem = new CloseRadialMenuItem();
        this.closeItem.setAngle(180F);
        items.add(this.closeItem);
        this.selected = this.closeItem;

        this.allItems = items;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void onClientTick() {
        this.prevAnimateTicks = this.animateTicks;

        if (this.visible) {
            if (this.animateTicks < ANIMATE_DURATION) {
                this.animateTicks++;
            }
        } else if (this.animateTicks > 0) {
            this.animateTicks--;
        }
    }

    public void onRenderTick(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen != null) return;
        if (Controllable.getController() == null) return;

        if (this.visible || this.animateTicks > 0 || this.prevAnimateTicks > 0) {
            this.renderRadialMenu(partialTick);
        }
    }

    private void renderRadialMenu(float partialTick) {
        this.updateSelected();

        PoseStack modelStack = RenderSystem.getModelViewStack();
        modelStack.pushPose();
        modelStack.setIdentity();
        modelStack.translate(0, 0, 1000F - ClientServices.CLIENT.getGuiFarPlane());
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics graphics = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
        PoseStack poseStack = graphics.pose();

        float animation = Mth.lerp(partialTick, this.prevAnimateTicks, this.animateTicks) / 5F;
        float c1 = 1.70158F;
        float c3 = c1 + 1;
        animation = (float) (1 + c3 * Math.pow(animation - 1, 3) + c1 * Math.pow(animation - 1, 2));

        graphics.fill(0, 0, mc.getWindow().getWidth(), mc.getWindow().getHeight(), 0x78101010);

        poseStack.translate(0, -10, 0);
        poseStack.translate((int) (mc.getWindow().getGuiScaledWidth() / 2F), (int) (mc.getWindow().getGuiScaledHeight() / 2F), 0);

        Component wheelLabel = Component.literal(getDisplayName()).withStyle(ChatFormatting.AQUA);
        graphics.drawCenteredString(mc.font, wheelLabel, 0, -110, 0xFFFFFF);

        poseStack.pushPose();
        this.settingsItem.draw(graphics, mc, false, this.selected == this.settingsItem, animation);
        poseStack.popPose();

        poseStack.pushPose();
        this.closeItem.draw(graphics, mc, false, this.selected == this.closeItem, animation);
        poseStack.popPose();

        this.drawRadialItems(this.rightItems, graphics, mc, animation);
        this.drawRadialItems(this.leftItems, graphics, mc, animation);

        String hint = WheelManager.buildSwitchHint(this.wheelIndex);
        graphics.drawCenteredString(mc.font, Component.literal(hint).withStyle(ChatFormatting.GRAY), 0, 105, 0xFFFFFF);

        graphics.flush();

        modelStack.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    private void drawRadialItems(List<AbstractRadialItem> items, GuiGraphics graphics, Minecraft mc, float animation) {
        for (int i = 0; i < items.size(); i++) {
            AbstractRadialItem item = items.get(i);
            PoseStack poseStack = graphics.pose();
            poseStack.pushPose();
            if (i == 0) poseStack.translate(0, -10, 0);
            if (i == items.size() - 1) poseStack.translate(0, 10, 0);
            boolean left = item.angle >= 180F;
            float x = (float) Math.cos(Math.toRadians(item.angle - 90F)) * 70F;
            float y = (float) Math.sin(Math.toRadians(item.angle - 90F)) * 70F;
            poseStack.translate((int) x, (int) y, 0);
            item.draw(graphics, mc, left, this.selected == item, animation);
            poseStack.popPose();
        }
    }

    private void updateSelected() {
        if (!this.visible) return;

        Controller controller = Controllable.getController();
        if (controller == null) return;

        float threshold = 0.5F;
        float inputX = com.mrcrayfish.controllable.Config.CLIENT.client.options.radialThumbstick.get() == Thumbstick.RIGHT ? controller.getRThumbStickXValue() : controller.getLThumbStickXValue();
        float inputY = com.mrcrayfish.controllable.Config.CLIENT.client.options.radialThumbstick.get() == Thumbstick.RIGHT ? controller.getRThumbStickYValue() : controller.getLThumbStickYValue();

        if (Math.abs(inputX) <= threshold && Math.abs(inputY) <= threshold) return;

        float selectedAngle = (float) (Mth.wrapDegrees(Math.toDegrees(Math.atan2(inputY, inputX)) - 90) + 180);
        Optional<AbstractRadialItem> closest = this.allItems.stream().min((o1, o2) -> Mth.degreesDifferenceAbs(o1.angle, selectedAngle) > Mth.degreesDifferenceAbs(o2.angle, selectedAngle) ? 1 : 0);
        if (closest.isEmpty()) return;
        if (closest.get() == this.selected) return;

        this.selected = closest.get();

        if (com.mrcrayfish.controllable.Config.CLIENT.client.options.uiSounds.get()) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ITEM_PICKUP, 1.5F));
        }
    }

    public abstract static class AbstractRadialItem {
        protected Component label;
        protected Component description;
        float angle;

        protected AbstractRadialItem(Component label) {
            this(label, null);
        }

        protected AbstractRadialItem(Component label, Component description) {
            this.label = label;
            this.description = description;
        }

        public Component getLabel() {
            return this.label;
        }

        @Nullable
        public Component getDescription() {
            return this.description;
        }

        public abstract void onUseItem(ExtraRadialMenuHandler handler);

        protected abstract void draw(GuiGraphics graphics, Minecraft mc, boolean left, boolean selected, float animation);

        void setAngle(float angle) {
            this.angle = angle;
        }
    }

    public static final class CloseRadialMenuItem extends AbstractRadialItem {
        private static final Component LABEL = Component.translatable("controllable.gui.close");

        public CloseRadialMenuItem() {
            super(Component.translatable("controllable.gui.radial.close"));
        }

        @Override
        public void onUseItem(ExtraRadialMenuHandler handler) {
            handler.setVisibility(false);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_LOOM_TAKE_RESULT, 1.3F));
        }

        @Override
        protected void draw(GuiGraphics graphics, Minecraft mc, boolean left, boolean selected, float animation) {
            int color = selected ? 0xFFCCCCCC : mc.options.getBackgroundColor(0.7F);
            float alpha = FastColor.ARGB32.alpha(color) / 255F;
            float red = FastColor.ARGB32.red(color) / 255F;
            float green = FastColor.ARGB32.green(color) / 255F;
            float blue = FastColor.ARGB32.blue(color) / 255F;

            PoseStack poseStack = graphics.pose();
            poseStack.translate(0, 90, 0);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            alpha = Math.min(1.0F, alpha * animation);

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            buffer.vertex(poseStack.last().pose(), -14, -15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -14, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, -15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -15, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -15, 14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 15, 14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 15, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -14, 14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -14, 15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, 15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, 14, 0).color(red, green, blue, alpha).endVertex();
            BufferUploader.drawWithShader(buffer.end());

            RenderSystem.disableBlend();
            RenderSystem.enableCull();

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.blit(TEXTURE, -10, -10, 20, 20, 98, 15, 10, 10, 256, 256);

            if (selected) {
                graphics.drawCenteredString(mc.font, LABEL, 0, -30, 0xFFFFFF);
            }
        }
    }

    public static final class RadialSettingsItem extends AbstractRadialItem {
        private static final Component LABEL = Component.translatable("controllable.gui.configure");
        private final ExtraRadialMenuHandler handler;

        public RadialSettingsItem(ExtraRadialMenuHandler handler) {
            super(Component.translatable("controllable.gui.radial.settings"));
            this.handler = handler;
        }

        @Override
        public void onUseItem(ExtraRadialMenuHandler handler) {
            handler.setVisibility(false);
            handler.clearAnimation();
            Minecraft.getInstance().setScreen(new ExtraRadialConfigureScreen(handler.getBindings(), handler));
        }

        @Override
        protected void draw(GuiGraphics graphics, Minecraft mc, boolean left, boolean selected, float animation) {
            int color = selected ? 0xFFCCCCCC : mc.options.getBackgroundColor(0.7F);
            float alpha = FastColor.ARGB32.alpha(color) / 255F;
            float red = FastColor.ARGB32.red(color) / 255F;
            float green = FastColor.ARGB32.green(color) / 255F;
            float blue = FastColor.ARGB32.blue(color) / 255F;

            PoseStack poseStack = graphics.pose();
            poseStack.translate(0, -90, 0);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            alpha = Math.min(1.0F, alpha * animation);

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            buffer.vertex(poseStack.last().pose(), -14, -15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -14, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, -15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -15, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -15, 14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 15, 14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 15, -14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -14, 14, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), -14, 15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, 15, 0).color(red, green, blue, alpha).endVertex();
            buffer.vertex(poseStack.last().pose(), 14, 14, 0).color(red, green, blue, alpha).endVertex();
            BufferUploader.drawWithShader(buffer.end());

            RenderSystem.disableBlend();
            RenderSystem.enableCull();

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.blit(TEXTURE, -10, -10, 20, 20, 88, 15, 10, 10, 256, 256);

            if (selected) {
                graphics.drawCenteredString(mc.font, LABEL, 0, 21, 0xFFFFFF);
            }
        }
    }

    private static class ButtonBindingItem extends AbstractRadialItem {
        public ButtonBindingData entry;

        public ButtonBindingItem(ButtonBindingData entry) {
            super(Component.translatable(entry.getBinding().getLabelKey()).withStyle(entry.getColor()), Component.translatable(entry.getBinding().getCategory()));
            this.entry = entry;
        }

        @Override
        public void onUseItem(ExtraRadialMenuHandler handler) {
            handler.setVisibility(false);
            handler.clearAnimation();
            this.entry.getBinding().setActiveAndPressed();
            Controllable.getInput().handleButtonInput(Controllable.getController(), -1, true, true);
        }

        @Override
        protected void draw(GuiGraphics graphics, Minecraft mc, boolean left, boolean selected, float animation) {
            PoseStack poseStack = graphics.pose();
            poseStack.pushPose();

            int color = selected ? 0xFFCCCCCC : mc.options.getBackgroundColor(0.7F);
            float alpha = FastColor.ARGB32.alpha(color) / 255F;
            float red = FastColor.ARGB32.red(color) / 255F;
            float green = FastColor.ARGB32.green(color) / 255F;
            float blue = FastColor.ARGB32.blue(color) / 255F;

            float start = left ? -1 : 1;
            float end = (left ? -150F : 150F) * animation;

            poseStack.translate((1.0F - animation) * (left ? -20 : 20), 0, 0);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            buffer.vertex(poseStack.last().pose(), start, -15, 0).color(red, green, blue, alpha * animation).endVertex();
            buffer.vertex(poseStack.last().pose(), start, -14, 0).color(red, green, blue, alpha * animation).endVertex();
            buffer.vertex(poseStack.last().pose(), end, -14, 0).color(red, green, blue, 0.0F).endVertex();
            buffer.vertex(poseStack.last().pose(), end, -15, 0).color(red, green, blue, 0.0F).endVertex();

            buffer.vertex(poseStack.last().pose(), 0, -14, 0).color(red, green, blue, alpha * animation).endVertex();
            buffer.vertex(poseStack.last().pose(), 0, 14, 0).color(red, green, blue, alpha * animation).endVertex();
            buffer.vertex(poseStack.last().pose(), end, 14, 0).color(red, green, blue, 0.0F).endVertex();
            buffer.vertex(poseStack.last().pose(), end, -14, 0).color(red, green, blue, 0.0F).endVertex();

            buffer.vertex(poseStack.last().pose(), start, 14, 0).color(red, green, blue, alpha * animation).endVertex();
            buffer.vertex(poseStack.last().pose(), start, 15, 0).color(red, green, blue, alpha * animation).endVertex();
            buffer.vertex(poseStack.last().pose(), end, 15, 0).color(red, green, blue, 0.0F).endVertex();
            buffer.vertex(poseStack.last().pose(), end, 14, 0).color(red, green, blue, 0.0F).endVertex();

            BufferUploader.drawWithShader(buffer.end());

            RenderSystem.disableBlend();
            RenderSystem.enableCull();

            if (this.label != null) {
                int offset = !left ? 5 : -mc.font.width(this.label) - 5;
                graphics.drawString(mc.font, this.label, offset, -10, 0xFFFFFFFF);
            }

            if (this.description != null) {
                int offset = !left ? 5 : -mc.font.width(this.description) - 5;
                graphics.drawString(mc.font, this.description, offset, 2, 0xFFFFFFFF);
            }

            poseStack.popPose();
        }
    }
}
