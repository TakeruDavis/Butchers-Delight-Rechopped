package net.takerudavis.butchers_delight_rechopped.client.addon;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;


public class ItemAddonRenderLayer extends AbstractAddonRenderLayer<CarcassBlockItem> {

    public ItemAddonRenderLayer(GeoRenderer<CarcassBlockItem> entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    protected @Nullable AddonContext getContext(CarcassBlockItem animatable) {
        if (!(animatable.getBlock() instanceof AbstractCarcassBlock carcassBlock)) return null;
        ItemStack stack = ((GeoItemRenderer<CarcassBlockItem>) getRenderer()).getCurrentItemStack();
        if (stack == null) return null;

        ListTag addonsList = CarcassBlockItem.getCarcassData(stack).getList(AbstractCarcassBlock.ADDONS_KEY, Tag.TAG_COMPOUND);
        if (addonsList.isEmpty()) return null;

        return new AddonContext(carcassBlock.getGeoId(), addonsList);
    }

}
