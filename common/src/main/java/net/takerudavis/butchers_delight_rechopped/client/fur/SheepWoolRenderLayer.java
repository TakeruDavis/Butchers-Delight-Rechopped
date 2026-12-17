package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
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
        if (state.getValue(AbstractCarcassBlock.STAGE) != SkinStage.INTACT) return null;
        CompoundTag carcassData = animatable.getCarcassData();
        String colorId = carcassData.getString(SheepCarcassBlock.WOOL_COLOR_KEY);
        NameEffectRenderer effect = NameEffectRenderer.get(carcassData.getString(AbstractCarcassBlock.NAME_EFFECT_KEY));
        int offset = animatable.getBlockPos().hashCode();
        return new SheepWoolContext(state.getValue(AbstractCarcassBlock.BEHEADED), ColorDictionary.getColorEntry(colorId), SheepCarcassBlock.getWoolTexture(carcassData), effect, offset);
    }
}
