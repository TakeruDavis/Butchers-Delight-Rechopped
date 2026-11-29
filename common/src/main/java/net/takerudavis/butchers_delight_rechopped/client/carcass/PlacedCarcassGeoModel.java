package net.takerudavis.butchers_delight_rechopped.client.carcass;

import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimationState;

public class PlacedCarcassGeoModel extends CarcassGeoModel<CarcassBlockEntity> {

    @Override
    protected String getGeoId(CarcassBlockEntity be) {
        return ((AbstractCarcassBlock) be.getBlockState().getBlock()).getGeoId();
    }

    @Override
    public void setCustomAnimations(CarcassBlockEntity animatable, long instanceId, AnimationState<CarcassBlockEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        if (!(animatable.getBlockState().getBlock() instanceof AbstractCarcassBlock carcassBlock)) return;
        applyBoneVisibility(carcassBlock, animatable.getBlockState(), animatable.getCarcassData());
    }

    @Override
    public @Nullable ResourceLocation getOverlayResource(CarcassBlockEntity be) {
        if (be.getBlockState().getBlock() instanceof AbstractCarcassBlock acb) {
            return acb.getOverlay(be.getBlockState(), be.getCarcassData());
        }
        return null;
    }

    @Override
    public ResourceLocation getTextureResource(CarcassBlockEntity be) {
        if (be.getBlockState().getBlock() instanceof AbstractCarcassBlock acb) {
            return acb.getTexture(be.getBlockState(), be.getCarcassData());
        }
        return super.getTextureResource(be);
    }

}
