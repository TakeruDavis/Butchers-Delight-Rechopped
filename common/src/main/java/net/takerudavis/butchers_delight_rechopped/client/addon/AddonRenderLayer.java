package net.takerudavis.butchers_delight_rechopped.client.addon;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class AddonRenderLayer extends AbstractAddonRenderLayer<CarcassBlockEntity> {

    public AddonRenderLayer(GeoRenderer<CarcassBlockEntity> entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    protected @Nullable AddonContext getContext(CarcassBlockEntity animatable) {
        if (!(animatable.getBlockState().getBlock() instanceof AbstractCarcassBlock carcassBlock)) return null;

        ListTag addonsList = animatable.getCarcassData().getList(AbstractCarcassBlock.ADDONS_KEY, Tag.TAG_COMPOUND);
        if (addonsList.isEmpty()) return null;
        
        return new AddonContext(carcassBlock.getGeoId(), addonsList);
    }

}
