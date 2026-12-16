package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;

abstract public class AbstractHideItem extends Item {

    public AbstractHideItem(Properties properties) {
        super(properties);
    }

    public abstract ResourceLocation getRackModel();

    public String getNameEffect(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getString(AbstractCarcassBlock.NAME_EFFECT_KEY) : "";
    }

    @Override
    public void appendHoverText(ItemStack itemStack, @Nullable Level level, List<Component> tooltip, TooltipFlag tooltipFlag) {
        super.appendHoverText(itemStack, level, tooltip, tooltipFlag);
        CarcassBlockItem.nameEffectTooltip(itemStack.getTag(), tooltip);
    }

}
