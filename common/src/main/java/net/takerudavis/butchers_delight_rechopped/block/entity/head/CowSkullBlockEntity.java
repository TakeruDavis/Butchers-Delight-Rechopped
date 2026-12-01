package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CowSkullBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<CowSkullBlockEntity> TYPE;

    public CowSkullBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return "cow_skull";
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation(ButchersConstants.MODID, "textures/block/skull/cow.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation(ButchersConstants.MODID, "block.cow_skull.note");
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of(
//                "horn_left", "horn_right"
        );
    }

    @Override
    public List<String> getHiddenBones() {
        return List.of();
    }

    @Override
    public float getWallOffset() {
        return 2.5f;
    }

    @Override
    public float getWallTilt() {
        return 27.5f;
    }

}
