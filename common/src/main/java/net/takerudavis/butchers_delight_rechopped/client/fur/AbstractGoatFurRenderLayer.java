package net.takerudavis.butchers_delight_rechopped.client.fur;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractGoatFurRenderLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

    protected AbstractGoatFurRenderLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    public record GoatFurContext(ColorDictionary.Entry colorEntry, List<String> furBones) {}

    @Nullable
    protected abstract GoatFurContext getContext(T animatable);

    private record BoneState(GeoBone bone, boolean hidden, boolean childrenHidden) {}

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        GoatFurContext ctx = getContext(animatable);
        if (ctx == null || ctx.furBones().isEmpty()) return;

        // save visibility, BakedGeoModel is shared across instances and the fur pass would leave other bones hidden
        List<BoneState> saved = new ArrayList<>();
        for (GeoBone bone : bakedModel.topLevelBones()) isolate(bone, ctx.furBones(), saved);

        float[] rgb = ctx.colorEntry().rgb();
        RenderType furRenderType = RenderType.entityCutoutNoCull(getTextureResource(animatable));
        int woolLight = LightTexture.pack(
                Math.max(LightTexture.block(packedLight), ctx.colorEntry().luminosity()),
                LightTexture.sky(packedLight)
        );
        getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, furRenderType,
                bufferSource.getBuffer(furRenderType), partialTick, woolLight, packedOverlay,
                rgb[0], rgb[1], rgb[2], 1.0f);

        for (BoneState s : saved) {
            s.bone().setHidden(s.hidden());
            s.bone().setChildrenHidden(s.childrenHidden());
        }
    }

    private static void isolate(GeoBone bone, List<String> furBones, List<BoneState> saved) {
        saved.add(new BoneState(bone, bone.isHidden(), bone.isHidingChildren()));
        bone.setHidden(!furBones.contains(bone.getName()));
        bone.setChildrenHidden(false);
        for (GeoBone child : bone.getChildBones()) isolate(child, furBones, saved);
    }
}
