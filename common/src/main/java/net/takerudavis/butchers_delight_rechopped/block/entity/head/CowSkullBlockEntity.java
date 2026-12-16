package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.CowCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CowSkullBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<CowSkullBlockEntity> TYPE;

    private final CompoundTag hornData = new CompoundTag();

    public CowSkullBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
        AbstractCarcassBlock.setHorns(hornData, CowCarcassBlock.HORN_BONES);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.put(AbstractCarcassBlock.HORNS_KEY, hornData.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).copy());
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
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
        return ButchersConstants.COW_SKULL_ID;
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation(ButchersConstants.MODID, "textures/block/skull/cow.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation(ButchersConstants.MODID, "block.cow_skull.note");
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

    @Override
    public float getWallOffset() {
        return 2.5f;
    }

    @Override
    public float getWallTilt() {
        return 27.5f;
    }

    @Override
    public float getHeight() {
        return 6f;
    }

}
