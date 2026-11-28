package net.takerudavis.butchers_delight_rechopped.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface ItemTooltipProvider {
    void appendItemTooltip(ItemStack stack, List<Component> tooltip);
}
