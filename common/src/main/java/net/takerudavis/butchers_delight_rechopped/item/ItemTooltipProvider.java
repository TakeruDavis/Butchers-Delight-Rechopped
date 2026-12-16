package net.takerudavis.butchers_delight_rechopped.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.List;

public interface ItemTooltipProvider {
    default void appendHornTooltip(CompoundTag data, List<Component> tooltip) {

    }

    default void appendWoolTooltip(CompoundTag data, List<Component> tooltip) {

    }

    default void appendVariantTooltip(CompoundTag data, List<Component> tooltip) {

    }

}