package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

public class GoatFur extends AbstractFurItem {

    public GoatFur(Properties properties) {
        super(properties);
    }

    @Override
    public ResourceLocation getRackModel() {
        return new ResourceLocation(ButchersConstants.MODID, "block/tanning_rack/hide/goat_fur");
    }

    @Override
    public AbstractHideItem getHide() {
        return null;
    }

}
