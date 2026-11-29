package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PigHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<PigHeadBlockEntity> TYPE;

    public PigHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return "pig";
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation("minecraft", "textures/entity/pig/pig.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation("minecraft", "entity.pig.ambient");
    }

}
