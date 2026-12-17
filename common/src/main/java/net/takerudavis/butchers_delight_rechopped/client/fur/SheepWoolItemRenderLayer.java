package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class SheepWoolItemRenderLayer extends AbstractSheepWoolRenderLayer<CarcassBlockItem> {

    public SheepWoolItemRenderLayer(GeoRenderer<CarcassBlockItem> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable SheepWoolContext getContext(CarcassBlockItem animatable) {
        if (!(animatable.getBlock() instanceof SheepCarcassBlock)) return null;
        ItemStack stack = ((GeoItemRenderer<CarcassBlockItem>) getRenderer()).getCurrentItemStack();
        if (stack == null) return null;
        CompoundTag bst = stack.getTagElement("BlockStateTag");
        if (bst == null) return null;
        if (!SkinStage.INTACT.getSerializedName().equals(bst.getString(AbstractCarcassBlock.STAGE.getName()))) return null;
        boolean beheaded = "true".equals(bst.getString(AbstractCarcassBlock.BEHEADED.getName()));
        CompoundTag carcassData = CarcassBlockItem.getCarcassData(stack);
        String colorId = carcassData.getString(SheepCarcassBlock.WOOL_COLOR_KEY);
        NameEffectRenderer effect = NameEffectRenderer.get(carcassData.getString(AbstractCarcassBlock.NAME_EFFECT_KEY));
        return new SheepWoolContext(beheaded, ColorDictionary.getColorEntry(colorId), SheepCarcassBlock.getWoolTexture(carcassData), effect, 0);
    }
}
