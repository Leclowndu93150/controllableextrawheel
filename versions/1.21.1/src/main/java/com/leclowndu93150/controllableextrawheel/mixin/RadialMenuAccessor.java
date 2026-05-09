package com.leclowndu93150.controllableextrawheel.mixin;

import com.mrcrayfish.controllable.client.RadialMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = RadialMenu.class, remap = false)
public interface RadialMenuAccessor {

    @Invoker("setVisibility")
    void callSetVisibility(boolean visible);

    @Invoker("clearAnimation")
    void callClearAnimation();
}
