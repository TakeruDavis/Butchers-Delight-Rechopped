package net.takerudavis.butchers_delight_rechopped.common.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.dict.ModelAddonDictionary;
import net.takerudavis.butchers_delight_rechopped.common.dict.VariantDictionary;
import net.takerudavis.butchers_delight_rechopped.common.compat.MoreMobVariants.SheepHorns;
import org.jetbrains.annotations.Nullable;

public class MoreMobVariantsCompat {

    private MoreMobVariantsCompat() {}

    public static void init() {
        VariantDictionary.registerVariants(ButchersConstants.SHEEP_GEO_ID, ButchersConstants.COW_GEO_ID, ButchersConstants.PIG_GEO_ID, ButchersConstants.CHICKEN_GEO_ID);
        VariantDictionary.registerExtractor(MoreMobVariantsCompat::extract);
        VariantDictionary.registerSkinResolver(
                "moremobvariants",
                (animal, path) -> new ResourceLocation("moremobvariants", "textures/entity/" + animal + "/" + path + ".png")
        );
        VariantDictionary.registerWoolResolver(
                "moremobvariants",
                (path) -> new ResourceLocation("moremobvariants", "textures/entity/sheep/wool/" + path + ".png")
        );
        ModelAddonDictionary.registerAddon(ButchersConstants.SHEEP_GEO_ID, new SheepHorns());
        ModelAddonDictionary.registerAddon(ButchersConstants.SHEEP_HEAD_ID, new SheepHorns());
        ModelAddonDictionary.registerAddon(ButchersConstants.SHEEP_SKULL_ID, new SheepHorns());
    }

    private static CompoundTag nbt(LivingEntity entity) {
        CompoundTag nbt = entity.saveWithoutId(new CompoundTag());

        String raw = nbt.getString("VariantID");
        if (raw.isEmpty()) return null;
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null || !id.getNamespace().equals("moremobvariants")) return null;

        return nbt;
    }

    private static @Nullable ResourceLocation extract(LivingEntity entity) {
        CompoundTag nbt = nbt(entity);
        if (nbt == null) return null;
        if (entity instanceof Sheep && entity.hasCustomName()
                && entity.getName().getString().equalsIgnoreCase("rainbow"))
            return new ResourceLocation("moremobvariants", "rainbow");

        String raw = nbt.getString("VariantID");

        ResourceLocation id = ResourceLocation.tryParse(raw);
        assert id != null; //already passed in nbt()
        if (id.getPath().equals("default")) return null;

        return ResourceLocation.tryParse(raw);
    }

}
