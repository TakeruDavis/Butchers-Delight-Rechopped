package net.takerudavis.butchers_delight_rechopped.client.effect;

import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;

public class JebEffectRenderer extends NameEffectRenderer {

    @Override
    public void apply(ModelDraw draw) {
        draw.setTint(rainbowTick(draw.getTicks(), draw.getPartialTick(), draw.getPhase()));
    }

    @Override
    public float[] tintIcon(float[] rgb) {
        long now = Util.getMillis();
        return rainbowTick((int) (now / 50), (now % 50) / 50f, 0);
    }

    public static float[] rainbowTick(int ticks, float partialTicks, int offset) {
        int i  = ticks / 25 + offset;
        int n  = DyeColor.values().length;
        int k  = Math.floorMod(i, n);
        int l  = Math.floorMod(i + 1, n);
        float f = ((ticks % 25) + partialTicks) / 25.0F;
        float[] a = Sheep.getColorArray(DyeColor.byId(k));
        float[] b = Sheep.getColorArray(DyeColor.byId(l));

        return new float[]{
                Mth.lerp(f, a[0], b[0]),
                Mth.lerp(f, a[1], b[1]),
                Mth.lerp(f, a[2], b[2])
        };
    }

}
