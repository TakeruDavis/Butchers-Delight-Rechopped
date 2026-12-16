package net.takerudavis.butchers_delight_rechopped.block.entity.head;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public abstract class AbstractHeadBlockEntity extends SkullBlockEntity implements GeoBlockEntity {

    private boolean worn;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private String nameEffect = "";

    protected ListTag addons = new ListTag();

    protected AbstractHeadBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public abstract String getHeadId();

    public abstract ResourceLocation getTexture();

    @Override
    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        if (!addons.isEmpty()) compoundTag.put(AbstractCarcassBlock.ADDONS_KEY, addons);
        if (!nameEffect.isEmpty()) compoundTag.putString(AbstractCarcassBlock.NAME_EFFECT_KEY, nameEffect);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        addons = compoundTag.getList(AbstractCarcassBlock.ADDONS_KEY, Tag.TAG_COMPOUND).copy();
        nameEffect = compoundTag.contains(AbstractCarcassBlock.NAME_EFFECT_KEY)
                ? compoundTag.getString(AbstractCarcassBlock.NAME_EFFECT_KEY)
                : "";
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public float getNodAngle(float partialTick) { return 0f; }

    public float getWallTilt() { return 0f; }

    public float getWallOffset() { return 0f; }

    public float getHeight() { return 8f; }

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

    public ListTag getAddons() {
        return addons;
    }

    public String getNameEffect() {
        return nameEffect;
    }

    public InteractionResult tryAddons(Player player, InteractionHand hand) {
        return AbstractCarcassBlock.tryAddons(getHeadId(), addons, level, worldPosition, getBlockState(), player, hand, this);
    }
}
