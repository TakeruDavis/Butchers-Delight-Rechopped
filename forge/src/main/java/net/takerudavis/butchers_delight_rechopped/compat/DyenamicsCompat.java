package net.takerudavis.butchers_delight_rechopped.compat;

import cy.jdkdigital.dyenamics.Dyenamics;
import cy.jdkdigital.dyenamics.common.entities.DyenamicSheep;
import cy.jdkdigital.dyenamics.common.items.DyenamicDyeItem;
import cy.jdkdigital.dyenamics.core.init.EntityInit;
import cy.jdkdigital.dyenamics.core.util.DyenamicDyeColor;
import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.ModBlocks;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;

public class DyenamicsCompat {

    private DyenamicsCompat() {}

    public static void init() {
        CarcassDictionary.register(ModBlocks.SHEEP_CARCASS, EntityInit.SHEEP.get());

        for (DyenamicDyeColor color : DyenamicDyeColor.dyenamicValues()) {
            ColorDictionary.register(
                    new ColorDictionary.Entry(
                            "dyenamics:" + color.getSerializedName(),
                            color.getColorComponentValues(),
                            "color.dyenamics." + color.getSerializedName(),
                            new ResourceLocation(Dyenamics.MOD_ID, color.getSerializedName() + "_wool"),
                            color.getAnalogue(),
                            color.getLightValue(),
                            null
                    )
            );
        }

        ColorDictionary.registerEntityExtractor(
                entity -> entity instanceof DyenamicSheep ds ? "dyenamics:" + ds.getDyenamicColor().getSerializedName() : null
        );

        ColorDictionary.registerDyeExtractor(
                item -> item instanceof DyenamicDyeItem di ? "dyenamics:" + di.getDyeColor().getSerializedName() : null
        );
    }

}
