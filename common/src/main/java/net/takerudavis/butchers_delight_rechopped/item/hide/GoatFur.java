package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

import java.util.function.Supplier;

final public class GoatFur extends AbstractFurItem<GoatHide> {

    public GoatFur(Properties properties, Supplier<GoatHide> hide) {
        super(properties, hide);
    }

    @Override
    public ResourceLocation getRackModel() {
        return new ResourceLocation(ButchersConstants.MODID, "block/tanning_rack/hide/goat_fur");
    }

}
