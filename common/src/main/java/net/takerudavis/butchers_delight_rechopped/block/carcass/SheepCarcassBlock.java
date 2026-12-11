package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.*;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.carcass.SheepWoolItemRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.carcass.SheepWoolRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.carcass.SheepWoolRoasterRenderLayer;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.common.VariantDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class SheepCarcassBlock extends AbstractHookableCarcassBlock implements IRoastableCarcassBlock {

    public static final String LEFT = "left";
    public static final String RIGHT = "right";
    public static final String FRONT_LEFT = "front_left";
    public static final String FRONT_RIGHT = "front_right";
    public static final String HIND_LEFT = "hind_left";
    public static final String HIND_RIGHT = "hind_right";

    public static final ResourceLocation DEFAULT_VARIANT = new ResourceLocation("minecraft", "base");

    public static final List<String> HORN_BONES = List.of(Bones.horn(LEFT), Bones.horn(RIGHT));

    public static final String RAINBOW_MODE = "Jeb";
    public static final List<String> WOOL_BONES =
            List.of(Bones.wool(Bones.body()), Bones.wool(Bones.head()), Bones.wool(Bones.leg(FRONT_LEFT)), Bones.wool(Bones.leg(FRONT_RIGHT)), Bones.wool(Bones.leg(HIND_LEFT)), Bones.wool(Bones.leg(HIND_RIGHT)));

    public SheepCarcassBlock(Properties properties) {
        super("sheep", properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ColorDictionary.LIGHT);
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        return List.of(
                new LimbDefinition(Bones.leg(FRONT_RIGHT), "tooltip.butchers_delight_rechopped.sheep_carcass.limb." + Bones.leg(FRONT_RIGHT)),
                new LimbDefinition(Bones.leg(FRONT_LEFT), "tooltip.butchers_delight_rechopped.sheep_carcass.limb." + Bones.leg(FRONT_LEFT)),
                new LimbDefinition(Bones.leg(HIND_RIGHT), "tooltip.butchers_delight_rechopped.sheep_carcass.limb." + Bones.leg(HIND_RIGHT)),
                new LimbDefinition(Bones.leg(HIND_LEFT), "tooltip.butchers_delight_rechopped.sheep_carcass.limb." + Bones.leg(HIND_LEFT))
        );
    }

    @Override
    public ProcessingStage getInitialStage(LivingEntity entity) {
        return entity instanceof Sheep sheep && sheep.isSheared()
                ? ProcessingStage.SHEARED
                : ProcessingStage.INTACT;
    }

    @Override
    public CompoundTag extractAnimalData(LivingEntity entity) {
        if (entity instanceof Sheep sheep) {
            if (sheep.isBaby()) return null;
            CompoundTag data = new CompoundTag();
            data.putString(WOOL_COLOR_KEY, ColorDictionary.fromEntity(sheep));
            Component customName = sheep.getCustomName();
            data.putBoolean(RAINBOW_MODE, customName != null && customName.getString().equals("jeb_"));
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

    public static ResourceLocation getWoolTexture(CompoundTag data) {
        return getWoolTexture(data.getString(VARIANT_KEY));
    }

    public static ResourceLocation getWoolTexture(String variant) {
        ResourceLocation wl = VariantDictionary.woolFor(variantId(variant, DEFAULT_VARIANT));

        return wl != null && TEXTURE_EXISTS.test(wl)
                ? wl
                : new ResourceLocation("minecraft", "textures/entity/sheep/sheep_fur.png");
    }

    @Override
    public List<String> getHornBones() {
        return HORN_BONES;
    }

    protected static void syncLight(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (!(level.getBlockEntity(pos) instanceof CarcassBlockEntity be)) return;
        int lum = state.getValue(STAGE) == ProcessingStage.INTACT ?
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

    public static ItemStack woolStack(String colorId, int count) {
        Block wool = BuiltInRegistries.BLOCK.get( ColorDictionary.getColorEntry(colorId).woolBlockId());
        return new ItemStack(wool, count);
    }

    @Override
    public List<ItemStack> getHeadDrops(CompoundTag carcassData) {
        Item head = BuiltInRegistries.ITEM.get(
                new ResourceLocation(ButchersConstants.MODID, ButchersConstants.SHEEP_HEAD_ID)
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

        if (carcassData.contains(RAINBOW_MODE)) {
            stack.getOrCreateTagElement("BlockEntityTag")
                    .putBoolean(RAINBOW_MODE, carcassData.getBoolean(RAINBOW_MODE));
        }

        return List.of(stack);
    }

    @Override
    public void processBasic(Level level, BlockPos pos, BlockState state, Player player) {
        evaluateLootTable(lootTable("process_basic"), level, pos, player, null, state);
        level.removeBlock(pos, false);
    }

    @Override
    public void processHooked(Level level, BlockPos pos, BlockState state, Player player) {
        if (state.getValue(STAGE) == ProcessingStage.BUTCHERED) {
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
                BlockState newState = state.setValue(STAGE, ProcessingStage.DELIMBED);
                level.setBlock(pos, newState, Block.UPDATE_ALL);
                level.sendBlockUpdated(pos, newState, newState, Block.UPDATE_CLIENTS);
                return;
            }
        }

        evaluateLootTable(lootTable("body"), level, pos, player, null, state);
        level.setBlock(pos, state.setValue(STAGE, ProcessingStage.BUTCHERED), Block.UPDATE_ALL);
    }

    @Override
    public void processRoasted(Level level, BlockPos pos, BlockState state, Player player) {
        evaluateLootTable(lootTable("roaster"), level, pos, player, null, state);
    }

    @Override
    public boolean applyDye(String colorId, CompoundTag blockStateTag, CompoundTag carcassData) {
        if (!ProcessingStage.INTACT.getSerializedName().equals(
                blockStateTag.getString(AbstractCarcassBlock.STAGE.getName()))) return false;
        if (carcassData.getString(WOOL_COLOR_KEY).equals(colorId)) return false;
        carcassData.putString(WOOL_COLOR_KEY, colorId);
        return true;
    }

    @Override
    public void attachBlockRenderLayers(GeoBlockRenderer<CarcassBlockEntity> renderer) {
        renderer.addRenderLayer(new SheepWoolRenderLayer(renderer));
    }

    @Override
    public void attachItemRenderLayers(GeoItemRenderer<CarcassBlockItem> renderer) {
        renderer.addRenderLayer(new SheepWoolItemRenderLayer(renderer));
    }

    @Override
    public void attachRoasterRenderLayers(GeoBlockRenderer<RoasterBlockEntity> renderer) {
        renderer.addRenderLayer(new SheepWoolRoasterRenderLayer(renderer));
    }

    @Override
    public ProcessingStage getShearStage() {
        return ProcessingStage.SHEARED;
    }

    @Override
    public BlockState getShearedState(BlockState state) {
        return super.getShearedState(state)
                .setValue(ColorDictionary.LIGHT, 0);
    }

    @Override
    public ProcessingStage burnOuterStage() {
        return ProcessingStage.SHEARED;
    }

    @Override
    public ResourceLocation getBurnLootTable() {
        return lootTable("burn_outer");
    }

    @Override
    public List<ItemStack> getShearDrops(CompoundTag carcassData, net.minecraft.util.RandomSource random) {
        return List.of(woolStack(carcassData.getString(WOOL_COLOR_KEY), 1 + random.nextInt(3)));
    }

    @Override
    public BlockState getSkinnedState(BlockState state) {
        return super.getSkinnedState(state)
                .setValue(ColorDictionary.LIGHT, 0);
    }

    @Override
    public void onSkinned(CompoundTag carcassData) {
        carcassData.remove(WOOL_COLOR_KEY);
        carcassData.remove(RAINBOW_MODE);
    }

    @Override
    public List<String> getToggleableBones() {
        List<String> bones = new ArrayList<>(List.of(Bones.spine(), Bones.head(), Bones.body()));
        getLimbs().forEach(l -> bones.add(l.boneId()));
        bones.addAll(WOOL_BONES);
        return bones;
    }

    @Override
    public List<String> getHiddenBones(BlockState state, CompoundTag carcassData) {
        List<String> hiddenBones = new ArrayList<>();

        if (state.getValue(STAGE) != ProcessingStage.BUTCHERED) {
            hiddenBones.add(Bones.spine());
        } else {
            hiddenBones.add(Bones.body());
        }

        List<LimbDefinition> limbs = getLimbs();
        for (int i : carcassData.getIntArray(LIMBS_REMOVED_KEY)) {
            if (i >= 0 && i < limbs.size()) hiddenBones.add(limbs.get(i).boneId());
        }

        // Always hidden from main pass — SheepWoolRenderLayer renders them with the correct fur texture
        hiddenBones.addAll(WOOL_BONES);

        if (state.getValue(BEHEADED)) {
            hiddenBones.add(Bones.head());
        }

        return hiddenBones;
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
