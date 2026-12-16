package net.takerudavis.butchers_delight_rechopped.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.TanningRackBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.TanningRackBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.effect.BlockDraw;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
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

        float[] rgb = hide instanceof AbstractFurItem<?> fur
                ? fur.getRackTint(stack)
                : new float[] {1f, 1f, 1f};

        int rackLight = hide instanceof AbstractFurItem<?> fur
                ? LightTexture.pack(Math.max(LightTexture.block(packedLight), fur.getRackLuminosity(stack)), LightTexture.sky(packedLight))
                : packedLight;

        new BlockDraw(modelRenderer, model, blockEntity.getBlockState(), poseStack, multiBufferSource, partialTick, packedOverlay)
                .setTint(rgb)
                .setLight(rackLight)
                .setPhase(blockEntity.getBlockPos().hashCode())
                .setAxis(Axis.XP)
                .setPivot(0.5f, 0.39f, 0.354f)
                .render(NameEffectRenderer.get(hide.getNameEffect(stack)));

        poseStack.popPose();
    }

}
