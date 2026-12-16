package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.carcass.RabbitCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

import java.util.List;

public class RabbitCarcassBlockItem extends CarcassBlockItem {

    public RabbitCarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected void appendVariantTooltip(CompoundTag carcassData, List<Component> tooltip) {
        if (!carcassData.contains(RabbitCarcassBlock.VARIANT_KEY)) return;
        String variant = carcassData.getString(RabbitCarcassBlock.VARIANT_KEY);
        ResourceLocation id = ResourceLocation.tryParse(variant);
        if (id == null) id = new ResourceLocation("minecraft", Rabbit.Variant.BROWN.getSerializedName());
        tooltip.add(Component.translatable("tooltip.butchers_delight_rechopped.variant",
                variantName(ButchersConstants.RABBIT_GEO_ID, id)
                        .withStyle(style -> style.withColor(TextColor.fromRgb(
                                RabbitCarcassBlock.variantToColor(variant).getTextColor()))
                        )
                )
        );
    }

    @Override
    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        CompoundTag rest = carcassData.copy();
        rest.remove(RabbitCarcassBlock.VARIANT_KEY);
        super.appendCarcassDataTooltip(rest, tooltip);
    }
}
