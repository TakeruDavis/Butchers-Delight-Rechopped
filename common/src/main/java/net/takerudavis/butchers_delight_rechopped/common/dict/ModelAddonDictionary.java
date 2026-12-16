package net.takerudavis.butchers_delight_rechopped.common.dict;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ModelAddonDictionary {

    private static final Map<String, Map<ResourceLocation, ModelAddon<?>>> ADDONS = new HashMap<>();

    public static void registerAddon(String target, ModelAddon<?> addon) {
        ADDONS.computeIfAbsent(target, t -> new HashMap<>()).put(addon.id(), addon);
    }


    public static void applyData(LivingEntity entity, CompoundTag data) {
        AbstractCarcassBlock carcassBlock = CarcassDictionary.getForEntity(entity.getType());
        if (carcassBlock == null) return;

        ListTag addonData = new ListTag();
        for (ModelAddon<?> addon : getAddonsFor(carcassBlock.getGeoId()).values()) {
            ModelAddon.Data entryData = addon.extract(entity);
            if (entryData == null) continue;
            CompoundTag tag = new CompoundTag();
            tag.put("Id", StringTag.valueOf(addon.id().toString()));
            tag.put("Data", entryData.write());
            addonData.add(tag);
        }
        if (!addonData.isEmpty()) {
            data.put(AbstractCarcassBlock.ADDONS_KEY, addonData);
        }
    }

    public static Map<ResourceLocation, ModelAddon<?>> getAddonsFor(String target) {
        return Collections.unmodifiableMap(ADDONS.getOrDefault(target, Map.of()));
    }

}
