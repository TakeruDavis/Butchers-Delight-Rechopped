package net.takerudavis.butchers_delight_rechopped.common;

import java.util.function.Supplier;

public class Configs {

    public enum TooltipDetail {
        BASIC,
        EXTENDED,
        DETAILED;

        public static Supplier<TooltipDetail> current = () -> BASIC;

        public static boolean shows(TooltipDetail tooltipDetail) {
            return current.get().compareTo(tooltipDetail) >= 0;
        }
    }

}
