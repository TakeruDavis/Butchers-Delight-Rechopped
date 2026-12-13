package net.takerudavis.butchers_delight_rechopped.common.compat.Jade;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.HookBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.TanningRackBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.ArrayList;
import java.util.List;

public class CarcassInfoProvider implements IBlockComponentProvider {

    public static final ResourceLocation UID = new ResourceLocation(ButchersConstants.MODID, "carcass_info");

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        ItemStack stack = describedStack(blockAccessor);
        if (stack.isEmpty()) return;

        if (!ItemStack.matches(stack, blockAccessor.getPickedResult()))
            iTooltip.add(stack.getHoverName());

        List<Component> lines = new ArrayList<>();
        stack.getItem().appendHoverText(stack, blockAccessor.getLevel(), lines, TooltipFlag.NORMAL);
        for (Component line : lines) {
            iTooltip.add(line);
        }
    }

    private static ItemStack describedStack(BlockAccessor blockAccessor) {
        ItemStack stack = blockAccessor.getPickedResult();
        if (stack.isEmpty()) return stack;

        Block block = blockAccessor.getBlock();

        if (block instanceof AbstractCarcassBlock) {
            return stack;
        } else if (block instanceof HookBlock) {
            BlockPos below = blockAccessor.getPosition().below();
            BlockState state = blockAccessor.getLevel().getBlockState(below);
            if (state.getBlock() instanceof AbstractCarcassBlock acb)
                return acb.getCloneItemStack(blockAccessor.getLevel(), below, state);

        } else {
            BlockEntity be = blockAccessor.getBlockEntity();
            if (be instanceof AbstractHeadBlockEntity) return stack;
            if (be instanceof RoasterBlockEntity roaster) return roaster.getCarcass();
            if (be instanceof TanningRackBlockEntity tanningRack) return tanningRack.getHide();
        }
        
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

}
