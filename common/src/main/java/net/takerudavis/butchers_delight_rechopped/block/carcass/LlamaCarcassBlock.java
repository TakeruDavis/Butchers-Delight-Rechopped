package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.AbstractHookableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.IRoastableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.MeatState;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.dict.VariantDictionary;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.fur.LlamaFurItemRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.fur.LlamaFurRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.fur.LlamaFurRoasterRenderLayer;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;

import java.util.ArrayList;
import java.util.List;

public class LlamaCarcassBlock extends AbstractHookableCarcassBlock implements IRoastableCarcassBlock {

    public static final String FRONT_LEFT = "front_left";
    public static final String FRONT_RIGHT = "front_right";
    public static final String HIND_LEFT = "hind_left";
    public static final String HIND_RIGHT = "hind_right";

    public static final ResourceLocation DEFAULT_VARIANT = new ResourceLocation("minecraft", Llama.Variant.CREAMY.getSerializedName());

    public static final ResourceLocation DYED_LLAMA = new ResourceLocation(ButchersConstants.MODID, "dyed");

    public static ResourceLocation SHEARED_OVERRIDE = null;

    public LlamaCarcassBlock(Properties properties) {
        super(ButchersConstants.LLAMA_GEO_ID, properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ColorDictionary.LIGHT);
    }

    protected static void syncLight(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (!(level.getBlockEntity(pos) instanceof CarcassBlockEntity be)) return;
        int lum = state.getValue(STAGE) == SkinStage.INTACT ?
                ColorDictionary.getColorEntry(be.getCarcassData().getString(WOOL_COLOR_KEY)).luminosity() : 0;

        if (state.getValue(ColorDictionary.LIGHT) != lum) {
            level.setBlock(pos, state.setValue(ColorDictionary.LIGHT, lum), Block.UPDATE_ALL);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        super.setPlacedBy(level, blockPos, blockState, livingEntity, itemStack);
        syncLight(level, blockPos, blockState);
    }

    @Override
    public boolean applyDye(String colorId, CompoundTag blockStateTag, CompoundTag carcassData) {
        if (!SkinStage.INTACT.getSerializedName().equals(
                blockStateTag.getString(AbstractCarcassBlock.STAGE.getName()))) return false;
        if (carcassData.getString(WOOL_COLOR_KEY).equals(colorId)) return false;
        carcassData.putString(WOOL_COLOR_KEY, colorId);
        if (!carcassData.getString(VARIANT_KEY).equals(DYED_LLAMA.toString())) carcassData.putString(VARIANT_KEY, DYED_LLAMA.toString());
        return true;
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        return List.of(
                new LimbDefinition(Bones.leg(FRONT_RIGHT), "tooltip.butchers_delight_rechopped.llama_carcass.limb." + Bones.leg(FRONT_RIGHT)),
                new LimbDefinition(Bones.leg(FRONT_LEFT), "tooltip.butchers_delight_rechopped.llama_carcass.limb." + Bones.leg(FRONT_LEFT)),
                new LimbDefinition(Bones.leg(HIND_RIGHT), "tooltip.butchers_delight_rechopped.llama_carcass.limb." + Bones.leg(HIND_RIGHT)),
                new LimbDefinition(Bones.leg(HIND_LEFT), "tooltip.butchers_delight_rechopped.llama_carcass.limb." + Bones.leg(HIND_LEFT))
        );
    }

    @Override
    protected CompoundTag getDefaultData() {
        CompoundTag data = super.getDefaultData();
        data.putString(WOOL_COLOR_KEY, variantToColor(DEFAULT_VARIANT.toString()));
        return data;
    }

    @Override
    public CompoundTag extractAnimalData(LivingEntity entity) {
        if (entity instanceof Llama llama) {
            CompoundTag data = new CompoundTag();
            ResourceLocation id = VariantDictionary.fromEntity(entity);
            if (id == null) id = new ResourceLocation("minecraft", llama.getVariant().getSerializedName());
            data.putString(VARIANT_KEY, id.toString());
            data.putString(WOOL_COLOR_KEY, variantToColor(id.toString()));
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
        if (id.equals(DYED_LLAMA))
            id = new ResourceLocation("minecraft", "white");

        return new ResourceLocation("minecraft", "textures/entity/" + getGeoId() + "/" + id.getPath() + ".png");
    }

    @Override
    public List<ItemStack> getHeadDrops(CompoundTag carcassData) {
        Item head = BuiltInRegistries.ITEM.get(
                new ResourceLocation(ButchersConstants.MODID, ButchersConstants.LLAMA_HEAD_ID)
        );
        ItemStack stack = new ItemStack(head);

        if (carcassData.contains(VARIANT_KEY)) {
            stack.getOrCreateTagElement("BlockEntityTag")
                    .putString(VARIANT_KEY, carcassData.getString(VARIANT_KEY));
        }

        if (carcassData.contains(WOOL_COLOR_KEY)) {
            stack.getOrCreateTagElement("BlockEntityTag")
                    .putString(WOOL_COLOR_KEY, carcassData.getString(WOOL_COLOR_KEY));
        }

        return List.of(stack);
    }

    @Override
    public boolean canRoast(BlockState carcassState) {
        return carcassState.getValue(BEHEADED);
    }

    @Override
    public void processBasic(Level level, BlockPos pos, BlockState state, Player player) {
        evaluateLootTable(lootTable("process_basic"), level, pos, player, null, state);
        level.removeBlock(pos, false);
    }

    @Override
    public void processHooked(Level level, BlockPos pos, BlockState state, Player player) {
        if (state.getValue(CUT) == CutStage.BUTCHERED) {
            evaluateLootTable(lootTable("spine"), level, pos, player, null, state);
            level.removeBlock(pos, false);
            return;
        }

        if (!(level.getBlockEntity(pos) instanceof CarcassBlockEntity be)) return;
        CompoundTag carcassData = be.getCarcassData();

        List<LimbDefinition> limbs = getLimbs();
        for (int i = 0; i < limbs.size(); i++) {
            if (!isLimbRemoved(carcassData, i)) {
                markLimbRemoved(carcassData, i);
                be.setChanged();

                evaluateLootTable(lootTable("limb_leg"), level, pos, player, null, state);
                BlockState newState = state.setValue(CUT, CutStage.DELIMBED);
                level.setBlock(pos, newState, Block.UPDATE_ALL);
                level.sendBlockUpdated(pos, newState, newState, Block.UPDATE_CLIENTS);
                return;
            }
        }

        evaluateLootTable(lootTable("body"), level, pos, player, null, state);
        level.setBlock(pos, state.setValue(CUT, CutStage.BUTCHERED), Block.UPDATE_ALL);
    }

    @Override
    public void processRoasted(Level level, BlockPos pos, BlockState state, Player player) {
        evaluateLootTable(lootTable("roaster"), level, pos, player, null, state);
    }

    @Override
    public SkinStage getShearStage() {
        return SkinStage.SHEARED;
    }

    @Override
    public BlockState getShearedState(BlockState state) {
        return super.getShearedState(state)
                .setValue(ColorDictionary.LIGHT, 0);
    }

    @Override
    public BlockState getSkinnedState(BlockState state) {
        return super.getSkinnedState(state)
                .setValue(ColorDictionary.LIGHT, 0);
    }

    @Override
    public SkinStage burnOuterStage() {
        return SkinStage.SHEARED;
    }

    @Override
    public ResourceLocation getBurnLootTable() {
        return lootTable("burn_outer");
    }

    public static String variantToColor(String variant) {
        return switch (variant) {
            case "minecraft:brown" -> "minecraft:" + DyeColor.BROWN.getSerializedName();
            case "minecraft:gray" -> "minecraft:" + DyeColor.LIGHT_GRAY.getSerializedName();
            case "minecraft:creamy" -> "dye_depot:beige";
            default -> "minecraft:" + DyeColor.WHITE.getSerializedName();
        };
    }

    @Override
    public List<ItemStack> getShearDrops(CompoundTag carcassData, net.minecraft.util.RandomSource random) {
        String color = carcassData.contains(WOOL_COLOR_KEY)
                ? carcassData.getString(WOOL_COLOR_KEY)
                : variantToColor(carcassData.getString(VARIANT_KEY));

        return List.of(SheepCarcassBlock.woolStack(color, 1 + random.nextInt(3)));
    }

    @Override
    public void onSkinned(CompoundTag carcassData) {
        carcassData.remove(VARIANT_KEY);
        carcassData.remove(WOOL_COLOR_KEY);
    }

    @Override
    public List<String> getToggleableBones() {
        List<String> bones = new ArrayList<>(List.of(Bones.spine(), Bones.head(), Bones.body()));
        getLimbs().forEach(l -> bones.add(l.boneId()));
        return bones;
    }

    @Override
    public List<String> getHiddenBones(BlockState state, CompoundTag carcassData) {
        List<String> hiddenBones = new ArrayList<>();

        if (state.getValue(CUT) != CutStage.BUTCHERED) {
            hiddenBones.add(Bones.spine());
        } else {
            hiddenBones.add(Bones.body());
        }

        List<LimbDefinition> limbs = getLimbs();
        for (int i : carcassData.getIntArray(LIMBS_REMOVED_KEY)) {
            if (i >= 0 && i < limbs.size()) hiddenBones.add(limbs.get(i).boneId());
        }

        if (state.getValue(BEHEADED)) {
            hiddenBones.add(Bones.head());
        }

        return hiddenBones;
    }

    @Override
    public String getTextureName(BlockState state) {
        if (state.getValue(MEAT) != MeatState.COOKED && state.getValue(STAGE) == SkinStage.SHEARED) {
            return "sheared";
        }
        return super.getTextureName(state);
    }

    @Override
    public ResourceLocation getTexture(BlockState state, CompoundTag carcassData) {
        if (getTextureName(state).equals("sheared")) {
            if (SHEARED_OVERRIDE != null && TEXTURE_EXISTS.test(SHEARED_OVERRIDE))
                return SHEARED_OVERRIDE;
            return getOriginalSkin(carcassData);
        }
        return super.getTexture(state, carcassData);
    }

    @Override
    public @Nullable ResourceLocation getOverlay(BlockState state, CompoundTag carcassData) {
        if (getTextureName(state).equals("sheared")) {
            if (SHEARED_OVERRIDE == null || !TEXTURE_EXISTS.test(SHEARED_OVERRIDE)) {
                return new ResourceLocation(ButchersConstants.MODID, "textures/block/carcass/llama/sheared_overlay.png");
            }
        }
        return super.getOverlay(state, carcassData);
    }

    @Override
    public void attachBlockRenderLayers(GeoBlockRenderer<CarcassBlockEntity> renderer) {
        renderer.addRenderLayer(new LlamaFurRenderLayer(renderer));
    }

    @Override
    public void attachItemRenderLayers(GeoItemRenderer<CarcassBlockItem> renderer) {
        renderer.addRenderLayer(new LlamaFurItemRenderLayer(renderer));
    }

    @Override
    public void attachRoasterRenderLayers(GeoBlockRenderer<RoasterBlockEntity> renderer) {
        renderer.addRenderLayer(new LlamaFurRoasterRenderLayer(renderer));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        ItemStack stack = player.getItemInHand(hand);

        String colorId = ColorDictionary.fromDye(stack.getItem());
        if (colorId != null && level.getBlockEntity(pos) instanceof CarcassBlockEntity be) {
            CompoundTag bst = new CompoundTag();
            bst.putString(STAGE.getName(), state.getValue(STAGE).getSerializedName());
            if (!applyDye(colorId, bst, be.getCarcassData())) return InteractionResult.PASS;
            be.setChanged();
            syncLight(level, pos, state);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            if (!player.isCreative()) stack.shrink(1);
            return InteractionResult.SUCCESS;
        }
        return super.use(state, level, pos, player, hand, hitResult);
    }

}
