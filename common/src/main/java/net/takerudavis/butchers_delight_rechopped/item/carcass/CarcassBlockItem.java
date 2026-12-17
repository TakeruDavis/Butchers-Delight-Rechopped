package net.takerudavis.butchers_delight_rechopped.item.carcass;

import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.common.Configs;
import net.takerudavis.butchers_delight_rechopped.common.dict.NameEffectDictionary;
import net.takerudavis.butchers_delight_rechopped.common.dict.VariantDictionary;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.takerudavis.butchers_delight_rechopped.common.Bones;

public class CarcassBlockItem extends BlockItem implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public CarcassBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    private static final RawAnimation ANIM_PLACED = RawAnimation.begin().thenLoop("placed");

    private static final Set<String> HANDLED_TOOLTIP_KEYS = Set.of(
            AbstractCarcassBlock.LIMBS_REMOVED_KEY,
            AbstractCarcassBlock.HORNS_KEY,
            AbstractCarcassBlock.VARIANT_KEY,
            AbstractCarcassBlock.ADDONS_KEY,
            AbstractCarcassBlock.NAME_EFFECT_KEY
    );

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "pose", 0, state -> {
            state.getController().setAnimation(ANIM_PLACED);
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && !stack.hasTag() && getBlock() instanceof AbstractCarcassBlock acb)
            stack.setTag(acb.getCreativeStack().getTag());
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static Component hornTooltip(CompoundTag carcassData) {
        return hornTooltip(carcassData.getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING));
    }

    public static Component hornTooltip(ListTag horns) {
        boolean left = horns.contains(StringTag.valueOf(Bones.horn(Bones.LEFT)));
        boolean right = horns.contains(StringTag.valueOf(Bones.horn(Bones.RIGHT)));
        String suffix = left && right ? "both" : left ? "left" : right ? "right" : "none";
        return Component.translatable("tooltip.butchers_delight_rechopped.horns." + suffix)
                .withStyle(ChatFormatting.GRAY);
    }

    public static CompoundTag getCarcassData(ItemStack stack) {
        CompoundTag bet = stack.getTagElement("BlockEntityTag");
        return bet != null && bet.contains("CarcassData") ? bet.getCompound("CarcassData") : new CompoundTag();
    }

    public static MutableComponent variantName(String animal, ResourceLocation id) {
        String key  = "tooltip.butchers_delight_rechopped.variant." + animal + "." + id.getNamespace() + "." + id.getPath();
        StringBuilder fallbackName = new StringBuilder();
        for (String word : id.getPath().split("_")) {
            if (word.isEmpty()) continue;
            if (!fallbackName.isEmpty()) fallbackName.append(" ");
            fallbackName.append(word.substring(0, 1).toUpperCase(Locale.ROOT))
                    .append(word.substring(1));
        }
        return Component.translatableWithFallback(key, fallbackName.toString());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        CompoundTag tag = stack.getTag();
        if (tag == null) return;

        CompoundTag bst = tag.getCompound("BlockStateTag");
        CompoundTag carcassData = getCarcassData(stack);

        appendPriorityTooltip(carcassData, tooltip);
        if (getBlock() instanceof AbstractCarcassBlock acb) {
            AbstractCarcassBlock.appendAddonTooltips(
                    acb.getGeoId(),
                    carcassData.getList(AbstractCarcassBlock.ADDONS_KEY, Tag.TAG_COMPOUND), tooltip
            );
        }
        nameEffectTooltip(carcassData, tooltip);

        if (!Configs.TooltipDetail.shows(Configs.TooltipDetail.EXTENDED)) return;

        if (bst.contains(AbstractCarcassBlock.STAGE.getName())) {
            String baseKey = "tooltip.butchers_delight_rechopped.stage."
                    + bst.getString(AbstractCarcassBlock.STAGE.getName());
            String specificKey = getBlock() instanceof AbstractCarcassBlock acb
                    ? baseKey + "." + acb.getGeoId() : null;
            String key = specificKey != null && Language.getInstance().has(specificKey)
                    ? specificKey : baseKey;

            tooltip.add(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
        }
        String cut = bst.getString(AbstractCarcassBlock.CUT.getName());
        if (!cut.isEmpty() && !cut.equals(CutStage.WHOLE.getSerializedName())) {
            tooltip.add(Component.translatable("tooltip.butchers_delight_rechopped.cut." + cut)
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        if (bst.contains(AbstractCarcassBlock.MEAT.getName())) {
            tooltip.add(Component.translatable("tooltip.butchers_delight_rechopped.meat."
                    + bst.getString(AbstractCarcassBlock.MEAT.getName())).withStyle(ChatFormatting.DARK_GRAY));
        }
        if ("true".equals(bst.getString(AbstractCarcassBlock.BEHEADED.getName()))) {
            tooltip.add(Component.translatable("tooltip.butchers_delight_rechopped.beheaded")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        appendCarcassDataTooltip(carcassData, tooltip);
    }

    protected void appendPriorityTooltip(CompoundTag carcassData, List<Component> tooltip) {
        if (!(getBlock() instanceof AbstractCarcassBlock)) return;
        appendVariantTooltip(carcassData, tooltip);
        if (carcassData.contains(AbstractCarcassBlock.HORNS_KEY)) tooltip.add(hornTooltip(carcassData));
    }

    protected void appendVariantTooltip(CompoundTag carcassData, List<Component> tooltip) {
        if (!(getBlock() instanceof AbstractCarcassBlock acb)) return;
        variantTooltip(acb.getGeoId(), carcassData, tooltip);
    }

    public static void variantTooltip(String animal, CompoundTag carcassData, List<Component> tooltip) {
        if (!carcassData.contains(AbstractCarcassBlock.VARIANT_KEY) || !VariantDictionary.hasVariants(animal))
            return;

        ResourceLocation id = ResourceLocation.tryParse(carcassData.getString(AbstractCarcassBlock.VARIANT_KEY));
        if (id == null) return;

        tooltip.add(
                Component.translatable(
                        "tooltip.butchers_delight_rechopped.variant", variantName(animal, id)
                ).withStyle(ChatFormatting.GRAY)
        );
    }

    public static void nameEffectTooltip(CompoundTag data, List<Component> tooltip) {
        NameEffectDictionary.NameEffect effect = NameEffectDictionary.fromData(data);
        if (effect != null) effect.tooltip().accept(tooltip);
    }

    protected void appendCarcassDataTooltip(CompoundTag carcassData, List<Component> tooltip) {
        if (!Configs.TooltipDetail.shows(Configs.TooltipDetail.DETAILED)) return;
        if (getBlock() instanceof AbstractCarcassBlock acb) {
            List<AbstractCarcassBlock.LimbDefinition> limbs = acb.getLimbs();
            if (!limbs.isEmpty()) {
                List<Component> removed = new ArrayList<>();
                for (int i : carcassData.getIntArray(AbstractCarcassBlock.LIMBS_REMOVED_KEY)) {
                    if (i >= 0 && i < limbs.size()) removed.add(Component.translatable(limbs.get(i).translationKey()));
                }
                if (!removed.isEmpty()) {
                    tooltip.add(Component.translatable("tooltip.butchers_delight_rechopped.removed_limbs")
                            .withStyle(ChatFormatting.DARK_GRAY));
                    for (Component label : removed) {
                        tooltip.add(Component.literal("  • ").append(label).withStyle(ChatFormatting.DARK_GRAY));
                    }
                }
            }
        }
        for (String key : carcassData.getAllKeys()) {
            if (HANDLED_TOOLTIP_KEYS.contains(key)) continue;
            tooltip.add(Component.literal(key + ": " + carcassData.get(key)).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
