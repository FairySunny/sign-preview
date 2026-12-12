package com.fairysunny.mc.signpreview.hud;

import com.fairysunny.mc.signpreview.SignPreview;
import com.fairysunny.mc.signpreview.mixin.LocalPlayerAccessor;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class PreviewHud implements HudElement {
    private final Minecraft minecraft;
    private final SignPreviewHud signPreviewHud;
    private final ItemFrameMapPreviewHud itemFrameMapPreviewHud;
    private float tickDelta;

    public PreviewHud(Minecraft minecraft) {
        this.minecraft = minecraft;
        signPreviewHud = new SignPreviewHud(minecraft);
        itemFrameMapPreviewHud = new ItemFrameMapPreviewHud(minecraft);
        tickDelta = 1F;
    }

    @Override
    public void update(DeltaTracker deltaTracker) {
        tickDelta = deltaTracker.getGameTimeDeltaPartialTick(true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        if (!SignPreview.KEY_BINDING_PREVIEW.isDown()) return;

        var camera = minecraft.getCameraEntity();
        var level = minecraft.level;
        if (camera == null || level == null) return;
        double maxDistance = SignPreview.CONFIG.maxPreviewDistance;
        maxDistance = Double.isNaN(maxDistance) ? 0.0 : Math.clamp(maxDistance, 0.0, 128.0);

        var hitResult = LocalPlayerAccessor.signpreview$invokePick(camera, maxDistance, maxDistance, tickDelta);

        switch (hitResult.getType()) {
            case BLOCK:
                var blockEntity = level.getBlockEntity(((BlockHitResult)hitResult).getBlockPos());
                if (blockEntity instanceof SignBlockEntity signBlockEntity) {
                    var slot = getSignSlotCameraIsFacing(camera, signBlockEntity, tickDelta);
                    signPreviewHud.render(graphics, signBlockEntity, slot);
                }
                break;
            case ENTITY:
                var entity = ((EntityHitResult)hitResult).getEntity();
                if (entity instanceof ItemFrame itemFrame) {
                    var mapId = itemFrame.getFramedMapId(itemFrame.getItem());
                    if (mapId != null) {
                        itemFrameMapPreviewHud.render(graphics, mapId);
                    }
                }
                break;
        }
    }

    private static SignTextSlot getSignSlotCameraIsFacing(Entity camera, SignBlockEntity sign, float tickDelta) {
        var cameraPos = camera.getEyePosition(tickDelta);

        // SignBlockEntity.getSlotPlayerIsFacing
        if (sign.getBlockState().getBlock() instanceof SignBlock signBlock) {
            var vec3 = signBlock.getSignHitboxCenterPosition(sign.getBlockState());
            double d = cameraPos.x - (sign.getBlockPos().getX() + vec3.x);
            double e = cameraPos.z - (sign.getBlockPos().getZ() + vec3.z);
            float f = signBlock.getYRotationDegrees(sign.getBlockState());
            float g = (float)(Mth.atan2(e, d) * (180F / (float)Math.PI)) - 90F;
            return Mth.degreesDifferenceAbs(f, g) <= 90F ? SignTextSlot.FRONT : SignTextSlot.BACK;
        }
        return SignTextSlot.FRONT;
    }
}
