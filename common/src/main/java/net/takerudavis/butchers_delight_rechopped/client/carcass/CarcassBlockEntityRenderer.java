package net.takerudavis.butchers_delight_rechopped.client.carcass;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.client.effect.BodyDraw;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.addon.AddonRenderLayer;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

import com.mojang.blaze3d.vertex.PoseStack;

public class CarcassBlockEntityRenderer extends GeoBlockRenderer<CarcassBlockEntity> {

    public CarcassBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new PlacedCarcassGeoModel());
        addRenderLayer(new CarcassOverlayLayer<>(this));
        CarcassDictionary.getAll().forEach(block -> block.attachBlockRenderLayers(this));
        addRenderLayer(new AddonRenderLayer(this));
    }

    @Override
    public void render(CarcassBlockEntity animatable, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!(animatable.getBlockState().getBlock() instanceof AbstractCarcassBlock carcassBlock)
                || !CarcassGeoModel.hasGeoModel(carcassBlock.getGeoId())) {
            return;
        }
        this.animatable = animatable;
        defaultRender(poseStack, animatable, bufferSource, null, null, 0, partialTick, packedLight);
    }

    @Override
    protected void rotateBlock(Direction facing, PoseStack poseStack) {
        super.rotateBlock(facing, poseStack);

        BlockState state = animatable.getBlockState();
        if (!(state.getBlock() instanceof AbstractCarcassBlock carcass)) return;

        BodyDraw draw = new BodyDraw(poseStack);
        draw.setPivot(0f, carcass.getHeight(state) / 32f, 0f)
                .render(NameEffectRenderer.get(animatable.getCarcassData().getString(AbstractCarcassBlock.NAME_EFFECT_KEY)));
    }

    @Override
    protected Direction getFacing(CarcassBlockEntity block) {
        return block.getBlockState().getValue(AbstractCarcassBlock.FACING);
    }
}
