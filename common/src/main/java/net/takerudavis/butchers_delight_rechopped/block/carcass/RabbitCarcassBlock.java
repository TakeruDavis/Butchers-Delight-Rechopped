package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.VariantDictionary;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RabbitCarcassBlock extends AbstractCarcassBlock {

    public static final String FRONT_LEFT = "front_left";
    public static final String FRONT_RIGHT = "front_right";
    public static final String HIND_LEFT = "hind_left";
    public static final String HIND_RIGHT = "hind_right";

    public static final ResourceLocation DEFAULT_VARIANT = new ResourceLocation("minecraft", Rabbit.Variant.BROWN.getSerializedName());

    public RabbitCarcassBlock(Properties properties) {
        super("rabbit", properties);
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        // Currently unused since the rabbit carcass doesn't have beheading or limb harvesting stages, but planned for later.
        return List.of(
                new LimbDefinition(Bones.leg(FRONT_LEFT), "tooltip.butchers_delight_rechopped.rabbit_carcass.limb." + Bones.leg(FRONT_LEFT)),
                new LimbDefinition(Bones.leg(FRONT_RIGHT), "tooltip.butchers_delight_rechopped.rabbit_carcass.limb." + Bones.leg(FRONT_RIGHT)),
                new LimbDefinition(Bones.leg(HIND_LEFT), "tooltip.butchers_delight_rechopped.rabbit_carcass.limb." + Bones.leg(HIND_LEFT)),
                new LimbDefinition(Bones.leg(HIND_RIGHT), "tooltip.butchers_delight_rechopped.rabbit_carcass.limb." + Bones.leg(HIND_RIGHT))
        );
    }

    @Override
    public CompoundTag extractAnimalData(LivingEntity entity) {
        if (entity instanceof Rabbit rabbit) {
            if (rabbit.isBaby()) return null;
            CompoundTag data = new CompoundTag();
            ResourceLocation id = VariantDictionary.fromEntity(entity);
            if (id == null) {
                Rabbit.Variant variant = rabbit.getVariant();
                if (variant == Rabbit.Variant.EVIL) variant = Rabbit.Variant.WHITE;
                id = new ResourceLocation("minecraft", variant.getSerializedName());
            }
            data.putString(VARIANT_KEY, id.toString());
            return data;
        }
        return null;
    }

    @Override
    public @Nullable ResourceLocation getOverlay(BlockState state, CompoundTag carcassData) {
        if (!getTextureName(state).equals("base")) return null;
        ResourceLocation id = variantId(carcassData.getString(VARIANT_KEY), DEFAULT_VARIANT);

        ResourceLocation path = new ResourceLocation(
                ButchersConstants.MODID,
                "textures/block/carcass/rabbit/" + id.getNamespace() + "/overlay_"  + id.getPath() + ".png"
        );
        if (!TEXTURE_EXISTS.test(path)) path = new ResourceLocation(ButchersConstants.MODID,
                "textures/block/carcass/rabbit/" + DEFAULT_VARIANT.getNamespace() + "/overlay_" + DEFAULT_VARIANT.getPath() + ".png");

        return path;
    }

    @Override
    public @Nullable ResourceLocation getOriginalSkin(CompoundTag carcassData) {
        ResourceLocation id = variantId(carcassData.getString(VARIANT_KEY), DEFAULT_VARIANT);

        ResourceLocation path = new ResourceLocation(
                ButchersConstants.MODID,
                "textures/block/carcass/rabbit/" + id.getNamespace() + "/"  + id.getPath() + ".png"
        );
        if (!TEXTURE_EXISTS.test(path)) path = new ResourceLocation(ButchersConstants.MODID,
                "textures/block/carcass/rabbit/" + DEFAULT_VARIANT.getNamespace() + "/" + DEFAULT_VARIANT.getPath() + ".png");

        return path;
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
