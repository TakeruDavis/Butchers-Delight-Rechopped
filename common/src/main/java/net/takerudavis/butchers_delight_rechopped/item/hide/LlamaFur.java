package net.takerudavis.butchers_delight_rechopped.item.hide;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.takerudavis.butchers_delight_rechopped.block.carcass.LlamaCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass.SheepCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.item.carcass.LlamaCarcassBlockItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

final public class LlamaFur extends AbstractFurItem<LlamaHide> {

    public LlamaFur(Properties properties, Supplier<LlamaHide> hide) {
        super(properties, hide);
    }

    @Override
    public ResourceLocation getRackModel() {
        return new ResourceLocation(ButchersConstants.MODID, "block/tanning_rack/hide/llama_fur");
    }

    private static String variant(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(LlamaCarcassBlock.VARIANT_KEY)) return Llama.Variant.CREAMY.getSerializedName();
        return tag.getString(LlamaCarcassBlock.VARIANT_KEY);
    }

    @Override
    public List<ItemStack> getShearDrops(ItemStack stack, RandomSource random) {
        return List.of(SheepCarcassBlock.woolStack(
                LlamaCarcassBlock.variantToColor(variant(stack)).getId(),
                1 + random.nextInt(2))
        );
    }

    @Override
    public float[] getRackTint(ItemStack stack) {
        return switch (variant(stack)) {
            case "brown" -> new float[]{0.573f, 0.373f, 0.141f};
            case "gray" -> new float[]{0.847f, 0.847f, 0.796f};
            case "white" -> new float[]{0.941f, 0.941f, 0.929f};
            default -> new float[]{0.992f, 0.902f, 0.706f};
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(LlamaCarcassBlockItem.variantLine(variant(stack)));
    }

}
