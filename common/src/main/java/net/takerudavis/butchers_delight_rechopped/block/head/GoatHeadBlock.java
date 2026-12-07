package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.GoatHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.carcass.GoatCarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.ItemTooltipProvider;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GoatHeadBlock extends SkullBlock implements ItemTooltipProvider {
    public GoatHeadBlock(Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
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
        if (level.getBlockEntity(blockPos) instanceof GoatHeadBlockEntity be) {
            InteractionResult result = GoatCarcassBlock.tryDehorn(level, blockPos, blockState, player, interactionHand, be, be.getHornData());
            if (result != InteractionResult.PASS) return result;
        }
        return super.use(blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    @Override
    public void appendItemTooltip(ItemStack stack, List<Component> tooltip) {
        CompoundTag bet = stack.getTagElement("BlockEntityTag");
        if (bet == null) {
            bet = new CompoundTag();
            AbstractCarcassBlock.setHorns(bet, GoatCarcassBlock.HORN_BONES);
        }
        tooltip.add(GoatCarcassBlockItem.hornTooltip(bet));
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
    }

}
