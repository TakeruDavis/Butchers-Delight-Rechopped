package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.SheepHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.ItemTooltipProvider;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.carcass.SheepCarcassBlockItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class SheepHeadBlock extends SkullBlock implements ItemTooltipProvider {
    public SheepHeadBlock(Properties properties) {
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
        syncLight(level, pos, state);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SheepHeadBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void appendItemTooltip(ItemStack stack, List<Component> tooltip) {
        CompoundTag bet = stack.getTagElement("BlockEntityTag");
        String colorId = bet != null && bet.contains(SheepCarcassBlock.WOOL_COLOR_KEY)
                ? bet.getString(SheepCarcassBlock.WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();

        boolean rainbow = bet != null && bet.contains(SheepCarcassBlock.RAINBOW_MODE) &&
                bet.getBoolean(SheepCarcassBlock.RAINBOW_MODE);
        tooltip.add(SheepCarcassBlockItem.woolLine(colorId, rainbow));
    }

    @Override
    public void appendVariantTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        CarcassBlockItem.variantTooltip("sheep", bet, tooltip);
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
    }

    protected static void syncLight(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (!(level.getBlockEntity(pos) instanceof SheepHeadBlockEntity be)) return;
        int lum = ColorDictionary.getColorEntry(be.getWoolColor()).luminosity();
        if (state.getValue(ColorDictionary.LIGHT) != lum) {
            level.setBlock(pos, state.setValue(ColorDictionary.LIGHT, lum), Block.UPDATE_ALL);
        }
    }

    public static InteractionResult applyDye(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String colorId = ColorDictionary.fromDye(stack.getItem());
        if (colorId == null) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof SheepHeadBlockEntity be) || Objects.equals(be.getWoolColor(), colorId)) {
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

    @Override
    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        InteractionResult result = applyDye(blockState, level, blockPos, player, interactionHand);
        if (result != InteractionResult.PASS) return result;
        if (level.getBlockEntity(blockPos) instanceof AbstractHeadBlockEntity be) {
            InteractionResult addonResult = be.tryAddons(player, interactionHand);
            if (addonResult != InteractionResult.PASS) return addonResult;
        }
        return super.use(blockState, level, blockPos, player, interactionHand, blockHitResult);
    }
}
