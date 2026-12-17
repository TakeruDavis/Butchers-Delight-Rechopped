package net.takerudavis.butchers_delight_rechopped.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.MeatState;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.common.CommonSounds;
import net.takerudavis.butchers_delight_rechopped.item.CleaverItem;
import org.jetbrains.annotations.NotNull;

abstract public class AbstractHookableCarcassBlock extends AbstractCarcassBlock {

    public static final BooleanProperty HOOKED = BooleanProperty.create("hooked");

    private static final VoxelShape HOOKED_SHAPE = Shapes.block();

    public AbstractHookableCarcassBlock(String geoId, Properties properties) {
        super(geoId, properties);
    }

    @Override
    public float getHeight(BlockState state) {
        return state.getValue(HOOKED) ? 32f : 12f;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return blockState.getValue(HOOKED)
                ? HOOKED_SHAPE
                : Block.box(0, 0, 0, 16, getHeight(blockState), 16);
    }

    @Override
    protected @NotNull BlockState makeDefaultProperties() {
        return super.makeDefaultProperties()
                .setValue(HOOKED, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HOOKED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        if (state.getValue(HOOKED)) return RenderShape.ENTITYBLOCK_ANIMATED;
        return super.getRenderShape(state);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return (state.getValue(HOOKED) && hasHookAbove(state, level, pos))
                || super.canSurvive(state, level, pos);
    }

    public static boolean hasHookAbove(BlockState state, LevelReader level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return above.getBlock() instanceof HookBlock
                && above.getValue(HookBlock.FACING) == state.getValue(FACING);
    }

    @Override
    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        if (blockState.getValue(HOOKED) && !hasHookAbove(blockState, serverLevel, blockPos)) {
            BlockState unhooked = blockState.setValue(HOOKED, false);
            if (unhooked.canSurvive(serverLevel, blockPos)) {
                serverLevel.setBlockAndUpdate(blockPos, unhooked);
                return;
            }
        }

        super.tick(blockState, serverLevel, blockPos, randomSource);
    }

    protected float getLandingVolume() {
        return 1.0f;
    }

    @Override
    protected SoundEvent getTakeSound(BlockState state) {
        return state.getValue(HOOKED) ? CommonSounds.HOOK_TAKE : super.getTakeSound(state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (state.getValue(HOOKED) && heldItem.getItem() instanceof CleaverItem
                && state.getValue(BEHEADED)) {
            if (getShearStage() != null && state.getValue(STAGE) == SkinStage.INTACT) {
                if (!level.isClientSide()) hint(player, getShearHint());
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            if (isSkinnable() && state.getValue(MEAT) != MeatState.COOKED
                    && state.getValue(STAGE).compareTo(SkinStage.SKINNED) < 0) {
                if (!level.isClientSide()) hint(player, "skin_first");
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            if (!level.isClientSide()) {
                level.playSound(null, pos, CommonSounds.CLEAVER_CHOP, SoundSource.BLOCKS);
                processHooked(level, pos, state, player);
                heldItem.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    //Cleaver used on a hooked carcass
    abstract public void processHooked(Level level, BlockPos pos, BlockState state, Player player);

}
