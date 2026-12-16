package net.takerudavis.butchers_delight_rechopped.client.fur;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.client.effect.LayerDraw;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;

import java.util.List;

public abstract class AbstractSheepWoolRenderLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

    private static final List<String> PARENT_BONES =
            List.of(Bones.body(), Bones.leg(SheepCarcassBlock.FRONT_LEFT), Bones.leg(SheepCarcassBlock.FRONT_RIGHT), Bones.leg(SheepCarcassBlock.HIND_LEFT), Bones.leg(SheepCarcassBlock.HIND_RIGHT));

    protected AbstractSheepWoolRenderLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    public record SheepWoolContext(
            boolean beheaded,
            ColorDictionary.Entry colorEntry,
            ResourceLocation woolTexture,
            NameEffectRenderer effect,
            int offset
    ) {}

    @Nullable
    protected abstract SheepWoolContext getContext(T animatable);

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        SheepWoolContext ctx = getContext(animatable);
        if (ctx == null) return;

        var model = getGeoModel();

        // reset visibility, BakedGeoModel is shared across instances and visibility from previous renders can carry over
        for (String name : PARENT_BONES) {
            model.getBone(name).ifPresent(bone -> { bone.setHidden(true); bone.setChildrenHidden(false); });
        }
        model.getBone(Bones.head()).ifPresent(bone -> { bone.setHidden(true); bone.setChildrenHidden(false); });

        for (String name : SheepCarcassBlock.WOOL_BONES) {
            boolean hide = name.equals(Bones.wool(Bones.head())) && ctx.beheaded();
            model.getBone(name).ifPresent(bone -> bone.setHidden(hide));
        }

        int woolLight = LightTexture.pack(
                Math.max(LightTexture.block(packedLight), ctx.colorEntry().luminosity()),
                LightTexture.sky(packedLight));

        LayerDraw<T> draw = new LayerDraw<>(getRenderer(), bakedModel, animatable, poseStack, bufferSource, partialTick, packedOverlay);

        draw.setTexture(ctx.woolTexture())
                .setTint(ctx.colorEntry.rgb())
                .setLight(woolLight)
                .setPhase(ctx.offset)
                .render(ctx.effect());

        for (String name : PARENT_BONES) {
            model.getBone(name).ifPresent(bone -> bone.setHidden(false));
        }

        model.getBone(Bones.head()).ifPresent(bone -> bone.setHidden(ctx.beheaded()));

        for (String name : SheepCarcassBlock.WOOL_BONES) {
            model.getBone(name).ifPresent(bone -> bone.setHidden(true));
        }
    }
}
