package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;

import java.util.List;

public class LlamaCarcassBlockItem extends CarcassBlockItem {

    public LlamaCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static Component variantLine(String variant) {
        float[] rgb = ColorDictionary.getColorEntry(LlamaCarcassBlock.variantToColor(variant)).rgb();
        ResourceLocation id = ResourceLocation.tryParse(variant);
        if (id == null) id = LlamaCarcassBlock.DEFAULT_VARIANT;
        return Component.translatable("tooltip.butchers_delight_rechopped.variant",
                variantName("llama", id)
                        .withStyle(style -> style.withColor(TextColor.fromRgb(Mth.color(rgb[0], rgb[1], rgb[2]))))
        );
    }

    @Override
    protected void appendPriorityTooltip(CompoundTag carcassData, List<Component> tooltip) {
        if (!carcassData.contains(LlamaCarcassBlock.VARIANT_KEY)) return;

        String variant = carcassData.getString(LlamaCarcassBlock.VARIANT_KEY);
        tooltip.add(variantLine(variant));
    }

    @Override
    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        CompoundTag rest = carcassData.copy();
        rest.remove(LlamaCarcassBlock.VARIANT_KEY);
        super.appendCarcassDataTooltip(rest, tooltip);
    }
}
