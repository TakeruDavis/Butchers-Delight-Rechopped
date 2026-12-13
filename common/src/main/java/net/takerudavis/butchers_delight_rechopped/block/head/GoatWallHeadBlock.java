package net.takerudavis.butchers_delight_rechopped.block.head;

import org.jetbrains.annotations.Nullable;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.GoatHeadBlockEntity;
import org.jetbrains.annotations.NotNull;

public class GoatWallHeadBlock extends WallSkullBlock {
    public GoatWallHeadBlock(Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ColorDictionary.LIGHT);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        GoatHeadBlock.syncLight(level, pos, state);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GoatHeadBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        InteractionResult dyeResult = GoatHeadBlock.applyDye(blockState, level, blockPos, player, interactionHand);
        if (dyeResult != InteractionResult.PASS) return dyeResult;
        if (level.getBlockEntity(blockPos) instanceof GoatHeadBlockEntity be) {
            InteractionResult result = AbstractCarcassBlock.tryDehorn("goat", level, blockPos, blockState, player, interactionHand, be, be.getHornData());
            if (result != InteractionResult.PASS) return result;
        }
        if (level.getBlockEntity(blockPos) instanceof AbstractHeadBlockEntity be) {
            InteractionResult addonResult = be.tryAddons(player, interactionHand);
            if (addonResult != InteractionResult.PASS) return addonResult;
        }
        return super.use(blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
    }

}
