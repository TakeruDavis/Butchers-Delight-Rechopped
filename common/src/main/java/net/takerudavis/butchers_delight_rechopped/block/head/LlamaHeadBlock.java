package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.LlamaHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.ItemTooltipProvider;
import net.takerudavis.butchers_delight_rechopped.item.carcass.LlamaCarcassBlockItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LlamaHeadBlock extends SkullBlock implements ItemTooltipProvider {
    public LlamaHeadBlock(Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LlamaHeadBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void appendItemTooltip(ItemStack stack, List<Component> tooltip) {
        CompoundTag bet = stack.getTagElement("BlockEntityTag");
        String variant = bet != null && bet.contains(LlamaCarcassBlock.VARIANT_KEY)
                ? bet.getString(LlamaCarcassBlock.VARIANT_KEY) : Llama.Variant.CREAMY.getSerializedName();
        tooltip.add(LlamaCarcassBlockItem.variantLine(variant));
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
    }

}
