package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SheepHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<SheepHeadBlockEntity> TYPE;

    private String woolColor = "minecraft:" + DyeColor.WHITE.getSerializedName();

    private boolean rainbow = false;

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
        compoundTag.putString(SheepCarcassBlock.WOOL_COLOR_KEY, woolColor);
        compoundTag.putBoolean(SheepCarcassBlock.RAINBOW_MODE,  rainbow);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);

        woolColor = compoundTag.contains(SheepCarcassBlock.WOOL_COLOR_KEY)
                ? compoundTag.getString(SheepCarcassBlock.WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();

        rainbow = compoundTag.contains(SheepCarcassBlock.RAINBOW_MODE)
                && compoundTag.getBoolean(SheepCarcassBlock.RAINBOW_MODE);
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

    public void setWoolColor(String woolColor) {
        this.woolColor = woolColor;
        setChanged();
    }

    public String getWoolColor() {
        return woolColor;
    }

    public boolean isRainbow() {
        return rainbow;
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of(Bones.wool(Bones.head()));
    }

    @Override
    public List<String> getHiddenBones() {
        return getToggleableBones();
    }
}
