package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.world.item.DyeColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class GoatFurRenderLayer extends AbstractGoatFurRenderLayer<CarcassBlockEntity> {

    public GoatFurRenderLayer(GeoRenderer<CarcassBlockEntity> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable GoatFurContext getContext(CarcassBlockEntity animatable) {
        BlockState state = animatable.getBlockState();
        if (!(state.getBlock() instanceof GoatCarcassBlock)) return null;
        CompoundTag carcassData = animatable.getCarcassData();
        String colorId = carcassData.contains(AbstractCarcassBlock.WOOL_COLOR_KEY)
                ? carcassData.getString(AbstractCarcassBlock.WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();
        return new GoatFurContext(ColorDictionary.getColorEntry(colorId),
                GoatCarcassBlock.furBones(state.getValue(AbstractCarcassBlock.STAGE).getSerializedName(), state.getValue(AbstractCarcassBlock.BEHEADED)));
    }
}
