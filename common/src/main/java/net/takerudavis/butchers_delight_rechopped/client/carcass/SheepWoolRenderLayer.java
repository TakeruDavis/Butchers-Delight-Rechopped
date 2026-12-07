package net.takerudavis.butchers_delight_rechopped.client.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.ProcessingStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class SheepWoolRenderLayer extends AbstractSheepWoolRenderLayer<CarcassBlockEntity> {

    public SheepWoolRenderLayer(GeoRenderer<CarcassBlockEntity> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable SheepWoolContext getContext(CarcassBlockEntity animatable) {
        BlockState state = animatable.getBlockState();
        if (!(state.getBlock() instanceof SheepCarcassBlock)) return null;
        if (state.getValue(AbstractCarcassBlock.STAGE) != ProcessingStage.INTACT) return null;
        CompoundTag carcassData = animatable.getCarcassData();
        String colorId = carcassData.getString(SheepCarcassBlock.WOOL_COLOR_KEY);
        boolean rainbow = carcassData.getBoolean(SheepCarcassBlock.RAINBOW_MODE);
        int offset = animatable.getBlockPos().hashCode();
        return new SheepWoolContext(state.getValue(AbstractCarcassBlock.BEHEADED), ColorDictionary.getColorEntry(colorId), SheepCarcassBlock.getWoolTexture(carcassData), rainbow, offset);
    }
}
