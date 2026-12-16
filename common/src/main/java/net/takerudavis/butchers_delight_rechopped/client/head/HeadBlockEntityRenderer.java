package net.takerudavis.butchers_delight_rechopped.client.head;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.effect.BodyDraw;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.client.fur.GoatFurHeadRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.fur.LlamaFurHeadRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.fur.SheepWoolHeadRenderLayer;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import net.takerudavis.butchers_delight_rechopped.client.addon.HeadAddonRenderLayer;

public class HeadBlockEntityRenderer extends GeoBlockRenderer<AbstractHeadBlockEntity> {

    public HeadBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new HeadGeoModel());
        addRenderLayer(new SheepWoolHeadRenderLayer(this));
        addRenderLayer(new LlamaFurHeadRenderLayer(this));
        addRenderLayer(new GoatFurHeadRenderLayer(this));
        addRenderLayer(new HeadAddonRenderLayer(this));
    }

    @Override
    protected void rotateBlock(Direction facing, PoseStack poseStack) {
        BlockState state = animatable.getBlockState();
        int rot = 0;

        if (state.hasProperty(SkullBlock.ROTATION)) {
            rot = state.getValue(SkullBlock.ROTATION);
        }

        if (state.hasProperty(WallSkullBlock.FACING)) {
            Direction dir = state.getValue(WallSkullBlock.FACING);
            float depth = 0.25f + animatable.getWallOffset() / 16f;
            poseStack.translate(-dir.getStepX() * depth, 0.25, -dir.getStepZ() * depth);
            rot = (RotationSegment.convertToSegment(dir) + 8) % 16;
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(-RotationSegment.convertToDegrees(rot)));

        BodyDraw draw = new BodyDraw(poseStack);
        float height = state.hasProperty(WallSkullBlock.FACING) ? 8f : animatable.getHeight();
        draw.setPivot(0f, height / 32f, 0f)
                .render(NameEffectRenderer.get(animatable.getNameEffect()));
    }

}
