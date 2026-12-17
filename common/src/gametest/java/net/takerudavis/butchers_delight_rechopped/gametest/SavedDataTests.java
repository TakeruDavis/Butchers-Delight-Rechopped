package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.block.entity.TanningRackBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;

import java.util.List;
import java.util.Map;

public class SavedDataTests extends Tests {

    private static final String DINNERBONE = "minecraft:dinnerbone";

    private static final String JEB = "minecraft:jeb";

    private static final Map<EntityType<? extends AgeableMob>, String> ANIMALS = Map.of(
            EntityType.COW, ButchersConstants.COW_CARCASS_ID,
            EntityType.PIG, ButchersConstants.PIG_CARCASS_ID,
            EntityType.SHEEP, ButchersConstants.SHEEP_CARCASS_ID,
            EntityType.GOAT, ButchersConstants.GOAT_CARCASS_ID,
            EntityType.LLAMA, ButchersConstants.LLAMA_CARCASS_ID,
            EntityType.CHICKEN, ButchersConstants.CHICKEN_CARCASS_ID,
            EntityType.RABBIT, ButchersConstants.RABBIT_CARCASS_ID
    );

    private static final List<String> HEADS = List.of(
            ButchersConstants.COW_HEAD_ID,
            ButchersConstants.COW_SKULL_ID,
            ButchersConstants.PIG_HEAD_ID,
            ButchersConstants.SHEEP_HEAD_ID,
            ButchersConstants.SHEEP_SKULL_ID,
            ButchersConstants.GOAT_HEAD_ID,
            ButchersConstants.GOAT_SKULL_ID,
            ButchersConstants.LLAMA_HEAD_ID
    );

    @GameTest(template = EMPTY)
    public static void cleaverKill(GameTestHelper helper) {
        ANIMALS.forEach((type, id) -> {
            List<ItemStack> drops = kill(helper, type, cleaver(), "Dinnerbone", false);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(item(id)), type + ": " + drops);
            assertEffect(helper, CarcassBlockItem.getCarcassData(drops.get(0)), DINNERBONE);
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void noCarcass(GameTestHelper helper) {
        ANIMALS.forEach((type, id) -> {
            List<ItemStack> sword = kill(helper, type, new ItemStack(Items.IRON_SWORD), "", false);
            helper.assertTrue(sword.stream().noneMatch(drop -> drop.is(item(id))), type + ", sword");
            List<ItemStack> baby = kill(helper, type, cleaver(), "", true);
            helper.assertTrue(baby.stream().noneMatch(drop -> drop.is(item(id))), type + ", baby");
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void creativeCarcass(GameTestHelper helper) {
        ANIMALS.forEach((type, id) -> {
            CompoundTag killed = CarcassBlockItem.getCarcassData(kill(helper, type, cleaver(), "", false).get(0));
            CompoundTag creative = CarcassBlockItem.getCarcassData(((AbstractCarcassBlock) block(id)).getCreativeStack());
            helper.assertTrue(creative.getAllKeys().equals(killed.getAllKeys()), creative + " / " + killed);
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void givenHeads(GameTestHelper helper) {
        Player player = helper.makeMockSurvivalPlayer();
        for (String id : HEADS) {
            player.getInventory().setItem(0, new ItemStack(item(id)));
            player.getInventory().tick();
            assertSurvivesPlacing(helper, player, player.getInventory().getItem(0).copy());
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void hornsAndNameStayOnCow(GameTestHelper helper) {
        keepsHornsAndName(helper, EntityType.COW, ButchersConstants.COW_HEAD_ID,
                ButchersConstants.COW_SKULL_ID, ButchersConstants.COW_HIDE_ID);
    }

    @GameTest(template = EMPTY)
    public static void hornsAndNameStayOnGoat(GameTestHelper helper) {
        keepsHornsAndName(helper, EntityType.GOAT, ButchersConstants.GOAT_HEAD_ID,
                ButchersConstants.GOAT_SKULL_ID, ButchersConstants.GOAT_FUR_ID);
    }

    @GameTest(template = EMPTY)
    public static void jebStaysOnWoolOnly(GameTestHelper helper) {
        Player player = helper.makeMockSurvivalPlayer();
        hangItem(helper, player, kill(helper, EntityType.SHEEP, cleaver(), "jeb_", false).get(0));

        use(helper, player, cleaver());
        ItemStack head = single(helper, item(ButchersConstants.SHEEP_HEAD_ID));
        assertEffect(helper, head.getTagElement("BlockEntityTag"), JEB);
        assertEffect(helper, smelt(helper, head, item(ButchersConstants.SHEEP_SKULL_ID)).getTagElement("BlockEntityTag"), "");

        use(helper, player, new ItemStack(Items.IRON_SWORD));
        ItemStack fur = single(helper, item(ButchersConstants.SHEEP_FUR_ID));
        assertEffect(helper, fur.getTag(), JEB);
        assertEffect(helper, CarcassBlockItem.getCarcassData(takeOff(helper, player, ButchersConstants.SHEEP_CARCASS_ID)), "");

        helper.setBlock(CENTER, block(ButchersConstants.TANNING_RACK_ID));
        use(helper, player, fur);
        use(helper, player, new ItemStack(Items.SHEARS));
        assertEffect(helper, ((TanningRackBlockEntity) helper.getBlockEntity(CENTER)).getHide().getTag(), "");
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void jebIsGoneAfterCooking(GameTestHelper helper) {
        ItemStack carcass = kill(helper, EntityType.SHEEP, cleaver(), "jeb_", false).get(0);
        helper.setBlock(CENTER.below(), Blocks.CAMPFIRE);
        helper.setBlock(CENTER, block(ButchersConstants.ROASTER_ID));
        use(helper, helper.makeMockSurvivalPlayer(), carcass);
        RoasterBlockEntity roaster = (RoasterBlockEntity) helper.getBlockEntity(CENTER);

        helper.runAtTickTime(RoasterBlockEntity.COOK_TIME + 10,
                () -> assertEffect(helper, CarcassBlockItem.getCarcassData(roaster.getCarcass()), JEB));
        helper.runAtTickTime(RoasterBlockEntity.COOK_TIME * 2 + 10, () -> {
            assertEffect(helper, CarcassBlockItem.getCarcassData(roaster.getCarcass()), "");
            helper.succeed();
        });
    }

    private static void keepsHornsAndName(GameTestHelper helper, EntityType<? extends AgeableMob> type, String headId, String skullId,
                                          String hideId) {
        Player player = helper.makeMockSurvivalPlayer();
        hangItem(helper, player, kill(helper, type, cleaver(), "Dinnerbone", false).get(0));

        use(helper, player, new ItemStack(Items.IRON_AXE));
        takeDrops(helper);

        use(helper, player, cleaver());
        ItemStack head = single(helper, item(headId));
        assertHorns(helper, head, 1);
        assertEffect(helper, head.getTagElement("BlockEntityTag"), DINNERBONE);

        use(helper, player, new ItemStack(Items.IRON_SWORD));
        assertEffect(helper, single(helper, item(hideId)).getTag(), DINNERBONE);
        assertEffect(helper, CarcassBlockItem.getCarcassData(takeOff(helper, player, ANIMALS.get(type))), DINNERBONE);

        assertSurvivesPlacing(helper, player, head);
        ItemStack skull = smelt(helper, head, item(skullId));
        assertHorns(helper, skull, 1);
        assertEffect(helper, skull.getTagElement("BlockEntityTag"), DINNERBONE);
        assertSurvivesPlacing(helper, player, skull);
        helper.succeed();
    }

}
