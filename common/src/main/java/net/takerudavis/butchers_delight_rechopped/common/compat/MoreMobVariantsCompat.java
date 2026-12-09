package net.takerudavis.butchers_delight_rechopped.common.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.VariantDictionary;
import org.jetbrains.annotations.Nullable;

public class MoreMobVariantsCompat {

    private MoreMobVariantsCompat() {}

    public static void init() {
        VariantDictionary.registerExtractor(MoreMobVariantsCompat::extract);
        VariantDictionary.registerDataExtractor(MoreMobVariantsCompat::extractData);
        VariantDictionary.registerSkinResolver(
                "moremobvariants",
                (animal, path) -> new ResourceLocation("moremobvariants", "textures/entity/" + animal + "/" + path + ".png")
        );
        VariantDictionary.registerWoolResolver(
                "moremobvariants",
                (path) -> new ResourceLocation("moremobvariants", "textures/entity/sheep/wool/" + path + ".png")
        );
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
        String raw = nbt.getString("VariantID");

        ResourceLocation id = ResourceLocation.tryParse(raw);
        assert id != null; //already passed in nbt()
        if (id.getPath().equals("default")) return null;

        return ResourceLocation.tryParse(raw);
    }

    private static CompoundTag extractData(LivingEntity entity) {
        if (!(entity instanceof Sheep)) return null;
        CompoundTag nbt = nbt(entity);
        if (nbt == null) return null;

        String hornColor = nbt.getString("HornColour");
        if (hornColor.isEmpty()) return null;

        CompoundTag data = new CompoundTag();
        AbstractCarcassBlock.setHorns(data, SheepCarcassBlock.HORN_BONES);
        data.putString(AbstractCarcassBlock.HORN_COLOR_KEY, "moremobvariants:" + hornColor);

        return data;
    }

}
