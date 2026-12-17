package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.takerudavis.butchers_delight_rechopped.block.entity.TanningRackBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractFurItem;

import java.util.List;

public class TanningRackTests extends Tests {

    private static final List<String> FURS = List.of(
            ButchersConstants.SHEEP_FUR_ID,
            ButchersConstants.GOAT_FUR_ID,
            ButchersConstants.LLAMA_FUR_ID
    );

    private static final List<String> HIDES = List.of(
            ButchersConstants.COW_HIDE_ID,
            ButchersConstants.PIG_HIDE_ID,
            ButchersConstants.SHEEP_HIDE_ID,
            ButchersConstants.GOAT_HIDE_ID,
            ButchersConstants.LLAMA_HIDE_ID
    );

    @GameTest(template = EMPTY)
    public static void scraping(GameTestHelper helper) {
        Player player = placeRack(helper);
        for (String id : HIDES) {
            // random result
            for (int i = 0; i < 20; i++) {
                use(helper, player, new ItemStack(item(id)));
                use(helper, player, new ItemStack(Items.IRON_SWORD));
                helper.assertFalse(rack(helper).hasHide(), id);

                List<ItemStack> drops = takeDrops(helper);
                helper.assertTrue(drops.size() == 1
                                && (drops.get(0).is(Items.LEATHER) || drops.get(0).is(item(ButchersConstants.LEATHER_SCRAP_ID))),
                        id + ": " + drops);
            }
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void furCannotBeScraped(GameTestHelper helper) {
        Player player = placeRack(helper);
        for (String id : FURS) {
            rack(helper).setHide(new ItemStack(item(id)));
            ItemStack sword = new ItemStack(Items.IRON_SWORD);
            use(helper, player, sword);
            assertHide(helper, item(id));
            helper.assertTrue(sword.getDamageValue() == 0, id);
        }
        helper.assertTrue(takeDrops(helper).isEmpty(), "Fur dropped something");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void furToHide(GameTestHelper helper) {
        Player player = placeRack(helper);
        for (String id : FURS) {
            rack(helper).setHide(new ItemStack(item(id)));
            ItemStack shears = new ItemStack(Items.SHEARS);
            use(helper, player, shears);
            assertHide(helper, ((AbstractFurItem<?>) item(id)).getHide());
            helper.assertTrue(shears.getDamageValue() == 1, id);
            helper.assertFalse(takeDrops(helper).isEmpty(), id);

            use(helper, player, shears);
            helper.assertTrue(shears.getDamageValue() == 1, id + " sheared twice");
            helper.assertTrue(takeDrops(helper).isEmpty(), id + " sheared twice");
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void dyedFurGivesDyedWool(GameTestHelper helper) {
        Player player = placeRack(helper);
        rack(helper).setHide(new ItemStack(item(ButchersConstants.SHEEP_FUR_ID)));
        ItemStack dye = new ItemStack(Items.RED_DYE, 3);
        use(helper, player, dye);
        helper.assertTrue(dye.getCount() == 2, "Dye not used");
        use(helper, player, dye);
        helper.assertTrue(dye.getCount() == 2, "Dyed twice");

        use(helper, player, new ItemStack(Items.SHEARS));
        List<ItemStack> drops = takeDrops(helper);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.RED_WOOL), drops.toString());

        use(helper, player, dye);
        helper.assertTrue(dye.getCount() == 2, "Dyed a hide");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void hideOnAndOff(GameTestHelper helper) {
        Player player = placeRack(helper);
        ItemStack hides = new ItemStack(item(ButchersConstants.COW_HIDE_ID), 2);
        use(helper, player, hides);
        assertHide(helper, item(ButchersConstants.COW_HIDE_ID));
        helper.assertTrue(hides.getCount() == 1, "Hide not used");

        use(helper, player, hides);
        helper.assertTrue(hides.getCount() == 1, "Second hide used");

        use(helper, player, ItemStack.EMPTY);
        helper.assertFalse(rack(helper).hasHide(), "Still on the rack");
        helper.assertTrue(player.getInventory().countItem(item(ButchersConstants.COW_HIDE_ID)) == 1, "Not in the inventory");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brokenRackDropsHide(GameTestHelper helper) {
        placeRack(helper);
        rack(helper).setHide(new ItemStack(item(ButchersConstants.COW_HIDE_ID)));
        helper.destroyBlock(CENTER);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(item(ButchersConstants.COW_HIDE_ID), CENTER, 2));
    }

    private static Player placeRack(GameTestHelper helper) {
        helper.setBlock(CENTER, block(ButchersConstants.TANNING_RACK_ID));
        return helper.makeMockSurvivalPlayer();
    }

    private static TanningRackBlockEntity rack(GameTestHelper helper) {
        return (TanningRackBlockEntity) helper.getBlockEntity(CENTER);
    }

    private static void assertHide(GameTestHelper helper, Item expected) {
        ItemStack hide = rack(helper).getHide();
        helper.assertTrue(hide.is(expected), hide + ", not " + expected);
    }

}
