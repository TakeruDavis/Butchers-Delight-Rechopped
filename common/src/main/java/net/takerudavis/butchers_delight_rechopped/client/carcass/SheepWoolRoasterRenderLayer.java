package net.takerudavis.butchers_delight_rechopped.client.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.ProcessingStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class SheepWoolRoasterRenderLayer extends AbstractSheepWoolRenderLayer<RoasterBlockEntity> {

    public SheepWoolRoasterRenderLayer(GeoRenderer<RoasterBlockEntity> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable SheepWoolContext getContext(RoasterBlockEntity animatable) {
        if (!animatable.hasCarcass()) return null;
        ItemStack carcassStack = animatable.getCarcass();
        if (!(carcassStack.getItem() instanceof BlockItem bi)) return null;
        if (!(bi.getBlock() instanceof SheepCarcassBlock)) return null;
        CompoundTag bst = carcassStack.getTagElement("BlockStateTag");
        if (bst == null) return null;
        if (!ProcessingStage.INTACT.getSerializedName().equals(bst.getString(AbstractCarcassBlock.STAGE.getName()))) return null;
        boolean beheaded = "true".equals(bst.getString(AbstractCarcassBlock.BEHEADED.getName()));
        CompoundTag carcassData = CarcassBlockItem.getCarcassData(carcassStack);
        String colorId = carcassData.getString(SheepCarcassBlock.WOOL_COLOR_KEY);
        boolean rainbow = carcassData.getBoolean(SheepCarcassBlock.RAINBOW_MODE);
        int offset = animatable.getBlockPos().hashCode();
        return new SheepWoolContext(beheaded, ColorDictionary.getColorEntry(colorId), SheepCarcassBlock.getWoolTexture(carcassData), rainbow, offset);
    }
}
