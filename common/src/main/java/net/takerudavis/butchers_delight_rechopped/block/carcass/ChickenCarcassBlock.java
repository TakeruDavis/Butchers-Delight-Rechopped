package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.ProcessingStage;
import net.takerudavis.butchers_delight_rechopped.common.VariantDictionary;

import java.util.List;

public class ChickenCarcassBlock extends AbstractCarcassBlock {

    public static final String LEFT = "left";
    public static final String RIGHT = "right";

    public static final ResourceLocation DEFAULT_VARIANT = new ResourceLocation("minecraft", "temperate");

    public ChickenCarcassBlock(Properties properties) {
        super("chicken", properties);
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        // Currently unused since the chicken carcass doesn't have beheading or limb harvesting stages, but planned for later.
        return List.of(
                new LimbDefinition(Bones.wing(LEFT), "tooltip.butchers_delight_rechopped.chicken_carcass.limb." + Bones.wing(LEFT)),
                new LimbDefinition(Bones.wing(RIGHT), "tooltip.butchers_delight_rechopped.chicken_carcass.limb." + Bones.wing(RIGHT)),
                new LimbDefinition(Bones.leg(LEFT), "tooltip.butchers_delight_rechopped.chicken_carcass.limb." + Bones.leg(LEFT)),
                new LimbDefinition(Bones.leg(RIGHT), "tooltip.butchers_delight_rechopped.chicken_carcass.limb." + Bones.leg(RIGHT))
        );
    }

    @Override
    public CompoundTag extractAnimalData(LivingEntity entity) {
        if (entity instanceof Chicken chicken) {
            if (chicken.isBaby()) return null;
            CompoundTag data = new CompoundTag();
            ResourceLocation id = VariantDictionary.fromEntity(entity);
            if (id == null) id = DEFAULT_VARIANT;
            data.putString(VARIANT_KEY, id.toString());
            return data;
        }
        return null;
    }

    @Override
    protected ResourceLocation getDefaultVariant() {
        return DEFAULT_VARIANT;
    }

    @Override
    protected ResourceLocation getVanillaSkin(ResourceLocation id) {
        return new ResourceLocation("minecraft", "textures/entity/" + getGeoId() + ".png");
    }

    @Override
    public String getTextureName(BlockState state) {
        if (state.getValue(STAGE).compareTo(ProcessingStage.SHEARED) >= 0) {
            return switch (state.getValue(MEAT)) {
                case COOKED -> super.getTextureName(state);
                default -> "plucked";
            };
        }
        return super.getTextureName(state);
    }

    @Override
    public boolean isBeheadable() {
        return false;
    }

    @Override
    public boolean isSkinnable() {
        return false;
    }

    @Override
    public String getShearHint() {
        return "pluck_first";
    }

    @Override
    public ProcessingStage getShearStage() {
        return ProcessingStage.SHEARED;
    }

    @Override
    public ResourceLocation getShearLootTable() {
        return lootTable("shear");
    }

    @Override
    public void processBasic(Level level, BlockPos pos, BlockState state, Player player) {
        evaluateLootTable(lootTable("process_basic"), level, pos, player, null, state);
        level.removeBlock(pos, false);
    }

}
