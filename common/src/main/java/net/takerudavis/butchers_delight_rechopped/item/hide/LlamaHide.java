package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

final public class LlamaHide extends AbstractHideItem {

    public LlamaHide(Properties properties) {
        super(properties);
    }

    @Override
    public ResourceLocation getRackModel() {
        return new ResourceLocation(ButchersConstants.MODID, "block/tanning_rack/hide/llama_hide");
    }

}
