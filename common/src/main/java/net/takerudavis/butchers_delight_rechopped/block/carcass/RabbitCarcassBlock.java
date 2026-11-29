package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class RabbitCarcassBlock extends AbstractCarcassBlock {
    public static final String VARIANT_KEY = "Variant";

    public RabbitCarcassBlock(Properties properties) {
        super("rabbit", properties);
    }

    public static final EnumProperty<Rabbit.Variant> VARIANT =
            EnumProperty.create("variant", Rabbit.Variant.class);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    @Override
    protected @NotNull BlockState makeDefaultProperties() {
        return super.makeDefaultProperties().setValue(VARIANT, Rabbit.Variant.BROWN);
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
            data.putString(VARIANT_KEY, variant.getSerializedName());
            return data;
        }
        return null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) return null;
        String variant = CarcassBlockItem.getCarcassData(context.getItemInHand()).getString(VARIANT_KEY);
        for (Rabbit.Variant v : Rabbit.Variant.values()) {
            if (v.getSerializedName().equals(variant)) {
                return state.setValue(VARIANT, v);
            }
        }
        return state;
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

    @Override
    public BlockState getSkinnedState(BlockState state) {
        return super.getSkinnedState(state).setValue(VARIANT, Rabbit.Variant.BROWN);
    }

    public static DyeColor variantToColor(String variant) {
        return switch (variant) {
            case "brown" -> DyeColor.BROWN;
            case "black" -> DyeColor.GRAY;
            case "salt" -> DyeColor.LIGHT_GRAY;
            case "gold" -> DyeColor.YELLOW;
            default -> DyeColor.WHITE;
        };
    }

}
