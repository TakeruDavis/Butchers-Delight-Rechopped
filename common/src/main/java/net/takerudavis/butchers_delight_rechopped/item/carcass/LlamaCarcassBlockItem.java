package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;

import java.util.List;

public class LlamaCarcassBlockItem extends CarcassBlockItem {

    public LlamaCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static Component variantLine(String variant) {
        return Component.translatable("tooltip.butchers_delight_rechopped.variant",
                        Component.translatable("tooltip.butchers_delight_rechopped.variant.llama." + variant))
                .withStyle(style -> style.withColor(TextColor.fromRgb(
                        LlamaCarcassBlock.variantToColor(variant).getTextColor())));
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
