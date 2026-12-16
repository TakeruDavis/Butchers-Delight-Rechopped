package net.takerudavis.butchers_delight_rechopped.block.head;

import org.jetbrains.annotations.Nullable;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.item.DyeColor;
import net.takerudavis.butchers_delight_rechopped.item.carcass.SheepCarcassBlockItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.GoatHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

import java.util.List;

public class GoatHeadBlock extends AbstractHeadBlock {
    public GoatHeadBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ColorDictionary.LIGHT);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        syncLight(level, pos, state);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GoatHeadBlockEntity(pos, state);
    }

    @Override
    public void appendWoolTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        String colorId = bet.contains(AbstractCarcassBlock.WOOL_COLOR_KEY)
                ? bet.getString(AbstractCarcassBlock.WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();

        tooltip.add(SheepCarcassBlockItem.woolLine(colorId));
    }

    @Override
    public void appendHornTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        if (!bet.contains(AbstractCarcassBlock.HORNS_KEY)) {
            bet = new CompoundTag();
            AbstractCarcassBlock.setHorns(bet, GoatCarcassBlock.HORN_BONES);
        }
        tooltip.add(CarcassBlockItem.hornTooltip(bet));
    }

    protected static void syncLight(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (!(level.getBlockEntity(pos) instanceof GoatHeadBlockEntity be)) return;
        int lum = GoatCarcassBlock.headLight(ColorDictionary.getColorEntry(be.getWoolColor()).luminosity());
        if (state.getValue(ColorDictionary.LIGHT) != lum) {
            level.setBlock(pos, state.setValue(ColorDictionary.LIGHT, lum), Block.UPDATE_ALL);
        }
    }

    public static InteractionResult applyDye(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String colorId = ColorDictionary.fromDye(stack.getItem());
        if (colorId == null) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof GoatHeadBlockEntity be) || be.getWoolColor().equals(colorId)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            be.setWoolColor(colorId);
            if (!player.isCreative()) stack.shrink(1);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            syncLight(level, pos, state);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    protected static InteractionResult dehorn(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
        if (!(level.getBlockEntity(blockPos) instanceof GoatHeadBlockEntity be)) return InteractionResult.PASS;
        return AbstractCarcassBlock.tryDehorn(ButchersConstants.GOAT_GEO_ID, level, blockPos, blockState,
                player, interactionHand, be, be.getHornData());
    }

    @Override
    protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
        InteractionResult result = applyDye(blockState, level, blockPos, player, interactionHand);
        if (result != InteractionResult.PASS) return result;
        return dehorn(blockState, level, blockPos, player, interactionHand);
    }

    public static class Wall extends AbstractHeadBlock.Wall {
        public Wall(Properties properties) {
            super(properties);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(ColorDictionary.LIGHT);
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
            super.setPlacedBy(level, pos, state, placer, stack);
            syncLight(level, pos, state);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new GoatHeadBlockEntity(pos, state);
        }

        @Override
        protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
            InteractionResult result = applyDye(blockState, level, blockPos, player, interactionHand);
            if (result != InteractionResult.PASS) return result;
            return dehorn(blockState, level, blockPos, player, interactionHand);
        }
    }

}
