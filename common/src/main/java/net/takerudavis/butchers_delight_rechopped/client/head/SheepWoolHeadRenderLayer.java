package net.takerudavis.butchers_delight_rechopped.client.head;

import net.minecraft.nbt.CompoundTag;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.SheepHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.carcass.AbstractSheepWoolRenderLayer;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class SheepWoolHeadRenderLayer extends AbstractSheepWoolRenderLayer<AbstractHeadBlockEntity> {
    public SheepWoolHeadRenderLayer(GeoRenderer<AbstractHeadBlockEntity> renderer) { super(renderer); }

    @Override
    protected @Nullable AbstractSheepWoolRenderLayer.SheepWoolContext getContext(AbstractHeadBlockEntity animatable) {
        if (!(animatable instanceof SheepHeadBlockEntity sheepHead)) return null;
        boolean rainbow = sheepHead.isRainbow();
        int offset = animatable.getBlockPos().hashCode();
        String colorId = sheepHead.getWoolColor();
        return new SheepWoolContext(false, ColorDictionary.getColorEntry(colorId), SheepCarcassBlock.getWoolTexture(new CompoundTag()), rainbow, offset);
    }
}
