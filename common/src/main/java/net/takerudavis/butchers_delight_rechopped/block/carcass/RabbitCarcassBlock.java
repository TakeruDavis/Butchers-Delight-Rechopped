package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;

import java.util.List;

public class RabbitCarcassBlock extends AbstractCarcassBlock {
    public RabbitCarcassBlock(Properties properties) {
        super("rabbit", properties);
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        // Currently unused since the rabbit carcass doesn't have beheading or limb harvesting stages, but planned for later.
        return List.of(
                new LimbDefinition("leg_front_left", "Left Front Leg"),
                new LimbDefinition("leg_front_right", "Right Front Leg"),
                new LimbDefinition("leg_hind_left", "Left Hind Leg"),
                new LimbDefinition("leg_hind_right", "Right Hind Leg")
        );
    }

    @Override
    public CompoundTag extractAnimalData(LivingEntity entity) {
        if (entity instanceof Rabbit rabbit) {
            if (rabbit.isBaby()) return null;
            CompoundTag data = new CompoundTag();
            Rabbit.Variant variant = rabbit.getVariant();
            if (variant == Rabbit.Variant.EVIL) variant = Rabbit.Variant.WHITE;
            data.putString(VARIANT_KEY, "minecraft:" + variant.getSerializedName());
            return data;
        }
        return null;
    }

    @Override
    public boolean isBeheadable() {
        return false;
    }

    @Override
    public void processBasic(Level level, BlockPos pos, BlockState state, Player player) {
        evaluateLootTable(lootTable("process_basic"), level, pos, player, null, state);
        level.removeBlock(pos, false);
    }

    @Override
    public void onSkinned(CompoundTag carcassData) {
        carcassData.remove(VARIANT_KEY);
    }

    public static DyeColor variantToColor(String variant) {
        return switch (variant) {
            case "minecraft:brown" -> DyeColor.BROWN;
            case "minecraft:black" -> DyeColor.GRAY;
            case "minecraft:salt" -> DyeColor.LIGHT_GRAY;
            case "minecraft:gold" -> DyeColor.YELLOW;
            default -> DyeColor.WHITE;
        };
    }

}
