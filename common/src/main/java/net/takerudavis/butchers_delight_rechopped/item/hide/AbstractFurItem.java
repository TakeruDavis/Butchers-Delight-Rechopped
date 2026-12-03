package net.takerudavis.butchers_delight_rechopped.item.hide;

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

}
