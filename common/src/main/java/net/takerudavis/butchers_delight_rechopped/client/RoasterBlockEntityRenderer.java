package net.takerudavis.butchers_delight_rechopped.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.client.effect.BodyDraw;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.block.IRoastableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.RoasterBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

import net.takerudavis.butchers_delight_rechopped.client.carcass.CarcassGeoModel;
import net.takerudavis.butchers_delight_rechopped.client.carcass.CarcassOverlayLayer;
import net.takerudavis.butchers_delight_rechopped.client.carcass.RoasterCarcassGeoModel;
import net.takerudavis.butchers_delight_rechopped.client.addon.RoasterAddonRenderLayer;

public class RoasterBlockEntityRenderer extends GeoBlockRenderer<RoasterBlockEntity> {

    private static final float SPIT_HEIGHT = 8.5f / 16f;

    public RoasterBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new RoasterCarcassGeoModel());
        addRenderLayer(new CarcassOverlayLayer<>(this));
        addRenderLayer(new RoasterAddonRenderLayer(this));
        CarcassDictionary.getAll().forEach(block -> block.attachRoasterRenderLayers(this));
    }

    @Override
    public void render(RoasterBlockEntity animatable, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!animatable.hasCarcass()) return;

        var carcassItem = animatable.getCarcass().getItem();
        if (!(carcassItem instanceof BlockItem bi) || !(bi.getBlock() instanceof AbstractCarcassBlock acb)) return;

        this.animatable = animatable;

        if (CarcassGeoModel.hasGeoModel(acb.getGeoId())) {
            defaultRender(poseStack, animatable, bufferSource, null, null, 0, partialTick, packedLight);
        } else if (acb instanceof IRoastableCarcassBlock) {
            // Vanilla fallback: render block model rotated to match roaster facing
            BlockState state = acb.defaultBlockState()
                    .setValue(AbstractCarcassBlock.FACING, animatable.getBlockState().getValue(RoasterBlock.FACING));
            poseStack.pushPose();
            poseStack.translate(0.5, 0, 0.5);
            rotateBlock(getFacing(animatable), poseStack);
            poseStack.translate(-0.5, 0, -0.5);
            Minecraft.getInstance().getBlockRenderer()
                    .renderSingleBlock(state, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
    }

    @Override
    protected void rotateBlock(Direction facing, PoseStack poseStack) {
        super.rotateBlock(facing, poseStack);

        BodyDraw draw = new BodyDraw(poseStack);
        draw.setPivot(0f, SPIT_HEIGHT, 0f)
                .render(NameEffectRenderer.get(CarcassBlockItem.getCarcassData(animatable.getCarcass())
                        .getString(AbstractCarcassBlock.NAME_EFFECT_KEY)));
    }

    @Override
    protected Direction getFacing(RoasterBlockEntity block) {
        return block.getBlockState().getValue(RoasterBlock.FACING).getCounterClockWise();
    }
}
