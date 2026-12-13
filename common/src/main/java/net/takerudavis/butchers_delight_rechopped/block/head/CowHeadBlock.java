package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.CowCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.CowHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.ItemTooltipProvider;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class CowHeadBlock extends SkullBlock implements ItemTooltipProvider {
    public CowHeadBlock(Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CowHeadBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void appendItemTooltip(ItemStack stack, List<Component> tooltip) {
        CompoundTag bet = stack.getTagElement("BlockEntityTag");
        if (bet == null || !bet.contains(AbstractCarcassBlock.HORNS_KEY)) {
            bet = new CompoundTag();
            AbstractCarcassBlock.setHorns(bet, CowCarcassBlock.HORN_BONES);
        }
        tooltip.add(CarcassBlockItem.hornTooltip(bet));
    }

    @Override
    public void appendVariantTooltip(@NotNull CompoundTag bet, List<Component> tooltip) {
        CarcassBlockItem.variantTooltip("cow", bet, tooltip);
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return AbstractHeadBlockEntity.withData(super.getCloneItemStack(level, pos, state), level, pos);
    }

    @Override
    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (level.getBlockEntity(blockPos) instanceof CowHeadBlockEntity be) {
            InteractionResult result = AbstractCarcassBlock.tryDehorn("cow", level, blockPos, blockState,
                    player, interactionHand, be, be.getHornData());
            if (result != InteractionResult.PASS) return result;
        }

        if (level.getBlockEntity(blockPos) instanceof AbstractHeadBlockEntity be) {
            InteractionResult addonResult = be.tryAddons(player, interactionHand);
            if (addonResult != InteractionResult.PASS) return addonResult;
        }
        return super.use(blockState, level, blockPos, player, interactionHand, blockHitResult);
    }
}
