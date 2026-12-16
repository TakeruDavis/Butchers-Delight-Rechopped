package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.takerudavis.butchers_delight_rechopped.block.carcass.PigCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.minecraft.world.entity.EntityType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PigHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<PigHeadBlockEntity> TYPE;

    private String variant = PigCarcassBlock.DEFAULT_VARIANT.toString();

    public PigHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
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
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);

        variant = compoundTag.contains(AbstractCarcassBlock.VARIANT_KEY)
                ? compoundTag.getString(AbstractCarcassBlock.VARIANT_KEY)
                : PigCarcassBlock.DEFAULT_VARIANT.toString();
    }

    @Override
    public String getHeadId() {
        return ButchersConstants.PIG_HEAD_ID;
    }

    @Override
    public ResourceLocation getTexture() {
        CompoundTag data = new CompoundTag(); data.putString(AbstractCarcassBlock.VARIANT_KEY, variant);
        AbstractCarcassBlock carcassBlock = CarcassDictionary.getForEntity(EntityType.PIG);
        if  (carcassBlock == null) return new ResourceLocation("minecraft", "textures/entity/pig/pig.png");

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
        return new ResourceLocation("minecraft", "entity.pig.ambient");
    }

}
