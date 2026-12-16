package net.takerudavis.butchers_delight_rechopped.client.addon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.common.dict.ModelAddon;
import net.takerudavis.butchers_delight_rechopped.common.dict.ModelAddonDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtils;


public abstract class AbstractAddonRenderLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

    public record AddonContext(String target, ListTag addons) {}

    public AbstractAddonRenderLayer(GeoRenderer<T> entityRendererIn) {
        super(entityRendererIn);
    }

    @Nullable
    protected abstract AddonContext getContext(T animatable);

    @Override
    public void renderForBone(PoseStack poseStack, T animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (bone.isHidden()) return;

        AddonContext ctx = getContext(animatable);
        if (ctx == null) return;

        for (Tag tag : ctx.addons()) {
            if (!(tag instanceof CompoundTag entry)) continue;

            ResourceLocation id =  ResourceLocation.tryParse(entry.getString("Id"));
            if (id == null) continue;

            ModelAddon<?> addon = ModelAddonDictionary.getAddonsFor(ctx.target()).get(id);
            if (addon == null || !addon.attachBone().equals(bone.getName())) continue;

            BakedGeoModel model = GeckoLibCache.getBakedModels().get(addon.model());
            if (model == null) continue;

            CompoundTag data = entry.getCompound("Data");
            for (String hiddenBone : addon.hiddenBones(data))
                model.getBone(hiddenBone).ifPresent(b -> b.setHidden(true));

            poseStack.pushPose();
            RenderUtils.translateToPivotPoint(poseStack, bone);
            VertexConsumer addonBuffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(addon.texture(data)));

            for (GeoBone top : model.topLevelBones()) {
                getRenderer().renderRecursively(poseStack, animatable, top, renderType,
                bufferSource, addonBuffer, true, partialTick, packedLight, packedOverlay, 1, 1, 1, 1);
            }

            poseStack.popPose();
            for (String hiddenBone : addon.hiddenBones(data))
                model.getBone(hiddenBone).ifPresent(b -> b.setHidden(false));

            bufferSource.getBuffer(renderType);
        }
    }
}
