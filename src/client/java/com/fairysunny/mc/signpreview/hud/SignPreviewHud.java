package com.fairysunny.mc.signpreview.hud;

import com.fairysunny.mc.signpreview.mixin.AbstractSignEditScreenAccessor;
import com.fairysunny.mc.signpreview.mixin.HeaderAndFooterLayoutAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;

public class SignPreviewHud {
    private final Minecraft minecraft;

    public SignPreviewHud(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(GuiGraphicsExtractor graphics, SignBlockEntity blockEntity, SignTextSlot slot) {
        AbstractSignEditScreen screen;
        if (blockEntity instanceof HangingSignBlockEntity) {
            screen = new HangingSignEditScreen(blockEntity, slot, minecraft.isTextFilteringEnabled());
        } else {
            screen = new SignEditScreen(blockEntity, slot, minecraft.isTextFilteringEnabled());
        }
        @SuppressWarnings("DataFlowIssue")
        AbstractSignEditScreenAccessor screenAccessor = (AbstractSignEditScreenAccessor)screen;

        screen.width = minecraft.getWindow().getGuiScaledWidth();
        screen.height = minecraft.getWindow().getGuiScaledHeight();
        screenAccessor.signpreview$invokeInit();

        // AbstractSignEditScreen.extractBackground
        graphics.pose().pushMatrix();
        graphics.pose().translate(screen.width / 2F, screen.height / 2F);
        screenAccessor.signpreview$invokeExtractSignBackground(graphics);
        graphics.pose().popMatrix();

        graphics.nextStratum();
        ((HeaderAndFooterLayoutAccessor)screenAccessor.signpreview$getLayout())
                .signpreview$getContentsFrame()
                .visitChildren(child -> child.visitWidgets(widget -> widget.extractRenderState(graphics)));
    }
}
