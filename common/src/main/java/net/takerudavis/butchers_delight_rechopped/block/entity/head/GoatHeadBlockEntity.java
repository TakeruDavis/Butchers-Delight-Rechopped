package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GoatHeadBlockEntity extends AbstractHeadBlockEntity {

    private static final int SCREAM_NOTE = 24;

    public static BlockEntityType<GoatHeadBlockEntity> TYPE;

    private final CompoundTag hornData = new CompoundTag();

    public GoatHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
        hornData.putBoolean(GoatCarcassBlock.LEFT_HORN_KEY, true);
        hornData.putBoolean(GoatCarcassBlock.RIGHT_HORN_KEY, true);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.putBoolean(GoatCarcassBlock.LEFT_HORN_KEY, hornData.getBoolean(GoatCarcassBlock.LEFT_HORN_KEY));
        compoundTag.putBoolean(GoatCarcassBlock.RIGHT_HORN_KEY, hornData.getBoolean(GoatCarcassBlock.RIGHT_HORN_KEY));
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        hornData.putBoolean(GoatCarcassBlock.LEFT_HORN_KEY, !compoundTag.contains(GoatCarcassBlock.LEFT_HORN_KEY) || compoundTag.getBoolean(GoatCarcassBlock.LEFT_HORN_KEY));
        hornData.putBoolean(GoatCarcassBlock.RIGHT_HORN_KEY, !compoundTag.contains(GoatCarcassBlock.RIGHT_HORN_KEY) || compoundTag.getBoolean(GoatCarcassBlock.RIGHT_HORN_KEY));
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    public String getHeadId() {
        return "goat";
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

    @Override
    public float getWallTilt() {
        return 35f;
    }

    public float getWallOffset() {
        return 3f;
    }

    @Override
    public List<String> getToggleableBones() {
        return List.of("horn_left", "horn_right", "fur_beard", "jaw");
    }

    @Override
    public List<String> getHiddenBones() {
        List<String> hiddenBones = super.getHiddenBones();
        if (!hornData.getBoolean(GoatCarcassBlock.LEFT_HORN_KEY)) hiddenBones.add("horn_left");
        if (!hornData.getBoolean(GoatCarcassBlock.RIGHT_HORN_KEY)) hiddenBones.add("horn_right");
        if (isWorn()) {
            hiddenBones.add("fur_beard");
            hiddenBones.add("jaw");
        }
        return hiddenBones;
    }

}
