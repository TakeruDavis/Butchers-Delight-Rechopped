package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.SheepCarcassBlockItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

final public class SheepFur extends AbstractFurItem<SheepHide> {

    public SheepFur(Properties properties, Supplier<SheepHide> hide) {
        super(properties, hide);
    }

    @Override
    public ResourceLocation getRackModel() {
        return new ResourceLocation(ButchersConstants.MODID, "block/tanning_rack/hide/sheep_fur");
    }

    public static String woolColor(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(SheepCarcassBlock.WOOL_COLOR_KEY)) return "minecraft:" + DyeColor.WHITE.getSerializedName();
        return tag.getString(SheepCarcassBlock.WOOL_COLOR_KEY);
    }

    @Override
    public List<ItemStack> getShearDrops(ItemStack stack, RandomSource random) {
        return List.of(SheepCarcassBlock.woolStack(woolColor(stack), 1 + random.nextInt(3)));
    }

    @Override
    public boolean isRainbow(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return (tag != null && tag.getBoolean(SheepCarcassBlock.RAINBOW_MODE));
    }

    @Override
    public float[] getRackTint(ItemStack stack) {
         return ColorDictionary.getColorEntry(woolColor(stack)).rgb();
    }

    @Override
    public int getRackLuminosity(ItemStack stack) {
        return ColorDictionary.getColorEntry(woolColor(stack)).luminosity();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(SheepCarcassBlockItem.woolLine(woolColor(stack), isRainbow(stack)));
    }

}
