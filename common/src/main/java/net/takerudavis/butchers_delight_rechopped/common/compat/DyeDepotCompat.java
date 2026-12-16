package net.takerudavis.butchers_delight_rechopped.common.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;

public class DyeDepotCompat {

    private DyeDepotCompat() {}

    public static void init() {
        for (DyeColor color : DyeColor.values()) {
            if (color.getId() <= 15) continue; //skip vanilla colors
            ColorDictionary.register(
                    new ColorDictionary.Entry(
                            "dye_depot:" + color.getSerializedName(),
                            color.getTextureDiffuseColors(),
                            "color.minecraft." + color.getSerializedName(),
                            new ResourceLocation("dye_depot", color.getSerializedName() + "_wool"),
                            ColorDictionary.fallbackFor("dye_depot:" + color.getSerializedName()),
                            0,
                            color
                    )
            );
        }

        ColorDictionary.registerEntityExtractor(
                entity -> entity instanceof Sheep s && s.getColor().getId() >= 16
                        ? "dye_depot:" + s.getColor().getSerializedName() : null
        );

        ColorDictionary.registerDyeExtractor(
                item -> item instanceof DyeItem di && di.getDyeColor().getId() >= 16
                        ? "dye_depot:" + di.getDyeColor().getSerializedName() : null
        );
    }

}
