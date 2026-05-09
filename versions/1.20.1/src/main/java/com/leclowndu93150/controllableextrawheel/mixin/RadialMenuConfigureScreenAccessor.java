package com.leclowndu93150.controllableextrawheel.mixin;

import com.mrcrayfish.controllable.client.gui.RadialItemList;
import com.mrcrayfish.controllable.client.gui.screens.RadialMenuConfigureScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RadialMenuConfigureScreen.class, remap = false)
public interface RadialMenuConfigureScreenAccessor {

    @Accessor("list")
    void setList(RadialItemList list);

    @Accessor("list")
    RadialItemList getList();
}
