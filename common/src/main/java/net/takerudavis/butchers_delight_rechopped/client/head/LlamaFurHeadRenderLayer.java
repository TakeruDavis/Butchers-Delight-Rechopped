package net.takerudavis.butchers_delight_rechopped.client.head;

import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.LlamaHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.carcass.AbstractLlamaFurRenderLayer;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class LlamaFurHeadRenderLayer extends AbstractLlamaFurRenderLayer<AbstractHeadBlockEntity> {
    public LlamaFurHeadRenderLayer(GeoRenderer<AbstractHeadBlockEntity> renderer) { super(renderer); }

    @Override
    protected @Nullable LlamaFurContext getContext(AbstractHeadBlockEntity animatable) {
        if (!(animatable instanceof LlamaHeadBlockEntity llamaHead)) return null;
        String variant = llamaHead.getVariant();
        if (!variant.equals(LlamaCarcassBlock.DYED_LLAMA.toString())) return null;
        String colorId = llamaHead.getWoolColor();
        return new LlamaFurContext(ColorDictionary.getColorEntry(colorId));
    }
}
