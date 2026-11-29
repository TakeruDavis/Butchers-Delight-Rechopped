package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractHeadBlockEntity extends SkullBlockEntity implements GeoBlockEntity {

    private boolean worn;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    protected AbstractHeadBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public abstract String getHeadId();

    public abstract ResourceLocation getTexture();

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public float getNodAngle(float partialTick) { return 0f; }

    public float getWallTilt() { return 0f; }

    public float getWallOffset() { return 0f; }

    public List<String> getToggleableBones() { return List.of(); }

    public List<String> getHiddenBones() { return new ArrayList<>(); }

    public static ItemStack withData(ItemStack stack, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof AbstractHeadBlockEntity head) {
            CompoundTag data = head.saveWithoutMetadata();
            if (!data.isEmpty()) stack.addTagElement("BlockEntityTag", data);
        }
        return stack;
    }

    public void setWorn(boolean worn) {
        this.worn = worn;
    }

    public boolean isWorn() {
        return worn;
    }

}
