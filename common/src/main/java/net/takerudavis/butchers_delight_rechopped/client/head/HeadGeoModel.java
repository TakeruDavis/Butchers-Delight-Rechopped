package net.takerudavis.butchers_delight_rechopped.client.head;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.WallSkullBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

import java.util.List;

public class HeadGeoModel extends GeoModel<AbstractHeadBlockEntity> {

    @Override public ResourceLocation getModelResource(AbstractHeadBlockEntity head) {
        return new ResourceLocation(ButchersConstants.MODID, "geo/head/" + head.getHeadId() + ".geo.json");
    }

    @Override public ResourceLocation getTextureResource(AbstractHeadBlockEntity head) {
        return head.getTexture();
    }

    @Override public ResourceLocation getAnimationResource(AbstractHeadBlockEntity head) {
        return new ResourceLocation(ButchersConstants.MODID, "animations/head/" + head.getHeadId() + ".json");
    }

    @Override
    public void setCustomAnimations(AbstractHeadBlockEntity animatable, long instanceId, AnimationState<AbstractHeadBlockEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        List<String> hidden = animatable.getHiddenBones();
        for (String name : animatable.getToggleableBones()) {
            getBone(name).ifPresent(bone -> bone.setHidden(hidden.contains(name)));
        }

        float wallTilt = animatable.getWallTilt();
        float nod = animatable.getNodAngle(animationState.getPartialTick());

        getBone("root").ifPresent(bone -> {
            float base = animatable.getBlockState().hasProperty(WallSkullBlock.FACING)
                    ? (float) Math.toRadians(-wallTilt)
                    : bone.getInitialSnapshot().getRotX();
            bone.setRotX(base - (float) Math.toRadians(nod));
        });
    }

}
