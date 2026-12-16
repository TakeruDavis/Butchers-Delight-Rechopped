package net.takerudavis.butchers_delight_rechopped.client.fur;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public abstract class AbstractLlamaFurRenderLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

    private static final ResourceLocation FUR_MASK =
            new ResourceLocation(ButchersConstants.MODID, "textures/block/carcass/llama/fur_mask.png");

    protected AbstractLlamaFurRenderLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    public record LlamaFurContext(ColorDictionary.Entry colorEntry) {}

    @Nullable
    protected abstract LlamaFurContext getContext(T animatable);

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        LlamaFurContext ctx = getContext(animatable);
        if (ctx == null) return;

        float[] rgb = ctx.colorEntry().rgb();

        RenderType furRenderType = RenderType.entityCutoutNoCull(FUR_MASK);
        int woolLight = LightTexture.pack(
                Math.max(LightTexture.block(packedLight), ctx.colorEntry().luminosity()),
                LightTexture.sky(packedLight)
        );
        getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, furRenderType,
                bufferSource.getBuffer(furRenderType), partialTick, woolLight, packedOverlay,
                rgb[0], rgb[1], rgb[2], 1.0f);
    }
}
