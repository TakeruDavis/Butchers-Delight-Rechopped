package net.takerudavis.butchers_delight_rechopped.client.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;

public class CarcassItemGeoModel extends CarcassGeoModel<CarcassBlockItem> {

    ItemStack currentStack = ItemStack.EMPTY;

    @Override
    protected String getGeoId(CarcassBlockItem item) {
        return ((AbstractCarcassBlock) item.getBlock()).getGeoId();
    }

    @Override
    public void setCustomAnimations(CarcassBlockItem animatable, long instanceId, AnimationState<CarcassBlockItem> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        if (!(animatable.getBlock() instanceof AbstractCarcassBlock carcassBlock)) return;

        ItemStack stack = animationState.getData(DataTickets.ITEMSTACK);
        BlockState state = AbstractCarcassBlock.applyBlockStateTag(
                carcassBlock.defaultBlockState(),
                stack.getTagElement("BlockStateTag")
        );

        CompoundTag carcassData = CarcassBlockItem.getCarcassData(stack);
        applyBoneVisibility(carcassBlock, state, carcassData);
    }

    @Override
    public @Nullable ResourceLocation getOverlayResource(CarcassBlockItem item) {
        if (currentStack.isEmpty() || !(item.getBlock() instanceof AbstractCarcassBlock acb)) return null;
        BlockState state = AbstractCarcassBlock.applyBlockStateTag(
                acb.defaultBlockState(), currentStack.getTagElement("BlockStateTag"));
        return acb.getOverlay(state,CarcassBlockItem.getCarcassData(currentStack));
    }

    @Override
    public ResourceLocation getTextureResource(CarcassBlockItem item) {
        if (currentStack.isEmpty() || !(item.getBlock() instanceof AbstractCarcassBlock acb)) return super.getTextureResource(item);
        BlockState state = AbstractCarcassBlock.applyBlockStateTag(
                acb.defaultBlockState(), currentStack.getTagElement("BlockStateTag"));
        return acb.getTexture(state, CarcassBlockItem.getCarcassData(currentStack));
    }

}
