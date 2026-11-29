package net.takerudavis.butchers_delight_rechopped.client.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimationState;

public class RoasterCarcassGeoModel extends CarcassGeoModel<RoasterBlockEntity> {

    @Override
    protected String getGeoId(RoasterBlockEntity be) {
        if (be.getCarcass().getItem() instanceof BlockItem bi
                && bi.getBlock() instanceof AbstractCarcassBlock acb) {
            return acb.getGeoId();
        }
        return null;
    }

    @Override
    public void setCustomAnimations(RoasterBlockEntity animatable, long instanceId, AnimationState<RoasterBlockEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        if (!animatable.hasCarcass()) return;
        ItemStack stack = animatable.getCarcass();
        if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof AbstractCarcassBlock acb)) return;
        CompoundTag carcassData = CarcassBlockItem.getCarcassData(stack);
        applyBoneVisibility(acb, resolveState(stack, acb), carcassData);
    }

    @Override
    public @Nullable ResourceLocation getOverlayResource(RoasterBlockEntity be) {
        if (!be.hasCarcass()) return null;
        ItemStack stack = be.getCarcass();
        if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof AbstractCarcassBlock acb)) return null;
        return acb.getOverlay(resolveState(stack, acb), CarcassBlockItem.getCarcassData(stack));
    }

    @Override
    public ResourceLocation getTextureResource(RoasterBlockEntity be) {
        if (!be.hasCarcass()) return super.getTextureResource(be);
        ItemStack stack = be.getCarcass();
        if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof AbstractCarcassBlock acb)) return super.getTextureResource(be);
        return acb.getTexture(resolveState(stack, acb), CarcassBlockItem.getCarcassData(stack));
    }

    private static BlockState resolveState(ItemStack stack, AbstractCarcassBlock acb) {
        return AbstractCarcassBlock.applyBlockStateTag(acb.defaultBlockState(), stack.getTagElement("BlockStateTag"));
    }
}
