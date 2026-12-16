package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.PigHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PigHeadBlock extends AbstractHeadBlock {
    public PigHeadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PigHeadBlockEntity(pos, state);
    }

    @Override
    public void appendVariantTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        CarcassBlockItem.variantTooltip(ButchersConstants.PIG_GEO_ID, bet, tooltip);
    }

    public static class Wall extends AbstractHeadBlock.Wall {
        public Wall(Properties properties) {
            super(properties);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new PigHeadBlockEntity(pos, state);
        }
    }

}
