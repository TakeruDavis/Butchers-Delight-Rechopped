package net.takerudavis.butchers_delight_rechopped.client.effect;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class LayerDraw<T extends GeoAnimatable> extends ModelDraw {

    private final BakedGeoModel model;
    private final GeoRenderer<T> renderer;
    private final T animatable;

    public LayerDraw(GeoRenderer<T> renderer, BakedGeoModel model, T animatable, PoseStack poseStack, MultiBufferSource buffers, float partialTick, int overlay) {
        super(poseStack, buffers, partialTick, overlay);
        this.model = model;
        this.renderer = renderer;
        this.animatable = animatable;
    }

    protected void draw() {
        RenderType type = RenderType.entityCutoutNoCull(getTexture());
        float[] rgb = getTint();
        renderer.reRender(model, getPoseStack(), getBuffers(), animatable, type, getBuffers().getBuffer(type),
                getPartialTick(), getLight(), getOverlay(), rgb[0], rgb[1], rgb[2], 1f);
    }

    @Override
    public void rotate(Quaternionf rotation) {} //already follows BodyDraw

}
