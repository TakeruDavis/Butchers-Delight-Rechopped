package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;

import java.util.List;

public class SheepCarcassBlockItem extends CarcassBlockItem {

    public SheepCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static float[] rainbowTick(int ticks, float partialTicks, int offset) {
        int i  = ticks / 25 + offset;
        int n  = DyeColor.values().length;
        int k  = Math.floorMod(i, n);
        int l  = Math.floorMod(i + 1, n);
        float f = ((ticks % 25) + partialTicks) / 25.0F;
        float[] a = Sheep.getColorArray(DyeColor.byId(k));
        float[] b = Sheep.getColorArray(DyeColor.byId(l));

        return new float[]{
                Mth.lerp(f, a[0], b[0]),
                Mth.lerp(f, a[1], b[1]),
                Mth.lerp(f, a[2], b[2])
        };
    }

    public static float[] rainbowNow() {
        long now = Util.getMillis();
        return rainbowTick((int) (now / 50), (now % 50) / 50f, 0);
    }

    public static Component woolLine(String colorId, boolean rainbow) {
        float[] c;
        ColorDictionary.Entry colorEntry = ColorDictionary.getColorEntry(colorId);
        if (rainbow) {
            c = rainbowNow();
        } else {
            c = colorEntry.rgb();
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
        }
        int rgb = Mth.color(c[0], c[1], c[2]);
        return Component.translatable("item.butchers_delight_rechopped.sheep_carcass.wool_color",
                Component.translatable(colorEntry.translationKey())
                        .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)))
        );
    }

    @Override
    protected void appendPriorityTooltip(CompoundTag carcassData, List<Component> tooltip) {
        super.appendPriorityTooltip(carcassData, tooltip);
        if (!carcassData.contains(SheepCarcassBlock.WOOL_COLOR_KEY)) return;
        tooltip.add(woolLine(
                carcassData.getString(SheepCarcassBlock.WOOL_COLOR_KEY),
                carcassData.getBoolean(SheepCarcassBlock.RAINBOW_MODE))
        );
    }

    @Override
    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        CompoundTag rest = carcassData.copy();
        rest.remove(SheepCarcassBlock.WOOL_COLOR_KEY);
        rest.remove(SheepCarcassBlock.RAINBOW_MODE);
        super.appendCarcassDataTooltip(rest, tooltip);
    }
}
