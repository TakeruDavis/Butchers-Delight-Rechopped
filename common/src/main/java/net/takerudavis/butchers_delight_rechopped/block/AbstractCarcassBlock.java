package net.takerudavis.butchers_delight_rechopped.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.MeatState;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.carcass.CarcassGeoModel;
import net.takerudavis.butchers_delight_rechopped.common.*;
import net.takerudavis.butchers_delight_rechopped.common.dict.*;
import net.takerudavis.butchers_delight_rechopped.entity.FallingCarcassEntity;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.CleaverItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractFurItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractHideItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.IntStream;

abstract public class AbstractCarcassBlock extends Block implements EntityBlock, Fallable {

    public static final String VARIANT_KEY = "Variant";

    public static final String WOOL_COLOR_KEY = "WoolColor";

    public static final String HORNS_KEY = "Horns";

    public static final String ADDONS_KEY = "Addons";

    public static final String NAME_EFFECT_KEY = "NameEffect";

    public static final String INITIAL_STAGE_KEY = "InitialStage";

    public static final DirectionProperty FACING = DirectionProperty.create("facing", Direction.Plane.HORIZONTAL);

    public static final EnumProperty<SkinStage> STAGE = EnumProperty.create("stage", SkinStage.class);

    public static final BooleanProperty BEHEADED = BooleanProperty.create("beheaded");

    public static final EnumProperty<CutStage> CUT = EnumProperty.create("cut", CutStage.class);

    public static final EnumProperty<MeatState> MEAT = EnumProperty.create("meat", MeatState.class);

    public static final String LIMBS_REMOVED_KEY = "limbs_removed";

    public record LimbDefinition(String boneId, String translationKey) {}

    private final String geoId;

    public static Predicate<ResourceLocation> TEXTURE_EXISTS = rl -> true;

    public AbstractCarcassBlock(String geoId, Properties properties) {
        super(properties);
        this.geoId = geoId;
        this.registerDefaultState(makeDefaultProperties());
    }

    public String getGeoId() {
        return geoId;
    }

    public static ResourceLocation variantId(String raw, ResourceLocation fallback) {
        if (raw.isEmpty()) return fallback;
        ResourceLocation id = ResourceLocation.tryParse(raw);
        return id == null ? fallback : id;
    }

    public ItemStack getCreativeStack() {
        ItemStack stack = new ItemStack(this);
        stack.getOrCreateTagElement("BlockStateTag").putString(STAGE.getName(), SkinStage.INTACT.getSerializedName());

        CompoundTag beTag = new CompoundTag();
        beTag.put("CarcassData", getDefaultData());
        BlockItem.setBlockEntityData(stack, CarcassBlockEntity.TYPE, beTag);
        return stack;
    }

    protected CompoundTag getDefaultData() {
        CompoundTag data = new CompoundTag();
        data.putString(VARIANT_KEY, getDefaultVariant().toString());
        return data;
    }

    protected ResourceLocation lootTable(String event) {
        return new ResourceLocation(ButchersConstants.MODID, "gameplay/" + getGeoId() + "_carcass/" + event);
    }

    abstract protected ResourceLocation getDefaultVariant();

    public @Nullable ResourceLocation getOriginalSkin(CompoundTag carcassData) {
        ResourceLocation id = variantId(carcassData.getString(VARIANT_KEY), getDefaultVariant());
        if (!id.getNamespace().equals("minecraft")) {
            ResourceLocation rl = VariantDictionary.originalSkinFor(getGeoId(), id);
            if (rl != null && TEXTURE_EXISTS.test(rl)) return rl;
        }
        ResourceLocation vs = getVanillaSkin(id);
        if (vs != null && TEXTURE_EXISTS.test(vs)) return vs;
        return getVanillaSkin(getDefaultVariant());
    }

    protected ResourceLocation getVanillaSkin(ResourceLocation id) {
        return new ResourceLocation("minecraft", "textures/entity/" + getGeoId() + "/" + getGeoId() + ".png");
    }

    public @Nullable ResourceLocation getOverlay(BlockState state, CompoundTag carcassData) {
        if (getTextureName(state).equals("base") && getOriginalSkin(carcassData) != null) {
            return new ResourceLocation(
                    ButchersConstants.MODID, "textures/block/carcass/" + getGeoId() + "/overlay.png"
            );
        }
        return null;
    }

    public ResourceLocation getTexture(BlockState state, CompoundTag carcassData) {
        String name = getTextureName(state);
        if (name.equals("base")) {
            ResourceLocation originalSkin = getOriginalSkin(carcassData);
            if (originalSkin != null) {
                return originalSkin;
            }
        }

        return new ResourceLocation(
                ButchersConstants.MODID,
                "textures/block/carcass/" + getGeoId() + "/" + name + ".png"
        );
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return null;
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getClockWise());
    }

    @Override
    public void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        super.onPlace(blockState, level, blockPos, blockState2, bl);
        level.scheduleTick(blockPos, this, 1);
    }

    @Override
    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        super.tick(blockState, serverLevel, blockPos, randomSource);
        if (!canSurvive(blockState, serverLevel, blockPos)) {
            if (FallingBlock.isFree(serverLevel.getBlockState(blockPos.below())))
                startFalling(serverLevel, blockPos, blockState);
            else
                dropAsItem(serverLevel, blockPos, blockState);
        }
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    public static void hint(Player player, String key) {
        player.displayClientMessage(Component.translatable("message.butchers_delight_rechopped." + key), true);
    }

    public String getShearHint() {
        return "shear_first";
    }

    @Override
    public float getShadeBrightness(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return 1.0f;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);

        if (!level.isClientSide())
            level.scheduleTick(pos, this, 1);
    }

    protected void dropAsItem(Level level, BlockPos pos, BlockState state) {
        ItemStack drop = getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) {
            CompoundTag beData = be.saveWithoutMetadata();
            if (!beData.isEmpty()) drop.addTagElement("BlockEntityTag", beData);
        }
        level.removeBlock(pos, false);
        Block.popResource(level, pos, drop);
    }

    protected void startFalling(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be)
            FallingCarcassEntity.drop(level, pos, state, be.saveWithoutMetadata());
    }

    protected void playLandingSound(Level level, BlockPos pos, BlockState state) {
        boolean wet = state.getValue(MEAT) != MeatState.COOKED
                && state.getValue(STAGE).compareTo(SkinStage.SKINNED) >= 0;

        level.playSound(null, pos, wet ? CommonSounds.CARCASS_SQUELCH : CommonSounds.CARCASS_THUD,
                SoundSource.BLOCKS, getLandingVolume(), 1.0f);
    }

    protected float getLandingVolume() {
        return 0.5f;
    }

    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaced, FallingBlockEntity entity) {
        playLandingSound(level, pos, state);
    }

    @Override
    public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity entity) {
        playLandingSound(level, pos, entity.getBlockState());
    }

    protected SoundEvent getTakeSound(BlockState state) {
        return CommonSounds.CARCASS_TAKE;
    }

    protected @NotNull BlockState makeDefaultProperties() {
        return this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(STAGE, SkinStage.INTACT)
                .setValue(BEHEADED, false)
                .setValue(CUT, CutStage.WHOLE)
                .setValue(MEAT, MeatState.FRESH);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, STAGE, BEHEADED, CUT, MEAT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return CarcassGeoModel.hasGeoModel(geoId) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public String getTextureName(BlockState state) {
        if (state.getValue(MEAT) == MeatState.COOKED)
            return "cooked";

        if (state.getValue(STAGE).compareTo(SkinStage.SKINNED) >= 0)
            return "skinned";

        return "base";
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new CarcassBlockEntity(blockPos, blockState);
    }

    public SkinStage getInitialStage(LivingEntity entity) {
        return SkinStage.INTACT;
    }

    abstract public CompoundTag extractAnimalData(LivingEntity entity);

    public final @Nullable CompoundTag createCarcassData(LivingEntity entity) {
        CompoundTag data = extractAnimalData(entity);
        if (data == null) return null;
        VariantDictionary.applyData(entity, data);
        NameEffectDictionary.applyData(entity, data);
        ModelAddonDictionary.applyData(entity, data);
        return data;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);

        CompoundTag carcassData = level.getBlockEntity(pos) instanceof CarcassBlockEntity be
                ? be.getCarcassData() : new CompoundTag();

        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) {
            InteractionResult addonResult = tryAddons(getGeoId(), carcassData.getList(ADDONS_KEY, Tag.TAG_COMPOUND), level, pos, state, player, hand, be);
            if (addonResult != InteractionResult.PASS) return addonResult;
        }

        if (heldItem.getItem() instanceof CleaverItem) {
            if (isBeheadable() && !state.getValue(BEHEADED)) {
                if (!level.isClientSide()) {
                    level.playSound(null, pos, CommonSounds.CLEAVER_CHOP, SoundSource.BLOCKS);
                    level.setBlock(pos, withLight(state.setValue(BEHEADED, true), carcassData), Block.UPDATE_ALL);

                    for (ItemStack drop : takeHead(carcassData))
                        dropLoot(level, pos, state, drop);

                    if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) be.setChanged();
                    heldItem.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }

            } else {
                if (getShearStage() != null && state.getValue(STAGE) == SkinStage.INTACT) {
                    if (!level.isClientSide()) hint(player, getShearHint());
                    return InteractionResult.sidedSuccess(level.isClientSide());
                }
                if (!level.isClientSide()) {
                    level.playSound(null, pos, CommonSounds.CLEAVER_CHOP, SoundSource.BLOCKS);
                    processBasic(level, pos, state, player);
                    heldItem.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (heldItem.is(ModTags.SKINNING_TOOLS)) {
            if (isSkinnable() && state.getValue(MEAT) != MeatState.COOKED
                    && state.getValue(STAGE).compareTo(SkinStage.SKINNED) < 0) {
                if (isBeheadable() && !state.getValue(BEHEADED)) {
                    if (!level.isClientSide()) hint(player, "behead_first");
                    return InteractionResult.FAIL;
                }
                if (!level.isClientSide()) {
                    level.playSound(null, pos, CommonSounds.CLEAVER_CHOP, SoundSource.BLOCKS);
                    level.setBlock(pos, withLight(getSkinnedState(state), carcassData), Block.UPDATE_ALL);

                    for (ItemStack drop : rollLootTable(lootTable("skin"), level, pos, player, heldItem, state)) {
                        if (drop.getItem() instanceof AbstractHideItem)
                            NameEffectDictionary.transfer(carcassData, drop, drop.getItem() instanceof AbstractFurItem<?>
                                    ? NameEffectDictionary.Transition.FUR
                                    : NameEffectDictionary.Transition.HIDE);
                        dropLoot(level, pos, state, drop);
                    }

                    onSkinned(carcassData);
                    NameEffectDictionary.applyTransition(carcassData, NameEffectDictionary.Transition.CARCASS_SKIN);
                    if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) be.setChanged();
                    heldItem.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }

                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }

        SkinStage shearStage = getShearStage();
        if (heldItem.is(Items.SHEARS) && shearStage != null) {
            if (state.getValue(STAGE) == SkinStage.INTACT && !level.isClientSide()) {
                level.playSound(null, pos, CommonSounds.CARCASS_SHEAR, SoundSource.BLOCKS, 1.0f, 1.0f);
                level.setBlock(pos, withLight(getShearedState(state), carcassData), Block.UPDATE_ALL);

                for (ItemStack drop : getShearDrops(carcassData, level.random)) {
                    dropLoot(level, pos, state, drop);
                }
                evaluateLootTable(getShearLootTable(), level, pos, player, heldItem, state);
                NameEffectDictionary.applyTransition(carcassData, NameEffectDictionary.Transition.CARCASS_SHEAR);
                if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) be.setChanged();
                heldItem.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (heldItem.isEmpty() && hand == InteractionHand.MAIN_HAND) {
            if (!level.isClientSide()) {
                ItemStack drop = getCloneItemStack(level, pos, state);
                level.removeBlock(pos, false);
                level.playSound(null, pos, getTakeSound(state), SoundSource.BLOCKS);
                player.getInventory().add(drop);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return InteractionResult.PASS;
    }

    public boolean isSkinnable() {
        return true;
    }

    public int getLight(BlockState state, CompoundTag carcassData) {
        return 0;
    }

    public BlockState withLight(BlockState state, CompoundTag carcassData) {
        return state.hasProperty(ColorDictionary.LIGHT)
                ? state.setValue(ColorDictionary.LIGHT, getLight(state, carcassData))
                : state;
    }

    protected void syncLight(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof CarcassBlockEntity be)) return;
        BlockState lit = withLight(state, be.getCarcassData());
        if (lit != state) level.setBlock(pos, lit, Block.UPDATE_ALL);
    }

    public BlockState getShearedState(BlockState state) {
        return state.setValue(STAGE, SkinStage.SHEARED);
    }

    public BlockState getSkinnedState(BlockState state) {
        return state.setValue(STAGE, SkinStage.SKINNED);
    }

    public void onSkinned(CompoundTag carcassData) { }

    public boolean isBeheadable() {
        return true;
    }

    public List<ItemStack> getHeadDrops(CompoundTag carcassData) {
        return List.of();
    }

    public void onBeheaded(CompoundTag carcassData) { }

    public List<ItemStack> takeHead(CompoundTag carcassData) {
        List<ItemStack> drops = new ArrayList<>();
        ListTag toHead = new ListTag();
        ListTag stay = new ListTag();
        Map<ResourceLocation, ModelAddon<?>> addons = ModelAddonDictionary.getAddonsFor(getGeoId());
        for (Tag tag : carcassData.getList(ADDONS_KEY, Tag.TAG_COMPOUND)) {
            if (!(tag instanceof CompoundTag entry)) continue;

            ResourceLocation id = ResourceLocation.tryParse(entry.getString("Id"));
            ModelAddon<?> addon = id != null ? addons.get(id) : null;

            if (addon != null && addon.attachBone().startsWith(Bones.head()))
                toHead.add(entry);
            else
                stay.add(entry);
        }

        carcassData.remove(ADDONS_KEY);
        if (!stay.isEmpty()) carcassData.put(ADDONS_KEY, stay);

        for (ItemStack drop : getHeadDrops(carcassData)) {
            if (!toHead.isEmpty()) drop.getOrCreateTagElement("BlockEntityTag").put(ADDONS_KEY, toHead.copy());
            if (carcassData.contains(NAME_EFFECT_KEY) && NameEffectDictionary.survives(carcassData, NameEffectDictionary.Transition.HEAD))
                drop.getOrCreateTagElement("BlockEntityTag").putString(NAME_EFFECT_KEY, carcassData.getString(NAME_EFFECT_KEY));

            drops.add(drop);
        }
        NameEffectDictionary.applyTransition(carcassData, NameEffectDictionary.Transition.CARCASS_BEHEAD);
        onBeheaded(carcassData);

        return drops;
    }

    public List<ItemStack> getShearDrops(CompoundTag carcassData, net.minecraft.util.RandomSource random) {
        return List.of();
    }

    @Nullable
    public SkinStage getShearStage() {
        return null;
    }

    @Nullable
    public ResourceLocation getShearLootTable() {
        return null;
    }

    public void attachBlockRenderLayers(GeoBlockRenderer<CarcassBlockEntity> renderer) {}
    public void attachItemRenderLayers(GeoItemRenderer<CarcassBlockItem> renderer) {}
    public void attachRoasterRenderLayers(GeoBlockRenderer<RoasterBlockEntity> renderer) {}

    public boolean applyDye(String colorId, CompoundTag blockStateTag, CompoundTag carcassData) {
        return false;
    }

    public static final LootContextParamSet CARCASS_PROCESSING = new LootContextParamSet.Builder()
            .required(LootContextParams.ORIGIN)
            .optional(LootContextParams.THIS_ENTITY)
            .optional(LootContextParams.TOOL)
            .optional(LootContextParams.BLOCK_STATE)
            .optional(LootContextParams.BLOCK_ENTITY)
            .build();

    public float getHeight(BlockState state) { return 6f; }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return Block.box(4, 0, 4, 12, getHeight(blockState), 12);
    }

    public static InteractionResult tryAddons(String target, ListTag addons, Level level, BlockPos pos, BlockState state,
                                              Player player, InteractionHand hand, BlockEntity be) {
        ItemStack heldItem = player.getItemInHand(hand);

        for (Tag t : addons) {
            if (!(t instanceof CompoundTag entry)) continue;

            ResourceLocation id = ResourceLocation.tryParse(entry.getString("Id"));
            if (id == null) continue;

            ModelAddon<?> addon = ModelAddonDictionary.getAddonsFor(target).get(id);
            if (addon == null) continue;

            ModelAddon.AddonInteractionResult result = addon.interact(entry.getCompound("Data"), heldItem);

            if (result.result() != InteractionResult.PASS) {
                if (result.result() == InteractionResult.FAIL) return InteractionResult.FAIL;

                if (!level.isClientSide()) {
                    evaluateLootTable(result.lootTable(), result.fallbackLootTable(), level, pos, player, heldItem, state);

                    be.setChanged();

                    if (result.sound() != null)
                        level.playSound(null, pos, result.sound(), SoundSource.BLOCKS, 1.0f, 1.0f);

                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                    heldItem.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
                }

                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }

        return InteractionResult.PASS;
    }

    public static void appendAddonTooltips(String target, ListTag addons, List<Component> tooltip) {
        for (Tag t : addons) {
            if (!(t instanceof CompoundTag entry)) continue;

            ResourceLocation id = ResourceLocation.tryParse(entry.getString("Id"));
            if (id == null) continue;

            ModelAddon<?> addon = ModelAddonDictionary.getAddonsFor(target).get(id);
            if (addon == null) continue;

            addon.appendTooltip(entry.getCompound("Data"), tooltip);
        }
    }

    public static void evaluateLootTable(
            @Nullable ResourceLocation location, @Nullable ResourceLocation fallbackLocation,
            Level level, BlockPos pos, @Nullable Player player, @Nullable ItemStack tool, @Nullable BlockState blockState) {
        if (location == null || ((ServerLevel) level).getServer().getLootData().getElementOptional(LootDataType.TABLE, location).isEmpty()) {
            evaluateLootTable(fallbackLocation, level, pos, player, tool, blockState);
            return;
        }

        evaluateLootTable(location, level, pos, player, tool, blockState);
    }

    public static List<ItemStack> rollLootTable(@Nullable ResourceLocation location, Level level, BlockPos pos,
                                         @Nullable Player player, @Nullable ItemStack tool, @Nullable BlockState blockState) {
        if (location == null) return List.of();
        LootTable table = ((ServerLevel) level).getServer().getLootData().getLootTable(location);
        LootParams params = new LootParams.Builder((ServerLevel) level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .withOptionalParameter(LootContextParams.TOOL, tool)
                .withOptionalParameter(LootContextParams.BLOCK_STATE, blockState)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, level.getBlockEntity(pos))
                .create(CARCASS_PROCESSING);
        return table.getRandomItems(params);
    }

    public static void evaluateLootTable(@Nullable ResourceLocation location, Level level, BlockPos pos,
                                         @Nullable Player player, @Nullable ItemStack tool, @Nullable BlockState blockState) {
        rollLootTable(location, level, pos, player, tool, blockState)
                .forEach(drop -> dropLoot(level, pos, blockState, drop));
    }

    public static void dropLoot(Level level, BlockPos pos, @Nullable BlockState state, ItemStack drop) {
        if (state != null && state.hasProperty(AbstractHookableCarcassBlock.HOOKED)
                && state.getValue(AbstractHookableCarcassBlock.HOOKED)) {
            Direction front = state.getValue(FACING);
            Block.popResourceFromFace(level, pos.relative(front), front.getOpposite(), drop);
            return;
        }
        Block.popResource(level, pos, drop);
    }

    abstract public List<LimbDefinition> getLimbs();

    public List<String> getHornBones() {
        return List.of();
    }

    public static boolean isLimbRemoved(CompoundTag carcassData, int index) {
        return IntStream.of(carcassData.getIntArray(LIMBS_REMOVED_KEY)).anyMatch(n -> n == index);
    }

    public static void markLimbRemoved(CompoundTag carcassData, int index) {
        int[] current = carcassData.getIntArray(LIMBS_REMOVED_KEY);
        int[] updated = Arrays.copyOf(current, current.length + 1);
        updated[current.length] = index;
        carcassData.putIntArray(LIMBS_REMOVED_KEY, updated);
    }

    public static boolean hasHorn(CompoundTag carcassData, String horn) {
        ListTag horns = carcassData.getList(HORNS_KEY, Tag.TAG_STRING);
        return horns.contains(StringTag.valueOf(horn));
    }

    public static boolean removeHorn(CompoundTag carcassData, String horn) {
        ListTag horns = carcassData.getList(HORNS_KEY, Tag.TAG_STRING);
        boolean removed = horns.remove(StringTag.valueOf(horn));
        carcassData.put(HORNS_KEY, horns);
        return removed;
    }

    public static InteractionResult tryDehorn(String animal, Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, BlockEntity be, CompoundTag hornData) {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.getItem() instanceof AxeItem axeItem && !(axeItem instanceof CleaverItem)) {
            ListTag horns = hornData.getList(HORNS_KEY, Tag.TAG_STRING);
            boolean gotHorn = !horns.isEmpty();

            if (gotHorn) {
                horns.remove(0);
                hornData.put(HORNS_KEY, horns);

                if (!level.isClientSide) {
                    evaluateLootTable(
                            new ResourceLocation(ButchersConstants.MODID, "gameplay/" + animal + "_carcass/horn"),
                            level, pos, player, stack, state
                    );
                }
                level.playSound(null, pos, CommonSounds.CLEAVER_CHOP, SoundSource.BLOCKS, 1.0f, 1.0f);
                be.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.FAIL;
        }

        return InteractionResult.PASS;
    }

    public static void setHorns(CompoundTag carcassData, List<String> horns) {
        ListTag list = new ListTag();
        for (String s : horns) {
            list.add(StringTag.valueOf(s));
        }
        carcassData.put(HORNS_KEY, list);
    }

    public List<String> getToggleableBones() {
        return List.of();
    }

    public List<String> getHiddenBones(BlockState state, CompoundTag carcassData) {
        return List.of();
    }

    //Cleaver used on a carcass placed on a block
    abstract public void processBasic(Level level, BlockPos pos, BlockState state, Player player);

    @Override
    public @NotNull ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        CompoundTag blockStateTag = new CompoundTag();
        for (Property<?> property : state.getProperties()) {
            if (property == FACING) continue;
            if (property == AbstractHookableCarcassBlock.HOOKED) continue;
            if (property == ColorDictionary.LIGHT) continue;
            writeProperty(blockStateTag, property, state);
        }
        if (!blockStateTag.isEmpty()) {
            stack.addTagElement("BlockStateTag", blockStateTag);
        }
        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) {
            CompoundTag beData = be.saveWithoutMetadata();
            if (!beData.isEmpty()) stack.addTagElement("BlockEntityTag", beData);
        }
        return stack;
    }

    // write a single blockstate property into NBT for storage in item form, items don't support the same values as blockstates
    private static <T extends Comparable<T>> void writeProperty(CompoundTag tag, Property<T> property, BlockState state) {
        tag.putString(property.getName(), property.getName(state.getValue(property)));
    }

    public static BlockState applyBlockStateTag(BlockState state, @Nullable CompoundTag tag) {
        if (tag == null || tag.isEmpty()) return state;
        StateDefinition<Block, BlockState> def = state.getBlock().getStateDefinition();
        for (String key : tag.getAllKeys()) {
            Property<?> property = def.getProperty(key);
            if (property != null) {
                state = applyProperty(state, property, tag.getString(key));
            }
        }
        return state;
    }

    // Unify Property wildcard into T so setValue type-checks
    private static <T extends Comparable<T>> BlockState applyProperty(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }

}
