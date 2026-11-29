package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.RawAnimation;

public class LlamaHeadBlockEntity extends AbstractHeadBlockEntity {

    public static BlockEntityType<LlamaHeadBlockEntity> TYPE;

    private String variant = Llama.Variant.CREAMY.getSerializedName();

    private static final RawAnimation BOB = RawAnimation.begin().thenLoop("bob");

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
