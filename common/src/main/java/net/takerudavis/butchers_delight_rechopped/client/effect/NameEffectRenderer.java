package net.takerudavis.butchers_delight_rechopped.client.effect;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public abstract class NameEffectRenderer {

    private static final NameEffectRenderer NONE = new NameEffectRenderer() {};
    private static final Map<ResourceLocation, NameEffectRenderer> RENDERERS = new HashMap<>();

    public static void register(ResourceLocation id, NameEffectRenderer renderer) {
        RENDERERS.put(id, renderer);
    }

    public static NameEffectRenderer get(@Nullable ResourceLocation id) {
        return RENDERERS.getOrDefault(id, NONE);
    }

    public static NameEffectRenderer get(String name) {
        return get(ResourceLocation.tryParse(name));
    }

    public void apply(ModelDraw draw) {}

    public float[] tintIcon(float[] rgb) {
        return rgb;
    }

}
