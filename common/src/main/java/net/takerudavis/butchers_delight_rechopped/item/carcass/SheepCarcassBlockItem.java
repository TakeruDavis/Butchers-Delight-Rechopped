package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;

import java.util.List;

public class SheepCarcassBlockItem extends CarcassBlockItem {

    public SheepCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static Component woolLine(String colorId) {
        ColorDictionary.Entry colorEntry = ColorDictionary.getColorEntry(colorId);

        float[] c = colorEntry.rgb();
        int lum = colorEntry.luminosity();
        if (lum > 0) {
            float strength = Mth.clamp(lum / 15f, 0f, 1f);

            float pulse = 0.5f + 0.5f * (float) Math.sin(Util.getMillis() / 350.0);
            float dimFactor = Mth.lerp(strength, 0.85f, 0.72f);
            float whiteMix = 0.55f * strength;

            c[0] = Mth.lerp(pulse, c[0] * dimFactor, Mth.lerp(whiteMix, c[0], 1f));
            c[1] = Mth.lerp(pulse, c[1] * dimFactor, Mth.lerp(whiteMix, c[1], 1f));
            c[2] = Mth.lerp(pulse, c[2] * dimFactor, Mth.lerp(whiteMix, c[2], 1f));
        }
        int rgb = Mth.color(c[0], c[1], c[2]);
        return Component.translatable("item.butchers_delight_rechopped.sheep_carcass.wool_color",
                Component.translatable(colorEntry.translationKey())
                        .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)))
        );
    }

    @Override
    protected void appendPriorityTooltip(CompoundTag carcassData, List<Component> tooltip) {
        if (carcassData.contains(SheepCarcassBlock.WOOL_COLOR_KEY))
            tooltip.add(woolLine(carcassData.getString(SheepCarcassBlock.WOOL_COLOR_KEY)));
        super.appendPriorityTooltip(carcassData, tooltip);
    }

    @Override
    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        CompoundTag rest = carcassData.copy();
        rest.remove(SheepCarcassBlock.WOOL_COLOR_KEY);
        super.appendCarcassDataTooltip(rest, tooltip);
    }
}
