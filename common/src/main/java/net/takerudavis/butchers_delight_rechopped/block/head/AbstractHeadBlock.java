package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.ItemTooltipProvider;
import org.jetbrains.annotations.NotNull;


abstract public class AbstractHeadBlock extends SkullBlock implements ItemTooltipProvider {

    protected AbstractHeadBlock(Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
    }

    protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        InteractionResult result = interact(blockState, level, blockPos, player, interactionHand);
        if (result != InteractionResult.PASS) return result;
        if (level.getBlockEntity(blockPos) instanceof AbstractHeadBlockEntity be) {
            InteractionResult addonResult = be.tryAddons(player, interactionHand);
            if (addonResult != InteractionResult.PASS) return addonResult;
        }
        return super.use(blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    public abstract static class Wall extends WallSkullBlock {
        protected Wall(Properties properties) {
            super(SkullBlock.Types.PLAYER, properties);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.ENTITYBLOCK_ANIMATED;
        }

        @Override
        public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
            return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
        }

        protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
            return InteractionResult.PASS;
        }

        @Override
        public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
            InteractionResult result = interact(blockState, level, blockPos, player, interactionHand);
            if (result != InteractionResult.PASS) return result;
            if (level.getBlockEntity(blockPos) instanceof AbstractHeadBlockEntity be) {
                InteractionResult addonResult = be.tryAddons(player, interactionHand);
                if (addonResult != InteractionResult.PASS) return addonResult;
            }
            return super.use(blockState, level, blockPos, player, interactionHand, blockHitResult);
        }

    }

}
