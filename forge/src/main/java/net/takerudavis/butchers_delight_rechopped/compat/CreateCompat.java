package net.takerudavis.butchers_delight_rechopped.compat;

import com.simibubi.create.api.contraption.BlockMovementChecks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractHookableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.HookBlock;
import net.takerudavis.butchers_delight_rechopped.block.RoasterBlock;

public class CreateCompat {

    private CreateCompat() {}

    public static void init() {
        BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) -> {
            if (state.getBlock() instanceof HookBlock)
                return BlockMovementChecks.CheckResult.of(HookBlock.isSupportedFrom(state, level, pos, direction));

            if (state.getBlock() instanceof AbstractHookableCarcassBlock && state.getValue(AbstractHookableCarcassBlock.HOOKED))
                return BlockMovementChecks.CheckResult
                        .of(direction == Direction.UP && AbstractHookableCarcassBlock.hasHookAbove(state, level, pos));

            if (state.getBlock() instanceof RoasterBlock)
                return BlockMovementChecks.CheckResult.of(isLegSide(state, direction));

            if (state.getBlock() instanceof CampfireBlock && level.getBlockState(pos.above()).getBlock() instanceof RoasterBlock)
                return BlockMovementChecks.CheckResult.of(direction == Direction.UP);

            if (isRoasterSpace(state, level, pos))
                return BlockMovementChecks.CheckResult.of(direction == Direction.DOWN);

            return BlockMovementChecks.CheckResult.PASS;
        });

        BlockMovementChecks.registerMovementNecessaryCheck((state, level, pos) ->
                isRoasterSpace(state, level, pos) ? BlockMovementChecks.CheckResult.SUCCESS : BlockMovementChecks.CheckResult.PASS);
    }

    private static boolean isRoasterSpace(BlockState state, Level level, BlockPos pos) {
        return state.isAir() && (isLegSpace(level, pos) || isLegSpace(level, pos.above()));
    }

    private static boolean isLegSide(BlockState roaster, Direction side) {
        return side.getAxis().isHorizontal()
                && side.getAxis() != roaster.getValue(RoasterBlock.FACING).getAxis();
    }

    private static boolean isLegSpace(Level level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState neighbour = level.getBlockState(pos.relative(side));
            if (neighbour.getBlock() instanceof RoasterBlock && isLegSide(neighbour, side)) return true;
        }
        return false;
    }

}
