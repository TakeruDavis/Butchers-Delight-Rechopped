package net.takerudavis.butchers_delight_rechopped.client.effect;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

public class BlockDraw extends ModelDraw {

    private final ModelBlockRenderer renderer;
    private final BlockState state;
    private final BakedModel model;

    public BlockDraw(ModelBlockRenderer renderer, BakedModel model, BlockState state, PoseStack poseStack, MultiBufferSource buffers, float partialTick, int overlay) {
        super(poseStack, buffers, partialTick, overlay);
        this.renderer = renderer;
        this.state = state;
        this.model = model;
    }

    @Override
    protected void draw() {
        float[] rgb = getTint();
        renderer.renderModel(getPoseStack().last(), getBuffers().getBuffer(RenderType.cutout()), state, model,
                rgb[0], rgb[1], rgb[2], getLight(), getOverlay());
    }

}
