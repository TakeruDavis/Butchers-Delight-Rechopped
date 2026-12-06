package net.takerudavis.butchers_delight_rechopped.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.takerudavis.butchers_delight_rechopped.block.TanningRackBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.TanningRackBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.carcass.SheepCarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractFurItem;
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
        ItemStack stack = blockEntity.getHide();
        if (!(stack.getItem() instanceof AbstractHideItem hide)) return;
        BakedModel model = MODEL_LOOKUP.apply(hide.getRackModel());
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0D, 0.5f);
        poseStack.mulPose(
                Axis.YN.rotationDegrees(blockEntity.getBlockState().getValue(TanningRackBlock.FACING).getOpposite().toYRot())
        );
        poseStack.translate(-0.5f, 0.0D, -0.5f);

        Level level = blockEntity.getLevel();
        long time = level != null ? level.getGameTime() : 0;

        float[] rgb = hide instanceof AbstractFurItem<?> fur
                ? (fur.isRainbow(stack) ? SheepCarcassBlockItem.rainbowTick((int) time, partialTick, blockEntity.getBlockPos().hashCode()) : fur.getRackTint(stack))
                : new float[] {1f, 1f, 1f};

        int rackLight = hide instanceof AbstractFurItem<?> fur
                ? LightTexture.pack(Math.max(LightTexture.block(packedLight), fur.getRackLuminosity(stack)), LightTexture.sky(packedLight))
                : packedLight;

        modelRenderer.renderModel(
                poseStack.last(), multiBufferSource.getBuffer(RenderType.cutout()), blockEntity.getBlockState(), model,
                rgb[0], rgb[1], rgb[2], rackLight, packedOverlay
        );
        poseStack.popPose();
    }

}
