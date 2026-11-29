package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import org.jetbrains.annotations.Nullable;

public class LlamaHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<LlamaHeadBlockEntity> TYPE;

    private String variant = Llama.Variant.CREAMY.getSerializedName();

    public LlamaHeadBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

    @Override
    public BlockEntityType<?> getType() {
        return TYPE;
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.putString(LlamaCarcassBlock.VARIANT_KEY, variant);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);

        variant = compoundTag.contains(LlamaCarcassBlock.VARIANT_KEY)
                ? compoundTag.getString(LlamaCarcassBlock.VARIANT_KEY)
                : Llama.Variant.CREAMY.getSerializedName();
    }

    @Override
    public String getHeadId() {
        return "llama";
    }

    @Override
    public ResourceLocation getTexture() {
        return new ResourceLocation("minecraft", "textures/entity/llama/" + variant + ".png");
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation("minecraft", "entity.llama.ambient");
    }

    public String getVariant() {
        return variant;
    }

    @Override
    public @Nullable float getWallTilt() {
        return 15f;
    }

    public float getWallOffset() { return 1.5f; }

}
