package net.takerudavis.butchers_delight_rechopped.common.dict;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class NameEffectDictionary {

    public enum Transition {
        CARCASS_SHEAR,  //carcass side after being sheared
        CARCASS_SKIN,   //carcass side after being skinned
        CARCASS_BEHEAD, //carcass side after being beheaded
        CARCASS_COOKED, //carcass side after being cooked
        HEAD,           //head after beheading carcass
        SKULL,          //skull after cooked from head
        FUR,            //fur after skinning carcass
        HIDE,           //hide after skinning carcass or shearing a fur
    }

    public static final ResourceLocation JEB = new ResourceLocation("minecraft", "jeb");
    public static final ResourceLocation DINNERBONE = new ResourceLocation("minecraft", "dinnerbone");

    private static final List<NameEffect> EFFECTS = new ArrayList<>();

    public record NameEffect(
            ResourceLocation id,
            Predicate<String> target,
            Predicate<String> name,
            Consumer<List<Component>> tooltip,
            Predicate<Transition> survives
    ) {
        public NameEffect(ResourceLocation id, Predicate<String> target, Predicate<String> name, Consumer<List<Component>> tooltip) {
            this(id, target, name, tooltip, transition -> true);
        }

        public NameEffect(ResourceLocation id, Predicate<String> target, Predicate<String> name) {
            this(id, target, name, tooltip -> tooltip.add(defaultTooltip(id)));
        }

        public boolean matches(String geoId, String customName) {
            return target.test(geoId) && name.test(customName);
        }

        private static Component defaultTooltip(ResourceLocation id) {
            String key = "tooltip.butchers_delight_rechopped.name_effect";
            return Component.translatable(key,
                    Component.translatableWithFallback(key + "." + id.getNamespace() + "." + id.getPath(), id.toString())
            ).withStyle(ChatFormatting.GRAY);
        }
    }

    static {
        register(new NameEffect(
                JEB, ButchersConstants.SHEEP_GEO_ID::equals, "jeb_"::equals,
                tooltip -> tooltip.add(rainbowTooltip()),
                Set.of(Transition.CARCASS_SHEAR, Transition.CARCASS_BEHEAD, Transition.HEAD, Transition.FUR)::contains
        ));
        register(new NameEffect(DINNERBONE, geoId -> true, Set.of("Dinnerbone", "Grumm")::contains));
    }

    public static void register(NameEffect effect) {
        EFFECTS.add(effect);
    }

    private static @Nullable NameEffect fromEntity(LivingEntity entity) {
        Component name = entity.getCustomName();
        if (name == null) return null;

        AbstractCarcassBlock carcassBlock = CarcassDictionary.getForEntity(entity.getType());
        if (carcassBlock == null) return null;

        for (NameEffect effect : EFFECTS) {
            if (effect.matches(carcassBlock.getGeoId(), name.getString())) return effect;
        }

        return null;
    }

    public static @Nullable ResourceLocation idFrom(@Nullable CompoundTag data) {
        if (data == null || !data.contains(AbstractCarcassBlock.NAME_EFFECT_KEY)) return null;

        return ResourceLocation.tryParse(data.getString(AbstractCarcassBlock.NAME_EFFECT_KEY));
    }

    public static @Nullable NameEffect fromData(@Nullable CompoundTag data) {
        ResourceLocation id = idFrom(data);
        for (NameEffect effect : EFFECTS) {
            if (effect.id().equals(id)) return effect;
        }
        return null;
    }

    public static void applyData(LivingEntity entity, CompoundTag data) {
        NameEffect effect = fromEntity(entity);
        if (effect != null) data.putString(AbstractCarcassBlock.NAME_EFFECT_KEY, effect.id().toString());
    }

    private static Component rainbowTooltip() {
        String key = "tooltip.butchers_delight_rechopped.name_effect";
        String text = Component.translatable(key + ".minecraft.jeb").getString();
        MutableComponent rainbow = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            float hue = (Util.getMillis() % 3000 / 3000f + i * 0.06f) % 1f;
            int color = Mth.hsvToRgb(hue, 0.6f, 1f);
            rainbow.append(Component.literal(text.substring(i, i + 1)).withStyle(style -> style.withColor(color)));
        }
        return Component.translatable(key, rainbow).withStyle(ChatFormatting.GRAY);
    }

    public static boolean survives(CompoundTag data, Transition transition) {
        NameEffect effect = fromData(data);
        return effect == null || effect.survives().test(transition);
    }

    public static void applyTransition(CompoundTag data, Transition transition) {
        if (!survives(data, transition)) data.remove(AbstractCarcassBlock.NAME_EFFECT_KEY);
    }

    public static void transfer(@Nullable CompoundTag from, ItemStack to, Transition transition) {
        if (from == null || !from.contains(AbstractCarcassBlock.NAME_EFFECT_KEY) || !survives(from, transition)) return;

        to.getOrCreateTag().putString(AbstractCarcassBlock.NAME_EFFECT_KEY, from.getString(AbstractCarcassBlock.NAME_EFFECT_KEY));
    }

}
