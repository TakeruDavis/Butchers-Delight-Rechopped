package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;

import java.util.List;

public class GoatCarcassBlockItem extends CarcassBlockItem {

    public GoatCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static Component hornTooltip(CompoundTag carcassData) {
        boolean left = carcassData.getBoolean(GoatCarcassBlock.LEFT_HORN_KEY);
        boolean right = carcassData.getBoolean(GoatCarcassBlock.RIGHT_HORN_KEY);
        String suffix = left && right ? "both" : left ? "left" : right ? "right" : "none";
        return Component.translatable("tooltip.butchers_delight_rechopped.horns." + suffix)
                .withStyle(ChatFormatting.DARK_GRAY);
    }

    @Override
    protected void appendPriorityTooltip(CompoundTag carcassData, List<Component> tooltip) {
        tooltip.add(hornTooltip(carcassData));
    }

    @Override
    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        CompoundTag rest = carcassData.copy();
        rest.remove(GoatCarcassBlock.LEFT_HORN_KEY);
        rest.remove(GoatCarcassBlock.RIGHT_HORN_KEY);
        super.appendCarcassDataTooltip(rest, tooltip);
    }
}
