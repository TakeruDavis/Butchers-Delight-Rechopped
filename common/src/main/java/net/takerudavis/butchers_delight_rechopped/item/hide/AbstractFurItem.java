package net.takerudavis.butchers_delight_rechopped.item.hide;


abstract public class AbstractFurItem extends AbstractHideItem {

    public AbstractFurItem(Properties properties) {
        super(properties);
    }

    public abstract AbstractHideItem getHide();

}
