package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SheepHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<SheepHeadBlockEntity> TYPE;

    private int woolColor = DyeColor.WHITE.getId();

    public SheepHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.putInt(SheepCarcassBlock.WOOL_COLOR_KEY, woolColor);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);

        woolColor = compoundTag.contains(SheepCarcassBlock.WOOL_COLOR_KEY)
                ? compoundTag.getInt(SheepCarcassBlock.WOOL_COLOR_KEY)
                : DyeColor.WHITE.getId();
    }

    @Override
    public String getHeadId() {
        return "sheep";
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation("minecraft", "textures/entity/sheep/sheep.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation("minecraft", "entity.sheep.ambient");
    }

    public DyeColor getWoolColor() {
        return DyeColor.byId(woolColor);
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of("wool_head");
    }

    @Override
    public List<String> getHiddenBones() {
        return getToggleableBones();
    }
}
