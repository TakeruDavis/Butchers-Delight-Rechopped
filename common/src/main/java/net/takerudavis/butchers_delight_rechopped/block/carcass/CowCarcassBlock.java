package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.nbt.Tag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.common.Bones;
import net.takerudavis.butchers_delight_rechopped.block.*;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.dict.VariantDictionary;

import java.util.ArrayList;
import java.util.List;

public class CowCarcassBlock extends AbstractHookableCarcassBlock implements IRoastableCarcassBlock {

    public static final String FRONT_LEFT = "front_left";
    public static final String FRONT_RIGHT = "front_right";
    public static final String HIND_LEFT = "hind_left";
    public static final String HIND_RIGHT = "hind_right";

    public static final ResourceLocation DEFAULT_VARIANT = new ResourceLocation("minecraft", "temperate");

    public static final List<String> HORN_BONES = List.of(Bones.horn(Bones.LEFT), Bones.horn(Bones.RIGHT));

    public CowCarcassBlock(Properties properties) {
        super(ButchersConstants.COW_GEO_ID, properties);
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        return List.of(
                new LimbDefinition(Bones.leg(FRONT_RIGHT), "tooltip.butchers_delight_rechopped.cow_carcass.limb." + Bones.leg(FRONT_RIGHT)),
                new LimbDefinition(Bones.leg(FRONT_LEFT), "tooltip.butchers_delight_rechopped.cow_carcass.limb." + Bones.leg(FRONT_LEFT)),
                new LimbDefinition(Bones.leg(HIND_RIGHT), "tooltip.butchers_delight_rechopped.cow_carcass.limb." + Bones.leg(HIND_RIGHT)),
                new LimbDefinition(Bones.leg(HIND_LEFT), "tooltip.butchers_delight_rechopped.cow_carcass.limb." + Bones.leg(HIND_LEFT))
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
        if (entity instanceof Cow cow) {
            if (cow.isBaby()) return null;
            CompoundTag data = new CompoundTag();
            setHorns(data, HORN_BONES);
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
    public List<String> getHornBones() {
        return HORN_BONES;
    }

    @Override
    public List<ItemStack> getHeadDrops(CompoundTag carcassData) {
        Item head = BuiltInRegistries.ITEM.get(
                new ResourceLocation(ButchersConstants.MODID, ButchersConstants.COW_HEAD_ID)
        );
        ItemStack stack = new ItemStack(head);

        if (carcassData.contains(VARIANT_KEY)) {
            stack.getOrCreateTagElement("BlockEntityTag")
                    .putString(VARIANT_KEY, carcassData.getString(VARIANT_KEY));
        }
        CompoundTag beTag = stack.getOrCreateTagElement("BlockEntityTag");
        beTag.put(HORNS_KEY, carcassData.getList(HORNS_KEY, Tag.TAG_STRING).copy());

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
    public List<String> getToggleableBones() {
        List<String> bones = new ArrayList<>(
                List.of(Bones.spine(), Bones.head(), Bones.body(), Bones.horn(Bones.LEFT), Bones.horn(Bones.RIGHT))
        );
        getLimbs().forEach(l -> bones.add(l.boneId()));
        return bones;
    }

    @Override
    public List<String> getHiddenBones(BlockState state, CompoundTag carcassData) {
        List<String> hiddenBones = new ArrayList<>();

        for (String horn : getHornBones()) {
            if (!hasHorn(carcassData, horn)) hiddenBones.add(horn);
        }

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
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof CarcassBlockEntity be) {
            InteractionResult result = tryDehorn(getGeoId(), level, pos, state, player, hand, be, be.getCarcassData());
            if (result != InteractionResult.PASS) return result;
        }

        return super.use(state, level, pos, player, hand, hit);
    }
}
