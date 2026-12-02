package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

abstract public class AbstractHideItem extends Item {

    public AbstractHideItem(Properties properties) {
        super(properties);
    }

    public abstract ResourceLocation getRackModel();

}
