package net.takerudavis.butchers_delight_rechopped.compat;

import com.simibubi.create.api.contraption.BlockMovementChecks;
import net.minecraft.core.Direction;
import net.takerudavis.butchers_delight_rechopped.block.AbstractHookableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.HookBlock;

public class CreateCompat {

    private CreateCompat() {}

    public static void init() {
        BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) -> {
            if (state.getBlock() instanceof HookBlock)
                return BlockMovementChecks.CheckResult.of(HookBlock.isSupportedFrom(state, level, pos, direction));

            if (state.getBlock() instanceof AbstractHookableCarcassBlock && state.getValue(AbstractHookableCarcassBlock.HOOKED))
                return BlockMovementChecks.CheckResult
                        .of(direction == Direction.UP && AbstractHookableCarcassBlock.hasHookAbove(state, level, pos));

            return BlockMovementChecks.CheckResult.PASS;
        });
    }

}
