package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.AbstractHookableCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.HookBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

import java.util.List;

abstract public class Tests {

    protected static final String EMPTY = ButchersConstants.MODID + ":empty";

    protected static final BlockPos CENTER = new BlockPos(5, 3, 5);

    protected static void hookOrder(GameTestHelper helper, String id) {
        BlockState carcass = carcass(id);
        AbstractCarcassBlock block = (AbstractCarcassBlock) carcass.getBlock();
        hang(helper, carcass);

        Player player = helper.makeMockSurvivalPlayer();
        ItemStack cleaver = new ItemStack(item(ButchersConstants.CLEAVER_ID));
        ItemStack sword = new ItemStack(Items.IRON_SWORD);

        use(helper, player, sword);
        helper.assertBlockProperty(CENTER, AbstractCarcassBlock.STAGE, SkinStage.INTACT);

        use(helper, player, cleaver);
        helper.assertBlockProperty(CENTER, AbstractCarcassBlock.BEHEADED, true);

        if (block.getShearStage() != null) {
            use(helper, player, cleaver);
            helper.assertBlockProperty(CENTER, AbstractCarcassBlock.CUT, CutStage.WHOLE);
            use(helper, player, new ItemStack(Items.SHEARS));
            helper.assertBlockProperty(CENTER, AbstractCarcassBlock.STAGE, SkinStage.SHEARED);
        }

        use(helper, player, cleaver);
        helper.assertBlockProperty(CENTER, AbstractCarcassBlock.CUT, CutStage.WHOLE);
        use(helper, player, sword);
        helper.assertBlockProperty(CENTER, AbstractCarcassBlock.STAGE, SkinStage.SKINNED);

        int legs = block.getLimbs().size();
        for (int i = 0; i < legs; i++) {
            use(helper, player, cleaver);
            helper.assertBlockProperty(CENTER, AbstractCarcassBlock.CUT, CutStage.DELIMBED);
        }

        use(helper, player, cleaver);
        helper.assertBlockProperty(CENTER, AbstractCarcassBlock.CUT, CutStage.BUTCHERED);
        use(helper, player, cleaver);
        helper.assertBlockPresent(Blocks.AIR, CENTER);

        // head, legs, body, spine
        int cuts = 1 + legs + 2;
        helper.assertTrue(cleaver.getDamageValue() == cuts, "Cleaver damage " + cleaver.getDamageValue());
        helper.succeed();
    }

    protected static void hang(GameTestHelper helper, BlockState carcass) {
        helper.setBlock(CENTER.north(), Blocks.STONE);
        helper.setBlock(CENTER.north().above(), Blocks.STONE);
        helper.setBlock(CENTER.above(), block(ButchersConstants.HOOK_ID).defaultBlockState().setValue(HookBlock.FACING,
                Direction.SOUTH));
        helper.setBlock(CENTER, carcass
                .setValue(AbstractCarcassBlock.FACING, Direction.SOUTH)
                .setValue(AbstractHookableCarcassBlock.HOOKED, true));
    }

    protected static void use(GameTestHelper helper, Player player, ItemStack tool) {
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        helper.useBlock(CENTER, player);
    }

    protected static BlockState carcass(String id) {
        return block(id).defaultBlockState();
    }

    protected static Item item(String id) {
        return BuiltInRegistries.ITEM.get(new ResourceLocation(ButchersConstants.MODID, id));
    }

    protected static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(new ResourceLocation(ButchersConstants.MODID, id));
    }

    protected static List<ItemStack> takeDrops(GameTestHelper helper) {
        List<ItemEntity> drops = helper.getEntities(EntityType.ITEM, CENTER, 2);
        drops.forEach(ItemEntity::discard);
        return drops.stream().map(ItemEntity::getItem).toList();
    }

    protected static List<ItemStack> kill(GameTestHelper helper, EntityType<? extends AgeableMob> type, ItemStack weapon, String name,
                                        boolean baby) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        AgeableMob animal = helper.spawn(type, CENTER);
        animal.setBaby(baby);
        if (!name.isEmpty()) animal.setCustomName(Component.literal(name));
        animal.hurt(helper.getLevel().damageSources().playerAttack(player), 1000);
        return takeDrops(helper);
    }

    protected static ItemStack cleaver() {
        return new ItemStack(item(ButchersConstants.CLEAVER_ID));
    }

    protected static void hangItem(GameTestHelper helper, Player player, ItemStack carcass) {
        hang(helper, carcass(ButchersConstants.COW_CARCASS_ID));
        helper.setBlock(CENTER, Blocks.AIR);
        player.setItemInHand(InteractionHand.MAIN_HAND, carcass);
        helper.useBlock(CENTER.above(), player);
        helper.assertTrue(carcass.isEmpty(), "Not hooked");
    }

    protected static ItemStack takeOff(GameTestHelper helper, Player player, String carcassId) {
        use(helper, player, ItemStack.EMPTY);
        helper.assertBlockPresent(Blocks.AIR, CENTER);
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item(carcassId))) return stack;
        }
        helper.fail("No " + carcassId);
        return ItemStack.EMPTY;
    }

    protected static ItemStack single(GameTestHelper helper, Item expected) {
        List<ItemStack> drops = takeDrops(helper);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(expected), drops + ", not " + expected);
        return drops.get(0);
    }

    protected static ItemStack smelt(GameTestHelper helper, ItemStack input, Item expected) {
        SimpleContainer furnace = new SimpleContainer(input);
        ItemStack result = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING, furnace, helper.getLevel())
                .map(recipe -> recipe.assemble(furnace, helper.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(expected), input + " became " + result);
        return result;
    }

    protected static void assertSurvivesPlacing(GameTestHelper helper, Player player, ItemStack head) {
        BlockPos floor = CENTER.below(2);
        // placeAt uses the item in hand, not the one passed in
        player.setItemInHand(InteractionHand.MAIN_HAND, head.copy());
        helper.placeAt(player, player.getMainHandItem(), floor, Direction.UP);
        helper.getLevel().destroyBlock(helper.absolutePos(floor.above()), true);
        ItemStack drop = single(helper, head.getItem());
        helper.assertTrue(ItemStack.isSameItemSameTags(head, drop), head.getTag() + " became " + drop.getTag());
    }

    protected static void assertHorns(GameTestHelper helper, ItemStack stack, int expected) {
        int horns = stack.getOrCreateTagElement("BlockEntityTag").getList(AbstractCarcassBlock.HORNS_KEY, Tag.TAG_STRING).size();
        helper.assertTrue(horns == expected, horns + " horns on " + stack);
    }

    protected static void assertEffect(GameTestHelper helper, CompoundTag data, String expected) {
        String effect = data == null ? "" : data.getString(AbstractCarcassBlock.NAME_EFFECT_KEY);
        helper.assertTrue(effect.equals(expected), "Name effect: " + effect);
    }

}
