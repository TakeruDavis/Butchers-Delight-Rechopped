package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

abstract public class AbstractFurItem<T extends AbstractHideItem> extends AbstractHideItem {

    private final Supplier<T> hide;

    public AbstractFurItem(Properties properties, Supplier<T> hide) {
        super(properties);
        this.hide = hide;
    }

    public T getHide() {
        return hide.get();
    }

    public String woolColor(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(AbstractCarcassBlock.WOOL_COLOR_KEY)) return defaultWoolColor(stack);
        return tag.getString(AbstractCarcassBlock.WOOL_COLOR_KEY);
    }

    protected String defaultWoolColor(ItemStack stack) {
        return "minecraft:" + DyeColor.WHITE.getSerializedName();
    }

    public boolean applyDye(ItemStack stack, String colorId) {
        if (woolColor(stack).equals(colorId)) return false;
        stack.getOrCreateTag().putString(AbstractCarcassBlock.WOOL_COLOR_KEY, colorId);
        return true;
    }

    protected int maxShearCount() {
        return 3;
    }

    public List<ItemStack> getShearDrops(ItemStack stack, RandomSource random) {
        return List.of(SheepCarcassBlock.woolStack(woolColor(stack), 1 + random.nextInt(maxShearCount())));
    }

    public float[] getRackTint(ItemStack stack) {
        return ColorDictionary.getColorEntry(woolColor(stack)).rgb();
    }

    public int getRackLuminosity(ItemStack stack) {
        return ColorDictionary.getColorEntry(woolColor(stack)).luminosity();
    }

    public boolean isRainbow(ItemStack stack) {
        return false;
    }

}
