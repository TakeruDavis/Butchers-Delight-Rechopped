package net.takerudavis.butchers_delight_rechopped.common.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.takerudavis.butchers_delight_rechopped.common.VariantDictionary;
import org.jetbrains.annotations.Nullable;

public class MoreMobVariantsCompat {

    public static void init() {
        VariantDictionary.registerExtractor(MoreMobVariantsCompat::extract);
    }

    private static @Nullable ResourceLocation extract(LivingEntity entity) {
        CompoundTag tag = entity.saveWithoutId(new CompoundTag());
        String raw = tag.getString("VariantID");
        if (raw.isEmpty()) return null;
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null || !id.getNamespace().equals("moremobvariants") || id.getPath().equals("default")) return null;
        return id;
    }

}
