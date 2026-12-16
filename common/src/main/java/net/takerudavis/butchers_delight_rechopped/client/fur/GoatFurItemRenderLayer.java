package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.world.item.DyeColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class GoatFurItemRenderLayer extends AbstractGoatFurRenderLayer<CarcassBlockItem> {

    public GoatFurItemRenderLayer(GeoRenderer<CarcassBlockItem> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable GoatFurContext getContext(CarcassBlockItem animatable) {
        if (!(animatable.getBlock() instanceof GoatCarcassBlock)) return null;
        ItemStack stack = ((GeoItemRenderer<CarcassBlockItem>) getRenderer()).getCurrentItemStack();
        if (stack == null) return null;
        CompoundTag bst = stack.getTagElement("BlockStateTag");
        if (bst == null) return null;
        CompoundTag carcassData = CarcassBlockItem.getCarcassData(stack);
        String colorId = carcassData.contains(AbstractCarcassBlock.WOOL_COLOR_KEY)
                ? carcassData.getString(AbstractCarcassBlock.WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();
        return new GoatFurContext(ColorDictionary.getColorEntry(colorId),
                GoatCarcassBlock.furBones(bst.getString(AbstractCarcassBlock.STAGE.getName()), Boolean.parseBoolean(bst.getString(AbstractCarcassBlock.BEHEADED.getName()))));
    }
}
