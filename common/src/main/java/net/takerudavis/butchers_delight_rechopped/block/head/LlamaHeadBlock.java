package net.takerudavis.butchers_delight_rechopped.block.head;

import org.jetbrains.annotations.Nullable;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.LlamaHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.carcass.LlamaCarcassBlockItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LlamaHeadBlock extends AbstractHeadBlock {
    public LlamaHeadBlock(Properties properties) {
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
        return new LlamaHeadBlockEntity(pos, state);
    }

    @Override
    public void appendVariantTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        String variant = bet.contains(LlamaCarcassBlock.VARIANT_KEY)
                ? bet.getString(LlamaCarcassBlock.VARIANT_KEY)
                : LlamaCarcassBlock.DEFAULT_VARIANT.toString();
        String colorId = bet.contains(LlamaCarcassBlock.WOOL_COLOR_KEY)
                ? bet.getString(LlamaCarcassBlock.WOOL_COLOR_KEY)
                : null;
        tooltip.add(LlamaCarcassBlockItem.variantLine(variant, colorId));
    }

    protected static void syncLight(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (!(level.getBlockEntity(pos) instanceof LlamaHeadBlockEntity be)) return;
        int lum = ColorDictionary.getColorEntry(be.getWoolColor()).luminosity();
        if (state.getValue(ColorDictionary.LIGHT) != lum) {
            level.setBlock(pos, state.setValue(ColorDictionary.LIGHT, lum), Block.UPDATE_ALL);
        }
    }

    public static InteractionResult applyDye(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String colorId = ColorDictionary.fromDye(stack.getItem());
        if (colorId == null) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof LlamaHeadBlockEntity be) || be.getWoolColor().equals(colorId)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            be.setWoolColor(colorId);
            be.setVariant(LlamaCarcassBlock.DYED_LLAMA.toString());
            if (!player.isCreative()) stack.shrink(1);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            syncLight(level, pos, state);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
        return applyDye(blockState, level, blockPos, player, interactionHand);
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
            return new LlamaHeadBlockEntity(pos, state);
        }

        @Override
        protected InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
            return applyDye(blockState, level, blockPos, player, interactionHand);
        }
    }

}
