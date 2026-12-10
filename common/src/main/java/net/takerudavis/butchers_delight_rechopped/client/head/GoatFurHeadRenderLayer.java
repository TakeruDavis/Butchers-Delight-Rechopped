package net.takerudavis.butchers_delight_rechopped.client.head;

import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.GoatHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.carcass.AbstractGoatFurRenderLayer;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

import java.util.List;

public class GoatFurHeadRenderLayer extends AbstractGoatFurRenderLayer<AbstractHeadBlockEntity> {
    public GoatFurHeadRenderLayer(GeoRenderer<AbstractHeadBlockEntity> renderer) { super(renderer); }

    @Override
    protected @Nullable GoatFurContext getContext(AbstractHeadBlockEntity animatable) {
        if (!(animatable instanceof GoatHeadBlockEntity goatHead)) return null;
        if (goatHead.isWorn()) return null; // the beard is hidden on a worn head
        return new GoatFurContext(ColorDictionary.getColorEntry(goatHead.getWoolColor()),
                List.of(Bones.fur(GoatCarcassBlock.BEARD)));
    }
}
