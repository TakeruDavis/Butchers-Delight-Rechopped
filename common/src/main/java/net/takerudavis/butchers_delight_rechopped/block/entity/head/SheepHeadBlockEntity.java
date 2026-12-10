package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.takerudavis.butchers_delight_rechopped.block.CarcassRegistry;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.minecraft.world.entity.EntityType;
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

    private String variant = SheepCarcassBlock.DEFAULT_VARIANT.toString();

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
        compoundTag.putString(AbstractCarcassBlock.VARIANT_KEY, variant);
        compoundTag.putString(SheepCarcassBlock.WOOL_COLOR_KEY, woolColor);
        compoundTag.putBoolean(SheepCarcassBlock.RAINBOW_MODE,  rainbow);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);

        variant = compoundTag.contains(AbstractCarcassBlock.VARIANT_KEY)
                ? compoundTag.getString(AbstractCarcassBlock.VARIANT_KEY)
                : SheepCarcassBlock.DEFAULT_VARIANT.toString();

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
        CompoundTag data = new CompoundTag(); data.putString(AbstractCarcassBlock.VARIANT_KEY, variant);
        AbstractCarcassBlock carcassBlock = CarcassRegistry.getForEntity(EntityType.SHEEP);
        if  (carcassBlock == null) return new ResourceLocation("minecraft", "textures/entity/sheep/sheep.png");

        return carcassBlock.getOriginalSkin(data);
    }

    public String getVariant() {
        return variant;
    }

    public void setVariant(String variant) {
        this.variant = variant;
        setChanged();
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
