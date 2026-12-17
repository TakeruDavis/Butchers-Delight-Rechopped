package net.takerudavis.butchers_delight_rechopped.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.common.CommonSounds;
import net.takerudavis.butchers_delight_rechopped.common.dict.NameEffectDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.CleaverItem;
import org.jetbrains.annotations.Nullable;
import net.minecraft.nbt.Tag;

public class RoasterBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = DirectionProperty.create("facing", Direction.Plane.HORIZONTAL);
    public static final BooleanProperty HAS_CARCASS = BooleanProperty.create("has_carcass");

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 10, 16);

    public RoasterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HAS_CARCASS, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HAS_CARCASS, ColorDictionary.LIGHT);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof RoasterBlockEntity be)) return InteractionResult.PASS;

        ItemStack held = player.getItemInHand(hand);

        if (be.hasCarcass()) {
            ItemStack carcass = be.getCarcass();

            if (!(carcass.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof AbstractCarcassBlock acb)) return InteractionResult.PASS;
            CompoundTag bst = carcass.getOrCreateTagElement("BlockStateTag");
            CompoundTag carcassData = CarcassBlockItem.getCarcassData(carcass);
            BlockState carcassState = AbstractCarcassBlock.applyBlockStateTag(acb.defaultBlockState(), bst);

            if (!acb.getHornBones().isEmpty()) {
                InteractionResult result = AbstractCarcassBlock.tryDehorn(acb.getGeoId(), level, pos, state, player, hand, be, carcassData);
                if (result != InteractionResult.PASS) return result;
            }

            InteractionResult addonResult = AbstractCarcassBlock.tryAddons(acb.getGeoId(), carcassData.getList(AbstractCarcassBlock.ADDONS_KEY, Tag.TAG_COMPOUND), level, pos, state, player, hand, be);
            if (addonResult != InteractionResult.PASS) return addonResult;

            if (held.getItem() instanceof CleaverItem) {
                boolean beheaded = "true".equals(bst.getString(AbstractCarcassBlock.BEHEADED.getName()));
                if (acb.isBeheadable() && !beheaded) {
                    level.playSound(null, pos, CommonSounds.CLEAVER_CHOP, SoundSource.BLOCKS);
                    bst.putString(AbstractCarcassBlock.BEHEADED.getName(), "true");
                    for (ItemStack drop : acb.takeHead(carcassData))
                        Block.popResource(level, pos, drop);
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                    be.setChanged();
                    be.syncLight();
                    level.sendBlockUpdated(pos, state, state, 3);
                    return InteractionResult.SUCCESS;
                }

                if (acb.getShearStage() != null
                        && carcassState.getValue(AbstractCarcassBlock.STAGE) == SkinStage.INTACT) {
                    AbstractCarcassBlock.hint(player, acb.getShearHint());
                    return InteractionResult.SUCCESS;
                }
                level.playSound(null, pos, CommonSounds.CLEAVER_CHOP, SoundSource.BLOCKS);
                ((IRoastableCarcassBlock) acb).processRoasted(level, pos, carcassState, player);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                level.setBlockAndUpdate(pos, state.setValue(HAS_CARCASS, false));
                be.removeCarcass();
                return InteractionResult.SUCCESS;
            }

            if (held.is(Items.SHEARS)) {
                if (acb.getShearStage() == null) return InteractionResult.SUCCESS;
                if (carcassState.getValue(AbstractCarcassBlock.STAGE) != SkinStage.INTACT)
                    return InteractionResult.SUCCESS;
                for (ItemStack drop : acb.getShearDrops(carcassData, level.random)) {
                    Block.popResource(level, pos, drop);
                }
                AbstractCarcassBlock.evaluateLootTable(acb.getShearLootTable(), level, pos, player, null, null);
                NameEffectDictionary.applyTransition(carcassData, NameEffectDictionary.Transition.CARCASS_SHEAR);
                bst.putString(AbstractCarcassBlock.STAGE.getName(), acb.getShearStage().getSerializedName());
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                level.playSound(null, pos, CommonSounds.CARCASS_SHEAR, SoundSource.BLOCKS, 1.0f, 1.0f);
                be.setChanged();
                be.syncLight();
                level.sendBlockUpdated(pos, state, state, 3);
                return InteractionResult.SUCCESS;
            }

            String colorId = ColorDictionary.fromDye(held.getItem());
            if (colorId != null) {
                if (!acb.applyDye(colorId, bst, carcassData)) return InteractionResult.PASS;
                carcass.getOrCreateTagElement("BlockEntityTag").put("CarcassData", carcassData);
                if (!player.isCreative()) held.shrink(1);
                be.setChanged();
                be.syncLight();
                level.sendBlockUpdated(pos, state, state, 3);
                return InteractionResult.SUCCESS;
            }

            if (held.isEmpty() && hand == InteractionHand.MAIN_HAND) {
                level.setBlockAndUpdate(pos, state.setValue(HAS_CARCASS, false));
                player.getInventory().add(be.removeCarcass());
                level.playSound(null, pos, CommonSounds.ROASTER_TAKE, SoundSource.BLOCKS);
                return InteractionResult.SUCCESS;
            }
        } else if (held.getItem() instanceof BlockItem bi && bi.getBlock() instanceof IRoastableCarcassBlock roastable) {
            CompoundTag bst = held.getTagElement("BlockStateTag");
            BlockState carcassState = AbstractCarcassBlock.applyBlockStateTag(bi.getBlock().defaultBlockState(), bst);
            if (!roastable.canRoast(carcassState)) return InteractionResult.PASS;
            if (carcassState.getValue(AbstractCarcassBlock.CUT) != CutStage.WHOLE) return InteractionResult.PASS;
            level.setBlockAndUpdate(pos, state.setValue(HAS_CARCASS, true));
            be.setCarcass(held);
            if (!player.isCreative()) held.shrink(1);
            level.playSound(null, pos, CommonSounds.ROASTER_PUT, SoundSource.BLOCKS);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RoasterBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                             BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, RoasterBlockEntity.TYPE, RoasterBlockEntity::serverTick);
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
            if (level.getBlockEntity(blockPos) instanceof RoasterBlockEntity be) {
                Block.popResource(level, blockPos, be.removeCarcass());
            }
        }

        super.onRemove(blockState, level, blockPos, blockState2, bl);
    }

}
