package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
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

    private final CompoundTag hornData = new CompoundTag();

    public CowHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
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
        List<String> hiddenBones = super.getHiddenBones();
        for (String horn : CowCarcassBlock.HORN_BONES)
            if (!AbstractCarcassBlock.hasHorn(hornData, horn)) hiddenBones.add(horn);
        return hiddenBones;
    }

    public float getWallOffset() { return 1f; }

}
