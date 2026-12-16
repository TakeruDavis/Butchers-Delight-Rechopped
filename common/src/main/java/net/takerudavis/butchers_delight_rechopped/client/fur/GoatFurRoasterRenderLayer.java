package net.takerudavis.butchers_delight_rechopped.client.fur;

import net.minecraft.world.item.DyeColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.GoatCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoRenderer;

public class GoatFurRoasterRenderLayer extends AbstractGoatFurRenderLayer<RoasterBlockEntity> {

    public GoatFurRoasterRenderLayer(GeoRenderer<RoasterBlockEntity> renderer) {
        super(renderer);
    }

    @Override
    protected @Nullable GoatFurContext getContext(RoasterBlockEntity animatable) {
        if (!animatable.hasCarcass()) return null;
        ItemStack carcassStack = animatable.getCarcass();
        if (!(carcassStack.getItem() instanceof BlockItem bi)) return null;
        if (!(bi.getBlock() instanceof GoatCarcassBlock)) return null;
        CompoundTag bst = carcassStack.getTagElement("BlockStateTag");
        if (bst == null) return null;
        CompoundTag carcassData = CarcassBlockItem.getCarcassData(carcassStack);
        String colorId = carcassData.contains(AbstractCarcassBlock.WOOL_COLOR_KEY)
                ? carcassData.getString(AbstractCarcassBlock.WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();
        return new GoatFurContext(ColorDictionary.getColorEntry(colorId),
                GoatCarcassBlock.furBones(bst.getString(AbstractCarcassBlock.STAGE.getName()), Boolean.parseBoolean(bst.getString(AbstractCarcassBlock.BEHEADED.getName()))));
    }
}
