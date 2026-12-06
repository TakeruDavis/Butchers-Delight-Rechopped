package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.List;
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

    public List<ItemStack> getShearDrops(ItemStack stack, RandomSource random) {
        return List.of();
    }

    public boolean isRainbow(ItemStack stack) {
        return false;
    }

    public float[] getRackTint(ItemStack stack) {
        return new float[] {1f, 1f, 1f};
    }

    public int getRackLuminosity(ItemStack stack) {
        return 0;
    }

}
