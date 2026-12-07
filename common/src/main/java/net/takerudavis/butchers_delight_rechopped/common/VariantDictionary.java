package net.takerudavis.butchers_delight_rechopped.common;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class VariantDictionary {

    private static final List<Function<LivingEntity, ResourceLocation>> VARIANT_EXTRACTORS = new ArrayList<>();

    private static final List<Function<LivingEntity, CompoundTag>> DATA_EXTRACTORS = new ArrayList<>();

    public static void registerExtractor(Function<LivingEntity, @Nullable ResourceLocation> extractor) {
        VARIANT_EXTRACTORS.add(extractor);
    }

    public static void registerDataExtractor(Function<LivingEntity, @Nullable CompoundTag> extractor) {
        DATA_EXTRACTORS.add(extractor);
    }

    public static @Nullable ResourceLocation fromEntity(LivingEntity entity) {
        for (Function<LivingEntity, ResourceLocation> extractor : VARIANT_EXTRACTORS) {
            ResourceLocation rl = extractor.apply(entity);
            if (rl != null) return rl;
        }

        return null;
    }

    public static void applyData(LivingEntity entity, CompoundTag data) {
        for (Function<LivingEntity, CompoundTag> extractor : DATA_EXTRACTORS) {
            CompoundTag extracted = extractor.apply(entity);
            if (extracted != null) {
                data.merge(extracted);
            }
        }
    }

}
