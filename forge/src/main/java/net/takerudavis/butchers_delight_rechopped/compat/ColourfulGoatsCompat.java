package net.takerudavis.butchers_delight_rechopped.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.takerudavis.butchers_delight_rechopped.ModBlocks;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.common.dict.VariantDictionary;
import org.jetbrains.annotations.Nullable;

public class ColourfulGoatsCompat {

    private ColourfulGoatsCompat() {}

    private static EntityType<? extends LivingEntity> TYPE;

    public static void init() {
        ResourceLocation id = new ResourceLocation("colourfulgoats", "goat");

        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) return;

        TYPE = (EntityType<? extends LivingEntity>) BuiltInRegistries.ENTITY_TYPE.get(id);

        CarcassDictionary.register(ModBlocks.GOAT_CARCASS, TYPE);

        VariantDictionary.registerDataExtractor(ColourfulGoatsCompat::extractData);
    }

    private static @Nullable CompoundTag extractData(LivingEntity entity) {
        if (entity.getType() != TYPE) return null;

        CompoundTag nbt = entity.saveWithoutId(new CompoundTag());

        CompoundTag data = new CompoundTag();

        String color = ColorDictionary.fromDyeColor(DyeColor.byId(nbt.getByte("Colour")));
        if (color != null) data.putString(AbstractCarcassBlock.WOOL_COLOR_KEY, color);

        if (nbt.getBoolean("Sheared")) {
            data.putString(AbstractCarcassBlock.INITIAL_STAGE_KEY, SkinStage.SHEARED.name());
        }
        return data;
    }

}
