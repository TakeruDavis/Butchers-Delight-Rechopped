package net.takerudavis.butchers_delight_rechopped.compat;

import cy.jdkdigital.dyenamics.Dyenamics;
import cy.jdkdigital.dyenamics.common.entities.DyenamicSheep;
import cy.jdkdigital.dyenamics.common.items.DyenamicDyeItem;
import cy.jdkdigital.dyenamics.core.init.EntityInit;
import cy.jdkdigital.dyenamics.core.util.DyenamicDyeColor;
import net.minecraft.resources.ResourceLocation;
import net.takerudavis.butchers_delight_rechopped.ModBlocks;
import net.takerudavis.butchers_delight_rechopped.block.CarcassRegistry;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;

public class DyenamicsCompat {

    public static void init() {
        CarcassRegistry.register(ModBlocks.SHEEP_CARCASS, EntityInit.SHEEP.get());

        for (DyenamicDyeColor color : DyenamicDyeColor.dyenamicValues()) {
            ColorDictionary.register(
                    new ColorDictionary.Entry(
                            color.getId(),
                            color.getColorComponentValues(),
                            "color.dyenamics." + color.getSerializedName(),
                            new ResourceLocation(Dyenamics.MOD_ID, color.getSerializedName() + "_wool"),
                            color.getAnalogue(),
                            color.getLightValue()
                    )
            );
        }

        ColorDictionary.registerSheepExtractor(
                entity -> entity instanceof DyenamicSheep ds ? ds.getDyenamicColor().getId() : null
        );

        ColorDictionary.registerDyeExtractor(
                item -> item instanceof DyenamicDyeItem di ? di.getDyeColor().getId() : null
        );
    }

}
