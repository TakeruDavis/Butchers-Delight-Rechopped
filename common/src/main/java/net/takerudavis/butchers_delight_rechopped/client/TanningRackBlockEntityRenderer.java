package net.takerudavis.butchers_delight_rechopped.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.block.TanningRackBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.TanningRackBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractHideItem;

import java.util.function.Function;

public class TanningRackBlockEntityRenderer implements BlockEntityRenderer<TanningRackBlockEntity> {

    public static Function<ResourceLocation, BakedModel> MODEL_LOOKUP;

    final private ModelBlockRenderer modelRenderer;

    public TanningRackBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
         modelRenderer = context.getBlockRenderDispatcher().getModelRenderer();
    }

    @Override
    public void render(TanningRackBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, int packedOverlay) {
        if (!blockEntity.hasHide()) return;
        if (!(blockEntity.getHide().getItem() instanceof AbstractHideItem hide)) return;
        BakedModel model = MODEL_LOOKUP.apply(hide.getRackModel());
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0D, 0.5f);
        poseStack.mulPose(
                Axis.YN.rotationDegrees(blockEntity.getBlockState().getValue(TanningRackBlock.FACING).getOpposite().toYRot())
        );
        poseStack.translate(-0.5f, 0.0D, -0.5f);
        modelRenderer.renderModel(poseStack.last(), multiBufferSource.getBuffer(RenderType.cutout()),
                blockEntity.getBlockState(), model, 1f, 1f, 1f, packedLight, packedOverlay);
        poseStack.popPose();
    }

}
