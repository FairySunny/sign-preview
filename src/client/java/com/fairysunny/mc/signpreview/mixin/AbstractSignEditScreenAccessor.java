package com.fairysunny.mc.signpreview.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractSignEditScreen.class)
public interface AbstractSignEditScreenAccessor {
    @Accessor("layout")
    HeaderAndFooterLayout signpreview$getLayout();

    @Invoker("init")
    void signpreview$invokeInit();

    @Invoker("extractSignBackground")
    void signpreview$invokeExtractSignBackground(GuiGraphicsExtractor graphics);
}
