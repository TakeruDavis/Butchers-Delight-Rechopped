package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.world.item.DyeColor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GoatHeadBlockEntity extends AbstractHeadBlockEntity {

    private static final int SCREAM_NOTE = 24;

    public static BlockEntityType<GoatHeadBlockEntity> TYPE;

    private final CompoundTag hornData = new CompoundTag();

    private String woolColor = "minecraft:" + DyeColor.WHITE.getSerializedName();

    public GoatHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
        AbstractCarcassBlock.setHorns(hornData, GoatCarcassBlock.HORN_BONES);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.put(AbstractCarcassBlock.HORNS_KEY, hornData.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).copy());
        compoundTag.putString(AbstractCarcassBlock.WOOL_COLOR_KEY, woolColor);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        if (compoundTag.contains(AbstractCarcassBlock.HORNS_KEY))
            hornData.put(AbstractCarcassBlock.HORNS_KEY, compoundTag.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).copy());
        else
            AbstractCarcassBlock.setHorns(hornData, GoatCarcassBlock.HORN_BONES);

        woolColor = compoundTag.contains(AbstractCarcassBlock.WOOL_COLOR_KEY)
                ? compoundTag.getString(AbstractCarcassBlock.WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return ButchersConstants.GOAT_HEAD_ID;
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation("minecraft", "textures/entity/goat/goat.png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        boolean screaming = false;
        Level level = this.getLevel();
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition.below());
            if (state.hasProperty(NoteBlock.NOTE)) {
                screaming = state.getValue(NoteBlock.NOTE) == SCREAM_NOTE;
            }
        }

        return new ResourceLocation(
                "minecraft",
                screaming ? "entity.goat.screaming.ambient"  : "entity.goat.ambient"
        );
    }

    public CompoundTag getHornData() {
        return hornData;
    }

    public String getWoolColor() {
        return woolColor;
    }

    public void setWoolColor(String woolColor) {
        this.woolColor = woolColor;
        setChanged();
    }

    @Override
    public float getWallTilt() {
        return 35f;
    }

    public float getWallOffset() {
        return 3f;
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of(Bones.horn(Bones.LEFT), Bones.horn(Bones.RIGHT), Bones.fur("beard"), "jaw");
    }

    @Override
    public List<String> getHiddenBones() {
        List<String> hiddenBones = super.getHiddenBones();
        for (String horn : GoatCarcassBlock.HORN_BONES)
            if (!AbstractCarcassBlock.hasHorn(hornData, horn)) hiddenBones.add(horn);
        // the beard is only drawn by the tinted GoatFurHeadRenderLayer pass
        hiddenBones.add(Bones.fur(GoatCarcassBlock.BEARD));
        if (isWorn()) {
            hiddenBones.add("jaw");
        }
        return hiddenBones;
    }

}
