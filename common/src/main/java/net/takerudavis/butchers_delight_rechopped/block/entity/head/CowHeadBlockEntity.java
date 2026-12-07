package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.CowCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CowHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<CowHeadBlockEntity> TYPE;

    public CowHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return "cow";
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation("minecraft", "textures/entity/cow/cow.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation("minecraft", "entity.cow.ambient");
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of(Bones.horn(CowCarcassBlock.LEFT), Bones.horn(CowCarcassBlock.RIGHT));
    }

    @Override
    public List<String> getHiddenBones() {
        return List.of();
    }

    public float getWallOffset() { return 1f; }

}
