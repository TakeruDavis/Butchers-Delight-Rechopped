package net.takerudavis.butchers_delight_rechopped.item.hide;

import java.util.List;
import org.jetbrains.annotations.Nullable;
import net.takerudavis.butchers_delight_rechopped.item.carcass.SheepCarcassBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

import java.util.function.Supplier;

final public class GoatFur extends AbstractFurItem<GoatHide> {

    public GoatFur(Properties properties, Supplier<GoatHide> hide) {
        super(properties, hide);
    }

    @Override
    public ResourceLocation getRackModel() {
        return new ResourceLocation(ButchersConstants.MODID, "block/tanning_rack/hide/goat_fur");
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(SheepCarcassBlockItem.woolLine(woolColor(stack), false));
    }

}
