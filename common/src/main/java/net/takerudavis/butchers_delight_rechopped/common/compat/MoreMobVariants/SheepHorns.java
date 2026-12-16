package net.takerudavis.butchers_delight_rechopped.common.compat.MoreMobVariants;

import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.*;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.common.dict.ModelAddon;
import net.takerudavis.butchers_delight_rechopped.item.CleaverItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;

public class SheepHorns extends ModelAddon<SheepHorns.Data> {


    @Override
    public ResourceLocation id() {
        return new ResourceLocation(ButchersConstants.MODID, "mmv_sheep_horns");
    }

    @Override
    public ResourceLocation model() {
        return new ResourceLocation(ButchersConstants.MODID, "geo/addon/moremobvariants/sheep_horns.geo.json");
    }

    @Override
    public String attachBone() {
        return Bones.head();
    }

    public record Data(String color, CompoundTag horns) implements ModelAddon.Data {
        @Override
        public CompoundTag write() {
            CompoundTag tag = new CompoundTag();
            tag.putString("Color", color);
            tag.put(AbstractCarcassBlock.HORNS_KEY, horns.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).copy());
            return tag;
        }

    }

    private static CompoundTag nbt(LivingEntity entity) {
        CompoundTag nbt = entity.saveWithoutId(new CompoundTag());

        String raw = nbt.getString("VariantID");
        if (raw.isEmpty()) return null;
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null || !id.getNamespace().equals("moremobvariants")) return null;

        return nbt;
    }

    @Override
    public @Nullable Data extract(LivingEntity entity) {
        if (!(entity instanceof Sheep)) return null;
        CompoundTag nbt = nbt(entity);
        if (nbt == null) return null;

        String hornColor = nbt.getString("HornColour");
        if (hornColor.isEmpty()) return null;

        CompoundTag horns = new CompoundTag();
        AbstractCarcassBlock.setHorns(horns, toggleableBones());
        return new Data(hornColor, horns);
    }

    @Override
    protected Data read(CompoundTag data) {
        CompoundTag horns = new CompoundTag();
        horns.put(AbstractCarcassBlock.HORNS_KEY, data.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).copy());
        return new Data(data.getString("Color"), horns);
    }

    @Override
    protected ResourceLocation texture(Data data) {
        return new ResourceLocation("moremobvariants", "textures/entity/sheep/horns/horns_" + data.color() + ".png");
    }

    @Override
    protected List<String> toggleableBones() {
        return List.of(Bones.horn(Bones.LEFT), Bones.horn(Bones.RIGHT));
    }

    @Override
    protected List<String> hiddenBones(Data data) {
        List<String> hidden = new ArrayList<>();
        for (String horn : toggleableBones())
            if (!AbstractCarcassBlock.hasHorn(data.horns(), horn)) hidden.add(horn);
        return hidden;
    }

    @Override
    public void appendTooltip(CompoundTag addonData, List<Component> tooltip) {
        super.appendTooltip(addonData, tooltip);

        ListTag horns = addonData.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING);
        if (!horns.isEmpty()) {
            tooltip.add(CarcassBlockItem.hornTooltip(horns));

            String color = addonData.getString("Color");
            String capitalised = color.isEmpty() ? color : color.substring(0, 1).toUpperCase(Locale.ROOT) + color.substring(1);

            ColorDictionary.Entry colorEntry = ColorDictionary.getColorEntry("*:" + color);

            String vanillaKey = "color.minecraft." + color;
            String key = Language.getInstance().has(vanillaKey)
                    ? vanillaKey
                    : "tooltip.butchers_delight_rechopped.horns.color." + color;

            float[] rgb = colorEntry.rgb();
            MutableComponent colorName = Component.translatableWithFallback(key, capitalised);

            tooltip.add(Component.translatable(
                    "tooltip.butchers_delight_rechopped.horns.color",
                    colorName
                            .withStyle(style -> style.withColor(
                                    TextColor.fromRgb(Mth.color(rgb[0],  rgb[1], rgb[2]))
                            ))
                    ).withStyle(ChatFormatting.GRAY)
            );
        }
    }

    @Override
    public AddonInteractionResult interact(CompoundTag addonData, ItemStack held) {
        if (held.getItem() instanceof AxeItem axeItem && !(axeItem instanceof CleaverItem)) {
            ListTag horns = addonData.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING);

            if (!horns.isEmpty()) {
                horns.remove(0);
                addonData.put(AbstractCarcassBlock.HORNS_KEY, horns);

                String color = addonData.getString("Color");

                return AddonInteractionResult.success(
                        new ResourceLocation(ButchersConstants.MODID, "compat/moremobvariants/sheep/horn_" + color),
                        CommonSounds.CLEAVER_CHOP,
                        new ResourceLocation(ButchersConstants.MODID, "compat/moremobvariants/sheep/horn_brown")
                );
            }
        }

        return AddonInteractionResult.pass();
    }
}
