package net.takerudavis.butchers_delight_rechopped.client.addon;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;


public class RoasterAddonRenderLayer extends AbstractAddonRenderLayer<RoasterBlockEntity> {

    public RoasterAddonRenderLayer(GeoRenderer<RoasterBlockEntity> entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    protected @Nullable AddonContext getContext(RoasterBlockEntity animatable) {
        if (!animatable.hasCarcass()) return null;
        ItemStack carcassStack = animatable.getCarcass();
        if (!(carcassStack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof AbstractCarcassBlock carcassBlock)) return null;

        ListTag addonsList = CarcassBlockItem.getCarcassData(carcassStack).getList(AbstractCarcassBlock.ADDONS_KEY, Tag.TAG_COMPOUND);
        if (addonsList.isEmpty()) return null;

        return new AddonContext(carcassBlock.getGeoId(), addonsList);
    }

}
