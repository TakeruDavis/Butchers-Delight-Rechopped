package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class LlamaFurRenderLayer extends AbstractLlamaFurRenderLayer<CarcassBlockEntity> {

    public LlamaFurRenderLayer(GeoRenderer<CarcassBlockEntity> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable LlamaFurContext getContext(CarcassBlockEntity animatable) {
        BlockState state = animatable.getBlockState();
        if (!(state.getBlock() instanceof LlamaCarcassBlock)) return null;
        if (state.getValue(AbstractCarcassBlock.STAGE) != SkinStage.INTACT) return null;
        CompoundTag carcassData = animatable.getCarcassData();
        if (!carcassData.getString(AbstractCarcassBlock.VARIANT_KEY).equals(LlamaCarcassBlock.DYED_LLAMA.toString())) return null;
        String colorId = carcassData.getString(AbstractCarcassBlock.WOOL_COLOR_KEY);
        return new LlamaFurContext(ColorDictionary.getColorEntry(colorId));
    }
}
