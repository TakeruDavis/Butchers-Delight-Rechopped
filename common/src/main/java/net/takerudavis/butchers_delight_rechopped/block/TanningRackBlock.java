package net.takerudavis.butchers_delight_rechopped.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.TanningRackBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.common.CommonSounds;
import net.takerudavis.butchers_delight_rechopped.common.ModTags;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractFurItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractHideItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.SheepFur;
import org.jetbrains.annotations.Nullable;

public class TanningRackBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public TanningRackBlock(Block.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    protected ResourceLocation lootTable(ItemStack hide, String event) {
        String item = BuiltInRegistries.ITEM.getKey(hide.getItem()).getPath();
        return new ResourceLocation(ButchersConstants.MODID, "gameplay/" + item + "/" + event);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new TanningRackBlockEntity(blockPos, blockState);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ColorDictionary.LIGHT);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(0, 0, 0, 16, 12, 14);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!blockState.is(blockState2.getBlock())) {
            if (level.getBlockEntity(blockPos) instanceof TanningRackBlockEntity be) {
                Block.popResource(level, blockPos, be.removeHide());
            }
        }

        super.onRemove(blockState, level, blockPos, blockState2, bl);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult blockHitResult) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof TanningRackBlockEntity be)) return InteractionResult.PASS;

        ItemStack held = player.getItemInHand(hand);

        if (be.hasHide()) {
            ItemStack hide = be.getHide();
            if (!(hide.getItem() instanceof AbstractHideItem item)) return InteractionResult.PASS;
            CompoundTag hideData = CarcassBlockItem.getCarcassData(hide);

            if (held.is(ModTags.SKINNING_TOOLS)) {
                if (item instanceof AbstractFurItem<?>) {
                    AbstractCarcassBlock.hint(player, "shear_first");
                    return InteractionResult.SUCCESS;
                }
                level.playSound(null, pos, CommonSounds.TANNING_CUT, SoundSource.BLOCKS, 1.0f, 1.0f);
                AbstractCarcassBlock.evaluateLootTable(lootTable(hide, "scrape"), level, pos, player, held, state);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                be.removeHide();
                level.sendBlockUpdated(pos, state, state, 3);
                return InteractionResult.SUCCESS;
            }

            if (held.is(Items.SHEARS)) {
                if (!(hide.getItem() instanceof AbstractFurItem<?> fur)) return InteractionResult.PASS;
                for (ItemStack drop : fur.getShearDrops(hide, level.random)) {
                    Block.popResource(level, pos, drop);
                }
                AbstractCarcassBlock.evaluateLootTable(lootTable(hide, "shear"), level, pos, player, held, state);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                be.setHide(new ItemStack(fur.getHide()));
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0f, 1.0f);
                level.sendBlockUpdated(pos, state, state, 3);
                return InteractionResult.SUCCESS;
            }

            String colorId = ColorDictionary.fromDye(held.getItem());
            if (colorId != null) {
                if (!(hide.getItem() instanceof SheepFur)) return InteractionResult.PASS;
                if (SheepFur.woolColor(hide).equals(colorId)) return InteractionResult.PASS;
                ItemStack dyed = hide.copy();
                dyed.getOrCreateTag().putString(SheepCarcassBlock.WOOL_COLOR_KEY, colorId);
                be.setHide(dyed);
                if (!player.isCreative()) held.shrink(1);
                level.sendBlockUpdated(pos, state, state, 3);
                return InteractionResult.SUCCESS;
            }

            if (held.isEmpty() && hand == InteractionHand.MAIN_HAND) {
                player.getInventory().add(be.removeHide());
                level.playSound(null, pos, CommonSounds.TANNING_PLACE, SoundSource.BLOCKS, 1.0f, 0.9f);
                level.sendBlockUpdated(pos, state, state, 3);
                return InteractionResult.SUCCESS;
            }
        } else if (held.getItem() instanceof AbstractHideItem item) {
            be.setHide(held);
            if (!player.isCreative()) held.shrink(1);
            level.playSound(null, pos, CommonSounds.TANNING_PLACE, SoundSource.BLOCKS, 1.0f, 0.9f);
            level.sendBlockUpdated(pos, state, state, 3);
            return InteractionResult.SUCCESS;
        }

        return super.use(state, level, pos, player, hand, blockHitResult);
    }

}
