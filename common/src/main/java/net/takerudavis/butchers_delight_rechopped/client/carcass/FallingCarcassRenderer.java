package net.takerudavis.butchers_delight_rechopped.client.carcass;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.entity.FallingCarcassEntity;

public class FallingCarcassRenderer extends FallingBlockRenderer {

    public FallingCarcassRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FallingBlockEntity entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
        if (!(entity instanceof FallingCarcassEntity falling)) return;

        CarcassBlockEntity carcass = falling.getRenderCarcass();
        var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(carcass);
        if (renderer == null) return;

        poseStack.pushPose();
        poseStack.translate(-0.5, 0, -0.5);
        renderer.render(carcass, partialTick, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

}
