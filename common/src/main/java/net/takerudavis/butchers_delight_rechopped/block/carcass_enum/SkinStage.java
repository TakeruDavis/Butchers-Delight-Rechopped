package net.takerudavis.butchers_delight_rechopped.block.carcass_enum;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum SkinStage implements StringRepresentable {

    INTACT("intact"),
    SHEARED("sheared"),
    SKINNED("skinned");

    private final String name;

    SkinStage(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }

}
