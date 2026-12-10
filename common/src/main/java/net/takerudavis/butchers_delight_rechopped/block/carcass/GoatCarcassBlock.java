package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import org.jetbrains.annotations.Nullable;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.client.carcass.GoatFurRoasterRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.carcass.GoatFurRenderLayer;
import net.takerudavis.butchers_delight_rechopped.client.carcass.GoatFurItemRenderLayer;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ColorDictionary;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.*;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.VariantDictionary;
import net.takerudavis.butchers_delight_rechopped.item.CleaverItem;

import java.util.ArrayList;
import java.util.List;

public class GoatCarcassBlock extends AbstractHookableCarcassBlock implements IRoastableCarcassBlock {

    public static final String LEFT = "left";
    public static final String RIGHT = "right";
    public static final String FRONT_LEFT = "front_left";
    public static final String FRONT_RIGHT = "front_right";
    public static final String HIND_LEFT = "hind_left";
    public static final String HIND_RIGHT = "hind_right";

    public static final ResourceLocation DEFAULT_VARIANT = new ResourceLocation("minecraft", "base");

    public static final List<String> HORN_BONES = List.of(Bones.horn(LEFT), Bones.horn(RIGHT));

    public static final String BEARD = "beard";

    public static List<String> furBones(String stage, boolean beheaded) {
        List<String> bones = new ArrayList<>();
        boolean intact = ProcessingStage.INTACT.getSerializedName().equals(stage);
        if (intact) bones.add(Bones.fur(Bones.body()));
        if (!beheaded && (intact || ProcessingStage.SHEARED.getSerializedName().equals(stage))) bones.add(Bones.fur(BEARD));
        return bones;
    }

    public GoatCarcassBlock(Properties properties) {
        super("goat", properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ColorDictionary.LIGHT);
    }

    protected static void syncLight(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (!(level.getBlockEntity(pos) instanceof CarcassBlockEntity be)) return;
        int lum = ColorDictionary.getColorEntry(be.getCarcassData().getString(WOOL_COLOR_KEY)).luminosity();

        if (state.getValue(STAGE) != ProcessingStage.INTACT) {
            lum = state.getValue(STAGE) == ProcessingStage.SHEARED ? headLight(lum) : 0;
        }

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
        if (!ProcessingStage.INTACT.getSerializedName().equals(
                blockStateTag.getString(AbstractCarcassBlock.STAGE.getName()))) return false;
        if (carcassData.getString(WOOL_COLOR_KEY).equals(colorId)) return false;
        carcassData.putString(WOOL_COLOR_KEY, colorId);
        return true;
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        return List.of(
                new LimbDefinition(Bones.leg(FRONT_RIGHT), "tooltip.butchers_delight_rechopped.goat_carcass.limb." + Bones.leg(FRONT_RIGHT)),
                new LimbDefinition(Bones.leg(FRONT_LEFT), "tooltip.butchers_delight_rechopped.goat_carcass.limb." + Bones.leg(FRONT_LEFT)),
                new LimbDefinition(Bones.leg(HIND_RIGHT), "tooltip.butchers_delight_rechopped.goat_carcass.limb." + Bones.leg(HIND_RIGHT)),
                new LimbDefinition(Bones.leg(HIND_LEFT), "tooltip.butchers_delight_rechopped.goat_carcass.limb." + Bones.leg(HIND_LEFT))
        );
    }

    @Override
    public ItemStack getCreativeStack() {
        ItemStack stack = super.getCreativeStack();
        CompoundTag data = new CompoundTag();
        CompoundTag beTag = new CompoundTag();

        setHorns(data, HORN_BONES);

        beTag.put("CarcassData", data);

        BlockItem.setBlockEntityData(stack, CarcassBlockEntity.TYPE, beTag);

        return stack;
    }

    @Override
    public CompoundTag extractAnimalData(LivingEntity entity) {
        if (entity instanceof Goat goat) {
            if (goat.isBaby()) return null;
            CompoundTag data = new CompoundTag();
            List<String> horns = new ArrayList<>();
            if (goat.hasLeftHorn()) horns.add(Bones.horn(LEFT));
            if (goat.hasRightHorn()) horns.add(Bones.horn(RIGHT));
            setHorns(data, horns);
            ResourceLocation id = VariantDictionary.fromEntity(entity);
            if (id == null) id = DEFAULT_VARIANT;
            data.putString(VARIANT_KEY, id.toString());
            data.putString(WOOL_COLOR_KEY, "minecraft:" + DyeColor.WHITE.getSerializedName());
            return data;
        }
        return null;
    }

    @Override
    protected ResourceLocation getDefaultVariant() {
        return DEFAULT_VARIANT;
    }

    @Override
    public List<String> getHornBones() {
        return HORN_BONES;
    }

    @Override
    public List<ItemStack> getHeadDrops(CompoundTag carcassData) {
        Item head = BuiltInRegistries.ITEM.get(
                new ResourceLocation(ButchersConstants.MODID, ButchersConstants.GOAT_HEAD_ID)
        );
        ItemStack stack = new ItemStack(head);
        CompoundTag beTag = stack.getOrCreateTagElement("BlockEntityTag");
        beTag.put(HORNS_KEY, carcassData.getList(HORNS_KEY, Tag.TAG_STRING).copy());
        if (carcassData.contains(WOOL_COLOR_KEY)) {
            beTag.putString(WOOL_COLOR_KEY, carcassData.getString(WOOL_COLOR_KEY));
        }

        return List.of(stack);
    }

    @Override
    public void onBeheaded(CompoundTag carcassData) {
        super.onBeheaded(carcassData);
        carcassData.remove(HORNS_KEY);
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
    public ProcessingStage getShearStage() {
        return ProcessingStage.SHEARED;
    }

    @Override
    public BlockState getShearedState(BlockState state) {
        int light = state.getValue(ColorDictionary.LIGHT);
        return super.getShearedState(state).setValue(ColorDictionary.LIGHT, headLight(light));
    }

    public static int headLight(int light) {
        return Mth.floor(light / 2.0f);
    }

    @Override
    public BlockState getSkinnedState(BlockState state) {
        return super.getSkinnedState(state)
                .setValue(ColorDictionary.LIGHT, 0);
    }

    @Override
    public List<ItemStack> getShearDrops(CompoundTag carcassData, net.minecraft.util.RandomSource random) {
        String color = carcassData.contains(WOOL_COLOR_KEY)
                ? carcassData.getString(WOOL_COLOR_KEY)
                : "minecraft:" + DyeColor.WHITE.getSerializedName();

        return List.of(SheepCarcassBlock.woolStack(color, 1 + random.nextInt(3)));
    }

    @Override
    public void onSkinned(CompoundTag carcassData) {
        carcassData.remove(WOOL_COLOR_KEY);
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
    public List<String> getToggleableBones() {
        List<String> bones = new ArrayList<>(List.of(Bones.spine(), Bones.head(), Bones.body(), Bones.horn(LEFT), Bones.horn(RIGHT), Bones.fur("beard"), Bones.fur(Bones.body())));
        getLimbs().forEach(l -> bones.add(l.boneId()));
        return bones;
    }

    @Override
    public List<String> getHiddenBones(BlockState state, CompoundTag carcassData) {
        List<String> hiddenBones = new ArrayList<>();

        for (String horn : getHornBones()) {
            if (!hasHorn(carcassData, horn)) hiddenBones.add(horn);
        }

        if (state.getValue(STAGE) != ProcessingStage.BUTCHERED) {
            hiddenBones.add(Bones.spine());
        } else {
            hiddenBones.add(Bones.body());
        }

        List<LimbDefinition> limbs = getLimbs();
        for (int i : carcassData.getIntArray(LIMBS_REMOVED_KEY)) {
            if (i >= 0 && i < limbs.size()) hiddenBones.add(limbs.get(i).boneId());
        }

        // the fur is only drawn by the tinted GoatFurRenderLayer pass
        hiddenBones.add(Bones.fur(Bones.body()));
        hiddenBones.add(Bones.fur(BEARD));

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

        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) {
            InteractionResult result = tryDehorn(level, pos, state, player, hand, be, be.getCarcassData());
            if (result != InteractionResult.PASS) return result;
        }

        return super.use(state, level, pos, player, hand, hitResult);
    }

    @Override
    public void attachBlockRenderLayers(GeoBlockRenderer<CarcassBlockEntity> renderer) {
        renderer.addRenderLayer(new GoatFurRenderLayer(renderer));
    }

    @Override
    public void attachItemRenderLayers(GeoItemRenderer<CarcassBlockItem> renderer) {
        renderer.addRenderLayer(new GoatFurItemRenderLayer(renderer));
    }

    @Override
    public void attachRoasterRenderLayers(GeoBlockRenderer<RoasterBlockEntity> renderer) {
        renderer.addRenderLayer(new GoatFurRoasterRenderLayer(renderer));
    }

    public static InteractionResult tryDehorn(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, BlockEntity be, CompoundTag hornData) {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.getItem() instanceof AxeItem axeItem && !(axeItem instanceof CleaverItem)) {
            ListTag horns = hornData.getList(HORNS_KEY, Tag.TAG_STRING);
            boolean gotHorn = !horns.isEmpty();

            if (gotHorn) {
                horns.remove(0);
                hornData.put(HORNS_KEY, horns);

                if (!level.isClientSide) {
                    evaluateLootTable(
                            new ResourceLocation(ButchersConstants.MODID, "gameplay/goat_carcass/horn"),
                            level, pos, player, stack, state
                    );
                }
                be.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                if (!player.isCreative()) stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.FAIL;
        }

        return InteractionResult.PASS;
    }

}
