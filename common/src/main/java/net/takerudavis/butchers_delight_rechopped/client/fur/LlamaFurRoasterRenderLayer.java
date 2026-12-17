package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class LlamaFurRoasterRenderLayer extends AbstractLlamaFurRenderLayer<RoasterBlockEntity> {

    public LlamaFurRoasterRenderLayer(GeoRenderer<RoasterBlockEntity> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable LlamaFurContext getContext(RoasterBlockEntity animatable) {
        if (!animatable.hasCarcass()) return null;
        ItemStack carcassStack = animatable.getCarcass();
        if (!(carcassStack.getItem() instanceof BlockItem bi)) return null;
        if (!(bi.getBlock() instanceof LlamaCarcassBlock)) return null;
        CompoundTag bst = carcassStack.getTagElement("BlockStateTag");
        if (bst == null) return null;
        if (!SkinStage.INTACT.getSerializedName().equals(bst.getString(AbstractCarcassBlock.STAGE.getName()))) return null;
        CompoundTag carcassData = CarcassBlockItem.getCarcassData(carcassStack);
        if (!carcassData.getString(AbstractCarcassBlock.VARIANT_KEY).equals(LlamaCarcassBlock.DYED_LLAMA.toString())) return null;
        String colorId = carcassData.getString(AbstractCarcassBlock.WOOL_COLOR_KEY);
        return new LlamaFurContext(ColorDictionary.getColorEntry(colorId));
    }
}
