package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

public class LlamaHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<LlamaHeadBlockEntity> TYPE;

    private String variant = LlamaCarcassBlock.DEFAULT_VARIANT.toString();

    private int bobTicks;

    private long lastGameTime = -1;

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
                : LlamaCarcassBlock.DEFAULT_VARIANT.toString();
    }

    @Override
    public String getHeadId() {
        return "llama";
    }

    @Override
    public ResourceLocation getTexture() {
        ResourceLocation id = LlamaCarcassBlock.variantId(variant, LlamaCarcassBlock.DEFAULT_VARIANT);

        ResourceLocation path = new ResourceLocation(
                ButchersConstants.MODID,
                "textures/block/carcass/llama/" + id.getNamespace() + "/"  + id.getPath() + ".png"
        );
        if (!LlamaCarcassBlock.TEXTURE_EXISTS.test(path)) path = new ResourceLocation(ButchersConstants.MODID,
                "textures/block/carcass/llama/" + LlamaCarcassBlock.DEFAULT_VARIANT.getNamespace() + "/" + LlamaCarcassBlock.DEFAULT_VARIANT.getPath() + ".png");

        return path;
    }

    @Override
    public @Nullable ResourceLocation getNoteBlockSound() {
        return new ResourceLocation("minecraft", "entity.llama.ambient");
    }

    public String getVariant() {
        return variant;
    }

    @Override
    public float getWallTilt() {
        return 15f;
    }

    public float getWallOffset() { return 1.5f; }

    @Override
    public float getNodAngle(float partialTick) {
        float t = getBobTime(partialTick);
        return (float) (1 - Math.cos(t * Math.PI / 40)) / 2 * 12f;
    }

    public float getBobTime(float partialTick) {
        Level level = getLevel();
        if  (level == null) return bobTicks;

        long now = level.getGameTime();
        boolean powered = level.hasNeighborSignal(getBlockPos());

        if (lastGameTime >= 0 && powered)
            bobTicks += (int) Math.min(now - lastGameTime, 1);
        lastGameTime = now;

        return bobTicks + (powered ? partialTick : 0);
    }

}
