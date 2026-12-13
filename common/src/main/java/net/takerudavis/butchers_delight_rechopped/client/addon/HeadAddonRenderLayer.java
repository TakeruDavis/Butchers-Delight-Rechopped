package net.takerudavis.butchers_delight_rechopped.client.addon;

import net.minecraft.nbt.ListTag;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;


public class HeadAddonRenderLayer extends AbstractAddonRenderLayer<AbstractHeadBlockEntity> {

    public HeadAddonRenderLayer(GeoRenderer<AbstractHeadBlockEntity> entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    protected @Nullable AddonContext getContext(AbstractHeadBlockEntity animatable) {
        ListTag addonsList = animatable.getAddons();
        if (addonsList.isEmpty()) return null;

        return new AddonContext(animatable.getHeadId(), addonsList);
    }

}
