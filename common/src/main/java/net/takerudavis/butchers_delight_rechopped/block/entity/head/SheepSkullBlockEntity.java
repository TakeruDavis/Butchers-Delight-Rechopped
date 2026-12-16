package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

public class SheepSkullBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<SheepSkullBlockEntity> TYPE;

    public SheepSkullBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return ButchersConstants.SHEEP_SKULL_ID;
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation(ButchersConstants.MODID, "textures/block/skull/sheep.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation(ButchersConstants.MODID, "block.sheep_skull.note");
    }

    @Override
    public float getHeight() {
        return 6f;
    }

}
