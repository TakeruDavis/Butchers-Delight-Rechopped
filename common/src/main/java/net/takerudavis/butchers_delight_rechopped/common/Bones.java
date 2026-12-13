package net.takerudavis.butchers_delight_rechopped.common;

import org.jetbrains.annotations.Nullable;

public class Bones {
    public static final String LEFT = "left";
    public static final String RIGHT = "right";

    private Bones(){}

    private static String part(String base, @Nullable String side) {
        return side == null || side.isEmpty() ? base : base + "_" + side;
    }

    public static String body() {
        return "body";
    }

    public static String spine() {
        return "spine";
    }

    public static String head() {
        return "head";
    }

    public static String head(String side) {
        return part(head(), side);
    }

    public static String neck() {
        return "neck";
    }

    public static String neck(String side) {
        return part(neck(), side);
    }

    public static String horn() {
        return "horn";
    }

    public static String horn(String side) {
        return part(horn(), side);
    }

    public static String leg(String side) {
        return part("leg", side);
    }

    public static String wing(String side) {
        return part("wing", side);
    }

    public static String tail() {
        return "tail";
    }

    public static String tail(String side) {
        return part(tail(), side);
    }

    public static String ear(String side) {
        return part("ear", side);
    }

    public static String wool(String bone) {
        return "wool_" + bone;
    }

    public static String fur(String bone)  {
        return "fur_" + bone;
    }

}
