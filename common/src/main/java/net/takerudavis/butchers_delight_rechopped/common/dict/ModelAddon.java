package net.takerudavis.butchers_delight_rechopped.common.dict;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class ModelAddon<D extends ModelAddon.Data> {

    public interface Data {
        CompoundTag write();
    }

    public record AddonInteractionResult(
            InteractionResult result,
            @Nullable ResourceLocation lootTable,
            @Nullable SoundEvent sound,
            @Nullable ResourceLocation fallbackLootTable
    ) {
        public static AddonInteractionResult pass() {
            return new AddonInteractionResult(InteractionResult.PASS, null,null, null);
        }

        public static AddonInteractionResult fail() {
            return new AddonInteractionResult(InteractionResult.FAIL, null, null, null);
        }

        public static AddonInteractionResult success(ResourceLocation lootTable, @Nullable SoundEvent sound, @Nullable ResourceLocation fallbackLootTable) {
            return new AddonInteractionResult(InteractionResult.SUCCESS, lootTable, sound, fallbackLootTable);
        }
    }

    public abstract ResourceLocation id();
    public abstract ResourceLocation model();
    public abstract String attachBone();
    public final ResourceLocation texture(CompoundTag data) { return texture(read(data)); }
    public final List<String> hiddenBones(CompoundTag data) { return hiddenBones(read(data)); }
    public abstract @Nullable D extract(LivingEntity entity);
    protected abstract D read(CompoundTag data);
    protected abstract ResourceLocation texture(D data);
    protected abstract List<String> toggleableBones();
    protected abstract List<String> hiddenBones(D data);

    public void appendTooltip(CompoundTag addonData, List<Component> tooltip) {}

    public AddonInteractionResult interact(CompoundTag data, ItemStack held) {
        return AddonInteractionResult.pass();
    }

}
