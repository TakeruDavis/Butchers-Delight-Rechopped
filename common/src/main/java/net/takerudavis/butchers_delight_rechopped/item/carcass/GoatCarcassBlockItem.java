package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;

import java.util.List;

public class GoatCarcassBlockItem extends CarcassBlockItem {

    public GoatCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected void appendPriorityTooltip(CompoundTag carcassData, List<Component> tooltip) {
        super.appendPriorityTooltip(carcassData, tooltip);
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
