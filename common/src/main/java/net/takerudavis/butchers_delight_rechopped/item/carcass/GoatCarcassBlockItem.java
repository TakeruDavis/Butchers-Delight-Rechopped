package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.Bones;

import java.util.List;

public class GoatCarcassBlockItem extends CarcassBlockItem {

    public GoatCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static Component hornTooltip(CompoundTag carcassData) {
        boolean left = AbstractCarcassBlock.hasHorn(carcassData, Bones.horn(GoatCarcassBlock.LEFT));
        boolean right = AbstractCarcassBlock.hasHorn(carcassData, Bones.horn(GoatCarcassBlock.RIGHT));
        String suffix = left && right ? "both" : left ? "left" : right ? "right" : "none";
        return Component.translatable("tooltip.butchers_delight_rechopped.horns." + suffix)
                .withStyle(ChatFormatting.DARK_GRAY);
    }

    @Override
    protected void appendPriorityTooltip(CompoundTag carcassData, List<Component> tooltip) {
        tooltip.add(hornTooltip(carcassData));
        if (carcassData.contains(AbstractCarcassBlock.WOOL_COLOR_KEY)) {
            tooltip.add(SheepCarcassBlockItem.woolLine(carcassData.getString(AbstractCarcassBlock.WOOL_COLOR_KEY), false));
        }
    }

    @Override
    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        CompoundTag rest = carcassData.copy();
        rest.remove(AbstractCarcassBlock.HORNS_KEY);
        rest.remove(AbstractCarcassBlock.WOOL_COLOR_KEY);
        super.appendCarcassDataTooltip(rest, tooltip);
    }
}
