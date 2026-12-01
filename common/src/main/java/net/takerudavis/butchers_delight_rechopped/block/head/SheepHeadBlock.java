package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.SheepHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.ItemTooltipProvider;
import net.takerudavis.butchers_delight_rechopped.item.carcass.SheepCarcassBlockItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SheepHeadBlock extends SkullBlock implements ItemTooltipProvider {
    public SheepHeadBlock(Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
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
        int id = bet != null && bet.contains(SheepCarcassBlock.WOOL_COLOR_KEY)
                ? bet.getInt(SheepCarcassBlock.WOOL_COLOR_KEY) : DyeColor.WHITE.getId();

        boolean rainbow = bet != null && bet.contains(SheepCarcassBlock.RAINBOW_MODE) &&
                bet.getBoolean(SheepCarcassBlock.RAINBOW_MODE);
        tooltip.add(SheepCarcassBlockItem.woolLine(DyeColor.byId(id), rainbow));
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
    }

}
