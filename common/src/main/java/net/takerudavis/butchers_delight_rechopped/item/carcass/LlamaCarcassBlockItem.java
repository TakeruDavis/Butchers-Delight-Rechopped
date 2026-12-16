package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LlamaCarcassBlockItem extends CarcassBlockItem {

    public LlamaCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static Component variantLine(String variant, @Nullable String colorId) {
        float[] rgb = ColorDictionary.getColorEntry(LlamaCarcassBlock.variantToColor(variant)).rgb();
        ResourceLocation id = ResourceLocation.tryParse(variant);
        if (id == null) id = LlamaCarcassBlock.DEFAULT_VARIANT;
        MutableComponent variantTranslatable = variantName(ButchersConstants.LLAMA_GEO_ID, id);
        if (id.equals(LlamaCarcassBlock.DYED_LLAMA) && colorId != null) {
            ColorDictionary.Entry colorEntry = ColorDictionary.getColorEntry(colorId);
            rgb = colorEntry.rgb();
            variantTranslatable = Component.translatable(
                    "tooltip.butchers_delight_rechopped.variant.dyed_color",
                    Component.translatable(colorEntry.translationKey())
            );
        }
        int color = Mth.color(rgb[0], rgb[1], rgb[2]);
        return Component.translatable("tooltip.butchers_delight_rechopped.variant",
                variantTranslatable.withStyle(style -> style.withColor(TextColor.fromRgb(color)))
        );
    }

    @Override
    protected void appendVariantTooltip(CompoundTag carcassData, List<Component> tooltip) {
        if (!carcassData.contains(LlamaCarcassBlock.VARIANT_KEY)) return;

        String variant = carcassData.getString(LlamaCarcassBlock.VARIANT_KEY);
        String colorId = carcassData.getString(LlamaCarcassBlock.WOOL_COLOR_KEY);
        tooltip.add(variantLine(variant, colorId));
    }

    @Override
    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        CompoundTag rest = carcassData.copy();
        rest.remove(LlamaCarcassBlock.VARIANT_KEY);
        rest.remove(LlamaCarcassBlock.WOOL_COLOR_KEY);
        super.appendCarcassDataTooltip(rest, tooltip);
    }
}
