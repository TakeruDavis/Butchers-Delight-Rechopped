package net.takerudavis.butchers_delight_rechopped.common;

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

    private static final Map<Integer, Entry> DYE_COLORS = new HashMap<>();

    private static final List<Function<LivingEntity, Integer>> SHEEP_EXTRACTORS = new ArrayList<>();

    private static final List<Function<Item, Integer>> DYE_EXTRACTORS = new ArrayList<>();

    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);

    public record Entry(
            int id,
            float[] rgb,
            String translationKey,
            ResourceLocation woolBlockId,
            DyeColor vanillaFallback,
            int luminosity
    ) {
        @Override
        public float[] rgb() {
            return rgb.clone();
        }
    }

    static {
        for (DyeColor dyeColor : DyeColor.values()) {
            DYE_COLORS.put(
                    dyeColor.getId(),
                    new Entry(
                            dyeColor.getId(),
                            dyeColor.getTextureDiffuseColors(),
                                "color.minecraft." + dyeColor.getSerializedName(),
                                new ResourceLocation("minecraft", dyeColor.getName() + "_wool"),
                            dyeColor,
                            0
                    )
            );
        }
    }

    public static void register(Entry entry) {
        DYE_COLORS.put(entry.id(), entry);
    }

    public static void registerSheepExtractor(Function<LivingEntity, Integer> extractor) {
        SHEEP_EXTRACTORS.add(extractor);
    }

    public static void registerDyeExtractor(Function<Item, Integer> extractor) {
        DYE_EXTRACTORS.add(extractor);
    }

    public static Entry getColorEntry(int id) {
        Entry entry = DYE_COLORS.get(id);
        return entry != null ? entry : DYE_COLORS.get(fallbackFor(id).getId());
    }

    private static DyeColor fallbackFor(int id) { //Dyenamics colors if Dyenamics gets uninstalled
        return switch (id) {
            case 16, 23, 25 -> DyeColor.ORANGE;      // peach, persimmon, amber
            case 17 -> DyeColor.CYAN;                // aquamarine
            case 18, 26 -> DyeColor.YELLOW;          // fluorescent, honey
            case 19, 28, 33 -> DyeColor.LIME;        // mint, spring_green, conifer
            case 20, 29 -> DyeColor.RED;             // maroon, rose
            case 21 -> DyeColor.PINK;                // bubblegum
            case 22 -> DyeColor.MAGENTA;             // lavender
            case 24 -> DyeColor.LIGHT_BLUE;          // cherenkov
            case 27, 30, 31 -> DyeColor.BLUE;        // ultramarine, navy, icy_blue
            case 32 -> DyeColor.PURPLE;              // wine
            default -> DyeColor.WHITE;
        };
    }

    public static int fromSheep(LivingEntity entity) {
        for (var extractor : SHEEP_EXTRACTORS) {
            Integer id = extractor.apply(entity);
            if (id != null) return id;
        }
        return entity instanceof Sheep sheep ? sheep.getColor().getId() : DyeColor.WHITE.getId();
    }

    public static @Nullable Integer fromDye(Item item) {
        for (var extractor : DYE_EXTRACTORS) {
            Integer id = extractor.apply(item);
            if (id != null) return id;
        }
        return item instanceof DyeItem dye ? dye.getDyeColor().getId() : null;
    }

}
