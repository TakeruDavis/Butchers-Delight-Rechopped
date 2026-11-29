package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class GoatHeadBlockEntity extends SkullBlockEntity {

    // Kolish's skin — placeholder texture for the sheep head drop
    public static final String KOLISH_TEXTURE =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1" +
                    "cmUvZTA2OGQzMzJhYWJlOWI4Nzc0MGIzZmFkZjU1NzI0NTJiZWY2NzlmN2FhNTdlOGVjMWUwMTc2Nzg5NzFh" +
                    "ZTgwNyJ9fX0=";

    public static final GameProfile KOLISH_PROFILE;
    static {
        KOLISH_PROFILE = new GameProfile(UUID.nameUUIDFromBytes("Kolish".getBytes()), "Kolish");
        KOLISH_PROFILE.getProperties().put("textures", new Property("textures", KOLISH_TEXTURE));
    }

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

}
