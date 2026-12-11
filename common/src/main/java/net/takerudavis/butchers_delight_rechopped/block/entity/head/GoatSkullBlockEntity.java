package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GoatSkullBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<GoatSkullBlockEntity> TYPE;

    private final CompoundTag hornData = new CompoundTag();

    public GoatSkullBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
        AbstractCarcassBlock.setHorns(hornData, GoatCarcassBlock.HORN_BONES);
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
            AbstractCarcassBlock.setHorns(hornData, GoatCarcassBlock.HORN_BONES);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return "goat_skull";
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation(ButchersConstants.MODID, "textures/block/skull/goat.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation(ButchersConstants.MODID, "block.goat_skull.note");
    }

    public CompoundTag getHornData() {
        return hornData;
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of(Bones.horn(GoatCarcassBlock.LEFT), Bones.horn(GoatCarcassBlock.RIGHT));
    }

    @Override
    public List<String> getHiddenBones() {
        List<String> hiddenBones = super.getHiddenBones();
        for (String horn : GoatCarcassBlock.HORN_BONES)
            if (!AbstractCarcassBlock.hasHorn(hornData, horn)) hiddenBones.add(horn);
        return hiddenBones;
    }

    @Override
    public float getWallOffset() {
        return 3f;
    }

    @Override
    public float getWallTilt() {
        return 35f;
    }

}
