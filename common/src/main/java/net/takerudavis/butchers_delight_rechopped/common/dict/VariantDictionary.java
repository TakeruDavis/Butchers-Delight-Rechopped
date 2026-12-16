package net.takerudavis.butchers_delight_rechopped.common.dict;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;

public class VariantDictionary {

    private static final Set<String> VARIANT_CARCASSES = new HashSet<>();

    static {
        registerVariants(ButchersConstants.LLAMA_GEO_ID, ButchersConstants.RABBIT_GEO_ID);
//        registerVariants(ButchersConstants.PIG_GEO_ID, ButchersConstants.COW_GEO_ID, ButchersConstants.CHICKEN_GEO_ID); //uncomment in 1.21.5+
    }

    private static final List<Function<LivingEntity, ResourceLocation>> VARIANT_EXTRACTORS = new ArrayList<>();

    private static final List<Function<LivingEntity, CompoundTag>> DATA_EXTRACTORS = new ArrayList<>();

    private static final Map<String, BiFunction<String, String, ResourceLocation>> SKIN_RESOLVERS = new HashMap<>();

    private static final Map<String, Function<String, ResourceLocation>> WOOL_RESOLVERS = new HashMap<>();

    public static void registerVariants(String... targets) {
        VARIANT_CARCASSES.addAll(Arrays.asList(targets));
    }

    public static boolean hasVariants(String target) {
        return VARIANT_CARCASSES.contains(target);
    }

    public static void registerExtractor(Function<LivingEntity, @Nullable ResourceLocation> extractor) {
        VARIANT_EXTRACTORS.add(extractor);
    }

    public static void registerDataExtractor(Function<LivingEntity, @Nullable CompoundTag> extractor) {
        DATA_EXTRACTORS.add(extractor);
    }

    public static void registerSkinResolver(String namespace, BiFunction<String, String, ResourceLocation> resolver) {
        SKIN_RESOLVERS.put(namespace, resolver);
    }

    public static void registerWoolResolver(String namespace, Function<String, ResourceLocation> resolver) {
        WOOL_RESOLVERS.put(namespace, resolver);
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

    public static @Nullable ResourceLocation originalSkinFor(String animal, ResourceLocation id) {
        BiFunction<String, String, ResourceLocation> resolver = SKIN_RESOLVERS.get(id.getNamespace());
        if (resolver == null) return null;
        return resolver.apply(animal, id.getPath());
    }

    public static @Nullable ResourceLocation woolFor(ResourceLocation id) {
        Function<String, ResourceLocation> resolver = WOOL_RESOLVERS.get(id.getNamespace());
        if (resolver == null) return null;
        return resolver.apply(id.getPath());
    }

}
