package net.takerudavis.butchers_delight_rechopped.client.carcass;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.HashMap;
import java.util.Map;

public class CarcassOverlayLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

    private static final Map<ResourceLocation, Boolean> EXISTS = new HashMap<>();

    public CarcassOverlayLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        if (!(getGeoModel() instanceof CarcassGeoModel<T> model)) return;

        ResourceLocation overlay = model.getOverlayResource(animatable);

        if (overlay == null) return;

        if (!EXISTS.computeIfAbsent(overlay, t -> Minecraft.getInstance().getResourceManager().getResource(t).isPresent())) return;

        RenderType overlayType = RenderType.entityTranslucent(overlay);
        getRenderer().reRender(
                bakedModel, poseStack, bufferSource, animatable, overlayType,
                bufferSource.getBuffer(overlayType), partialTick, packedLight, packedOverlay,
                1f, 1f, 1f, 1f
        );

    }
}
