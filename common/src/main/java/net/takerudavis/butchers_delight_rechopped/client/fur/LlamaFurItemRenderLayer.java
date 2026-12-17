package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class LlamaFurItemRenderLayer extends AbstractLlamaFurRenderLayer<CarcassBlockItem> {

    public LlamaFurItemRenderLayer(GeoRenderer<CarcassBlockItem> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable LlamaFurContext getContext(CarcassBlockItem animatable) {
        if (!(animatable.getBlock() instanceof LlamaCarcassBlock)) return null;
        ItemStack stack = ((GeoItemRenderer<CarcassBlockItem>) getRenderer()).getCurrentItemStack();
        if (stack == null) return null;
        CompoundTag bst = stack.getTagElement("BlockStateTag");
        if (bst == null) return null;
        if (!SkinStage.INTACT.getSerializedName().equals(bst.getString(AbstractCarcassBlock.STAGE.getName()))) return null;
        CompoundTag carcassData = CarcassBlockItem.getCarcassData(stack);
        if (!carcassData.getString(AbstractCarcassBlock.VARIANT_KEY).equals(LlamaCarcassBlock.DYED_LLAMA.toString())) return null;
        String colorId = carcassData.getString(AbstractCarcassBlock.WOOL_COLOR_KEY);
        return new LlamaFurContext(ColorDictionary.getColorEntry(colorId));
    }
}
