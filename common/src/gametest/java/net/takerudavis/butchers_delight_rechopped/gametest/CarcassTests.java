package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.MeatState;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;


public class CarcassTests extends Tests {

    @GameTest(template = EMPTY)
    public static void cowHookOrder(GameTestHelper helper) {
        hookOrder(helper, ButchersConstants.COW_CARCASS_ID);
    }

    @GameTest(template = EMPTY)
    public static void pigHookOrder(GameTestHelper helper) {
        hookOrder(helper, ButchersConstants.PIG_CARCASS_ID);
    }

    @GameTest(template = EMPTY)
    public static void sheepHookOrder(GameTestHelper helper) {
        hookOrder(helper, ButchersConstants.SHEEP_CARCASS_ID);
    }

    @GameTest(template = EMPTY)
    public static void goatHookOrder(GameTestHelper helper) {
        hookOrder(helper, ButchersConstants.GOAT_CARCASS_ID);
    }

    @GameTest(template = EMPTY)
    public static void llamaHookOrder(GameTestHelper helper) {
        hookOrder(helper, ButchersConstants.LLAMA_CARCASS_ID);
    }

    @GameTest(template = EMPTY)
    public static void cookedKeepsSkin(GameTestHelper helper) {
        hang(helper, carcass(ButchersConstants.PIG_CARCASS_ID)
                .setValue(AbstractCarcassBlock.BEHEADED, true)
                .setValue(AbstractCarcassBlock.MEAT, MeatState.COOKED));
        Player player = helper.makeMockSurvivalPlayer();

        use(helper, player, new ItemStack(Items.IRON_SWORD));
        helper.assertBlockProperty(CENTER, AbstractCarcassBlock.STAGE, SkinStage.INTACT);

        use(helper, player, new ItemStack(item(ButchersConstants.CLEAVER_ID)));
        helper.assertBlockProperty(CENTER, AbstractCarcassBlock.CUT, CutStage.DELIMBED);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void givenCarcass(GameTestHelper helper) {
        Player player = helper.makeMockSurvivalPlayer();
        ItemStack given = new ItemStack(item(ButchersConstants.COW_CARCASS_ID));
        ItemStack skinned = new ItemStack(item(ButchersConstants.COW_CARCASS_ID));
        skinned.getOrCreateTagElement("BlockStateTag").putString(AbstractCarcassBlock.STAGE.getName(),
                SkinStage.SKINNED.getSerializedName());
        CompoundTag before = skinned.getTag().copy();

        player.getInventory().setItem(0, given);
        player.getInventory().setItem(1, skinned);
        player.getInventory().tick();

        ItemStack creative = ((AbstractCarcassBlock) block(ButchersConstants.COW_CARCASS_ID)).getCreativeStack();
        helper.assertTrue(ItemStack.isSameItemSameTags(given, creative), "Given: " + given.getTag());
        helper.assertTrue(before.equals(skinned.getTag()), "Skinned: " + skinned.getTag());
        helper.succeed();
    }

}
