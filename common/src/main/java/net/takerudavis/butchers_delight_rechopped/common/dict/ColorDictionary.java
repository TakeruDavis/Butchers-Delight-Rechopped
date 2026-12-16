package net.takerudavis.butchers_delight_rechopped.common.dict;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ColorDictionary {

    private static final Map<String, Entry> DYE_COLORS = new HashMap<>();

    private static final List<Function<LivingEntity, String>> ENTITY_EXTRACTORS = new ArrayList<>();

    private static final List<Function<Item, String>> DYE_EXTRACTORS = new ArrayList<>();

    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);

    public record Entry(
            String id,
            float[] rgb,
            String translationKey,
            ResourceLocation woolBlockId,
            DyeColor vanillaFallback,
            int luminosity,
            @Nullable DyeColor dyeColor
    ) {
        @Override
        public float[] rgb() {
            return rgb.clone();
        }
    }

    static {
        for (DyeColor dyeColor : DyeColor.values()) {
            if (dyeColor.getId() > 15) continue;
            String name = "minecraft:" + dyeColor.getSerializedName();
            DYE_COLORS.put(
                    name,
                    new Entry(
                            name,
                            dyeColor.getTextureDiffuseColors(),
                                "color.minecraft." + dyeColor.getSerializedName(),
                                new ResourceLocation("minecraft", dyeColor.getSerializedName() + "_wool"),
                            dyeColor,
                            0,
                            dyeColor
                    )
            );
        }
    }

    public static void register(Entry entry) {
        DYE_COLORS.put(entry.id(), entry);
    }

    public static void registerEntityExtractor(Function<LivingEntity, String> extractor) {
        ENTITY_EXTRACTORS.add(extractor);
    }

    public static void registerDyeExtractor(Function<Item, String> extractor) {
        DYE_EXTRACTORS.add(extractor);
    }

    public static Entry getColorEntry(String id) {
        if (id.startsWith("*:")) {
            String path = id.substring(2);
            for (Entry e : DYE_COLORS.values())
                if (e.id().endsWith(":" + path)) return e;

            for (String modId : List.of("dyenamics", "dye_depot")) {
                DyeColor fallback = fallbackFor(modId + ":" + path, null);
                if (fallback != null) {
                    return DYE_COLORS.get("minecraft:" + fallback.getSerializedName());
                }
            }
        }

        Entry entry = DYE_COLORS.get(id);
        return entry != null ? entry : DYE_COLORS.get(
                "minecraft:" + fallbackFor(id).getSerializedName()
        );
    }

    public static DyeColor fallbackFor(String id) {
        return fallbackFor(id, DyeColor.WHITE);
    }

    public static DyeColor fallbackFor(String id, DyeColor defaultColor) { // modded colors when their mod gets uninstalled
        return switch (id) {
            case "dyenamics:peach", "dyenamics:persimmon", "dyenamics:amber", "dye_depot:coral", "dye_depot:ginger", "dye_depot:tan" -> DyeColor.ORANGE;
            case "dyenamics:aquamarine", "dye_depot:teal" -> DyeColor.CYAN;
            case "dyenamics:fluorescent", "dyenamics:honey", "dye_depot:amber" -> DyeColor.YELLOW;
            case "dyenamics:mint", "dyenamics:spring_green", "dyenamics:conifer", "dye_depot:mint" -> DyeColor.LIME;
            case "dye_depot:olive", "dye_depot:verdant", "dye_depot:forest" -> DyeColor.GREEN;
            case "dyenamics:maroon", "dyenamics:rose", "dye_depot:maroon" -> DyeColor.RED;
            case "dyenamics:bubblegum", "dye_depot:rose" -> DyeColor.PINK;
            case "dyenamics:lavender" -> DyeColor.MAGENTA;
            case "dyenamics:cherenkov", "dye_depot:aqua" -> DyeColor.LIGHT_BLUE;
            case "dyenamics:ultramarine", "dyenamics:navy", "dyenamics:icy_blue", "dye_depot:navy", "dye_depot:slate" -> DyeColor.BLUE;
            case "dyenamics:wine", "dye_depot:indigo" -> DyeColor.PURPLE;
            default -> defaultColor; // also dye_depot.beige
        };
    }

    public static String fromEntity(LivingEntity entity) {
        for (var extractor : ENTITY_EXTRACTORS) {
            String id = extractor.apply(entity);
            if (id != null) return id;
        }
        return "minecraft:" + (
                entity instanceof Sheep sheep && sheep.getColor().getId() <= 15
                        ? sheep.getColor() : DyeColor.WHITE
        ).getSerializedName();
    }

    public static @Nullable String fromDye(Item item) {
        for (var extractor : DYE_EXTRACTORS) {
            String id = extractor.apply(item);
            if (id != null) return id;
        }
        return item instanceof DyeItem dye && dye.getDyeColor().getId() <= 15
                ? "minecraft:" + dye.getDyeColor().getSerializedName() : null;
    }

    public static @Nullable String fromDyeColor(DyeColor dyeColor) {
        if  (dyeColor != null) {
            for (Entry entry : DYE_COLORS.values()) {
                if (entry.dyeColor() == dyeColor) return entry.id();
            }
        }

        return null;
    }

}
