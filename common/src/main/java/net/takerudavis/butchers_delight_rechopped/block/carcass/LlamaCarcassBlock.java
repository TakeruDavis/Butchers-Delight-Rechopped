package net.takerudavis.butchers_delight_rechopped.block.carcass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractHookableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.IRoastableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.MeatState;
import net.takerudavis.butchers_delight_rechopped.block.ProcessingStage;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.LlamaHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class LlamaCarcassBlock extends AbstractHookableCarcassBlock implements IRoastableCarcassBlock {
    public static final String VARIANT_KEY = "Variant";

    public LlamaCarcassBlock(Properties properties) {
        super("llama", properties);
    }

    @Override
    public List<LimbDefinition> getLimbs() {
        return List.of(
                new LimbDefinition("leg0", "tooltip.butchers_delight_rechopped.llama_carcass.limb.leg0"),
                new LimbDefinition("leg1", "tooltip.butchers_delight_rechopped.llama_carcass.limb.leg1"),
                new LimbDefinition("leg2", "tooltip.butchers_delight_rechopped.llama_carcass.limb.leg2"),
                new LimbDefinition("leg3", "tooltip.butchers_delight_rechopped.llama_carcass.limb.leg3")
        );
    }

    @Override
    public CompoundTag extractAnimalData(LivingEntity entity) {
        if (entity instanceof Llama llama) {
            CompoundTag data = new CompoundTag();
            data.putString(VARIANT_KEY, llama.getVariant().getSerializedName());
            return data;
        }
        return null;
    }

    @Override
    public @Nullable ResourceLocation getVanillaSkin(CompoundTag carcassData) {
        String variant = carcassData.getString(VARIANT_KEY);
        if (variant.isEmpty()) variant = "creamy";
        return new ResourceLocation("minecraft", "textures/entity/llama/" + variant + ".png");
    }

    @Override
    public List<ItemStack> getHeadDrops(CompoundTag carcassData) {
        Item head = BuiltInRegistries.ITEM.get(
                new ResourceLocation(ButchersConstants.MODID, ButchersConstants.LLAMA_HEAD_ID)
        );
        ItemStack stack = new ItemStack(head);
        stack.getOrCreateTag().put("SkullOwner",
                NbtUtils.writeGameProfile(new CompoundTag(), LlamaHeadBlockEntity.KOLISH_PROFILE));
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
    public ProcessingStage burnOuterStage() {
        return ProcessingStage.SHEARED;
    }

    @Override
    public ResourceLocation getBurnLootTable() {
        return lootTable("burn_outer");
    }

    public static DyeColor variantToColor(String variant) {
        return switch (variant) {
            case "brown" -> DyeColor.BROWN;
            case "gray" -> DyeColor.LIGHT_GRAY;
            default -> DyeColor.WHITE;
        };
    }

    @Override
    public List<ItemStack> getShearDrops(CompoundTag carcassData, net.minecraft.util.RandomSource random) {
        DyeColor color = variantToColor(carcassData.getString(VARIANT_KEY));
        Block wool = BuiltInRegistries.BLOCK.get(new ResourceLocation(color.getName() + "_wool"));
        return List.of(new ItemStack(wool, 1 + random.nextInt(3)));
    }

    @Override
    public List<ItemStack> getSkinningDrops(BlockState state, CompoundTag carcassData, RandomSource random) {
        if (state.getValue(STAGE) == ProcessingStage.INTACT) {
            return getShearDrops(carcassData, random); //temporary, until we start dropping furred hides
        }
        return List.of();
    }

    @Override
    public void onSkinned(CompoundTag carcassData) {
        carcassData.remove(VARIANT_KEY);
    }

    @Override
    public List<String> getToggleableBones() {
        List<String> bones = new ArrayList<>(List.of("spine", "head", "body"));
        getLimbs().forEach(l -> bones.add(l.boneId()));
        return bones;
    }

    @Override
    public List<String> getHiddenBones(BlockState state, CompoundTag carcassData) {
        List<String> hiddenBones = new ArrayList<>();

        if (state.getValue(STAGE) != ProcessingStage.BUTCHERED) {
            hiddenBones.add("spine");
        } else {
            hiddenBones.add("body");
        }

        List<LimbDefinition> limbs = getLimbs();
        for (int i : carcassData.getIntArray(LIMBS_REMOVED_KEY)) {
            if (i >= 0 && i < limbs.size()) hiddenBones.add(limbs.get(i).boneId());
        }

        if (state.getValue(BEHEADED)) {
            hiddenBones.add("head");
        }

        return hiddenBones;
    }

    @Override
    public String getTextureName(BlockState state) {
        if (state.getValue(MEAT) != MeatState.COOKED && state.getValue(STAGE) == ProcessingStage.SHEARED) {
            return "sheared";
        }
        return super.getTextureName(state);
    }

    @Override
    public ResourceLocation getTexture(BlockState state, CompoundTag carcassData) {
        if (getTextureName(state).equals("sheared")) {
            String variant = carcassData.getString(VARIANT_KEY);
            if (variant.isEmpty()) variant = "creamy";
            return new ResourceLocation(ButchersConstants.MODID,
                    "textures/block/carcass/llama/sheared_" + variant + ".png");
        }
        return super.getTexture(state, carcassData);
    }

}