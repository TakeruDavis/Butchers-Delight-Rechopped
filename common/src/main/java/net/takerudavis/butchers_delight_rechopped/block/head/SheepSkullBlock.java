package net.takerudavis.butchers_delight_rechopped.block.head;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.SheepSkullBlockEntity;

public class SheepSkullBlock extends AbstractHeadBlock {

    public SheepSkullBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SheepSkullBlockEntity(pos, state);
    }

    public static class Wall extends AbstractHeadBlock.Wall {
        public Wall(Properties properties) {
            super(properties);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new SheepSkullBlockEntity(pos, state);
        }
    }

}
