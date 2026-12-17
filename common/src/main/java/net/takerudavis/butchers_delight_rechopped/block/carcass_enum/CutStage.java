package net.takerudavis.butchers_delight_rechopped.block.carcass_enum;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum CutStage implements StringRepresentable {

    WHOLE("whole"),
    DELIMBED("delimbed"),
    BUTCHERED("butchered");

    private final String name;

    CutStage(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }

}
