package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.minecraft.world.entity.EntityType;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.CowCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CowHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<CowHeadBlockEntity> TYPE;

    private String variant = CowCarcassBlock.DEFAULT_VARIANT.toString();

    private final CompoundTag hornData = new CompoundTag();

    public CowHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
        AbstractCarcassBlock.setHorns(hornData, CowCarcassBlock.HORN_BONES);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.putString(AbstractCarcassBlock.VARIANT_KEY, variant);
        compoundTag.put(AbstractCarcassBlock.HORNS_KEY, hornData.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).copy());
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);

        variant = compoundTag.contains(AbstractCarcassBlock.VARIANT_KEY)
                ? compoundTag.getString(AbstractCarcassBlock.VARIANT_KEY)
                : CowCarcassBlock.DEFAULT_VARIANT.toString();
        if (compoundTag.contains(AbstractCarcassBlock.HORNS_KEY))
            hornData.put(AbstractCarcassBlock.HORNS_KEY, compoundTag.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).copy());
        else
            AbstractCarcassBlock.setHorns(hornData, CowCarcassBlock.HORN_BONES);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return ButchersConstants.COW_HEAD_ID;
    }

    @Override
    public ResourceLocation getTexture() {
        CompoundTag data = new CompoundTag(); data.putString(AbstractCarcassBlock.VARIANT_KEY, variant);
        AbstractCarcassBlock carcassBlock = CarcassDictionary.getForEntity(EntityType.COW);
        if  (carcassBlock == null) return new ResourceLocation("minecraft", "textures/entity/cow/cow.png");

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
        return new ResourceLocation("minecraft", "entity.cow.ambient");
    }

    public CompoundTag getHornData() {
        return hornData;
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of(Bones.horn(Bones.LEFT), Bones.horn(Bones.RIGHT));
    }

    @Override
    public List<String> getHiddenBones() {
        List<String> hiddenBones = super.getHiddenBones();
        for (String horn : CowCarcassBlock.HORN_BONES)
            if (!AbstractCarcassBlock.hasHorn(hornData, horn)) hiddenBones.add(horn);
        return hiddenBones;
    }

    public float getWallOffset() { return 1f; }

}
