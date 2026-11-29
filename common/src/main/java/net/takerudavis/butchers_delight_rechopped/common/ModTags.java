package net.takerudavis.butchers_delight_rechopped.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {

    public static final TagKey<Item> SKINNING_TOOLS =
            TagKey.create(Registries.ITEM, new ResourceLocation(ButchersConstants.MODID, "skinning_tools"));

}
