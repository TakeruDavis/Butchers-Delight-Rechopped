package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.takerudavis.butchers_delight_rechopped.block.carcass.CowCarcassBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.CowHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

public class CowHeadBlock extends AbstractHeadBlock {
    public CowHeadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CowHeadBlockEntity(pos, state);
    }

    @Override
    public void appendHornTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        if (!bet.contains(AbstractCarcassBlock.HORNS_KEY)) {
            bet = new CompoundTag();
            AbstractCarcassBlock.setHorns(bet, CowCarcassBlock.HORN_BONES);
        }
        tooltip.add(CarcassBlockItem.hornTooltip(bet));
    }

    @Override
    public void appendVariantTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        CarcassBlockItem.variantTooltip(ButchersConstants.COW_GEO_ID, bet, tooltip);
    }

    protected static InteractionResult dehorn(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
        if (!(level.getBlockEntity(blockPos) instanceof CowHeadBlockEntity be)) return InteractionResult.PASS;
        return AbstractCarcassBlock.tryDehorn(ButchersConstants.COW_GEO_ID, level, blockPos, blockState,
                player, interactionHand, be, be.getHornData());
    }

    @Override
    protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
        return dehorn(blockState, level, blockPos, player, interactionHand);
    }

    public static class Wall extends AbstractHeadBlock.Wall {
        public Wall(Properties properties) {
            super(properties);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new CowHeadBlockEntity(pos, state);
        }

        @Override
        protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
            return dehorn(blockState, level, blockPos, player, interactionHand);
        }
    }

}
