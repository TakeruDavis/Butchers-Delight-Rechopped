package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

abstract public class AbstractFurItem<T extends AbstractHideItem> extends AbstractHideItem {

    private final Supplier<T> hide;

    public AbstractFurItem(Properties properties, Supplier<T> hide) {
        super(properties);
        this.hide = hide;
    }

    public T getHide() {
        return hide.get();
    }

    public boolean isRainbow(ItemStack stack) {
        return false;
    }

    public float[] getRackTint(ItemStack stack) {
        return new float[] {1f, 1f, 1f};
    }

}
