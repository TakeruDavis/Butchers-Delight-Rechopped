package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.RoasterBlock;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.CutStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.MeatState;
import net.takerudavis.butchers_delight_rechopped.block.carcass_enum.SkinStage;
import net.takerudavis.butchers_delight_rechopped.block.entity.RoasterBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

public class RoasterTests extends Tests {

    private static final int COOK = RoasterBlockEntity.COOK_TIME;

    private static final int SOUL_COOK = (int) (COOK / 1.25f);

    // starts a few ticks late
    private static final int MARGIN = 10;

    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void singeFirst(GameTestHelper helper) {
        roast(helper, Blocks.CAMPFIRE, ButchersConstants.SHEEP_CARCASS_ID);
        helper.runAtTickTime(COOK - MARGIN, () -> assertCarcass(helper, SkinStage.INTACT, MeatState.FRESH));
        helper.runAtTickTime(COOK + MARGIN, () -> assertCarcass(helper, SkinStage.SHEARED, MeatState.FRESH));
        helper.runAtTickTime(COOK * 2 - MARGIN, () -> assertCarcass(helper, SkinStage.SHEARED, MeatState.FRESH));
        helper.runAtTickTime(COOK * 2 + MARGIN, () -> {
            assertCarcass(helper, SkinStage.SHEARED, MeatState.COOKED);
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void cowCooksWithSkin(GameTestHelper helper) {
        roast(helper, Blocks.CAMPFIRE, ButchersConstants.COW_CARCASS_ID);
        helper.runAtTickTime(COOK - MARGIN, () -> assertCarcass(helper, SkinStage.INTACT, MeatState.FRESH));
        helper.runAtTickTime(COOK + MARGIN, () -> {
            assertCarcass(helper, SkinStage.INTACT, MeatState.COOKED);
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void soulFaster(GameTestHelper helper) {
        roast(helper, Blocks.SOUL_CAMPFIRE, ButchersConstants.COW_CARCASS_ID);
        helper.runAtTickTime(SOUL_COOK - MARGIN, () -> assertCarcass(helper, SkinStage.INTACT, MeatState.FRESH));
        helper.runAtTickTime(SOUL_COOK + MARGIN, () -> {
            assertCarcass(helper, SkinStage.INTACT, MeatState.COOKED);
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void needsFire(GameTestHelper helper) {
        roast(helper, Blocks.AIR, ButchersConstants.COW_CARCASS_ID);
        helper.runAtTickTime(COOK + MARGIN, () -> {
            assertCarcass(helper, SkinStage.INTACT, MeatState.FRESH);
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void onlyWhole(GameTestHelper helper) {
        helper.setBlock(CENTER, block(ButchersConstants.ROASTER_ID));
        ItemStack carcass = new ItemStack(item(ButchersConstants.COW_CARCASS_ID));
        carcass.getOrCreateTagElement("BlockStateTag").putString(AbstractCarcassBlock.CUT.getName(),
                CutStage.DELIMBED.getSerializedName());

        use(helper, helper.makeMockSurvivalPlayer(), carcass);
        helper.assertBlockProperty(CENTER, RoasterBlock.HAS_CARCASS, false);
        helper.assertTrue(carcass.getCount() == 1, "Carcass used up");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void shearing(GameTestHelper helper) {
        Player player = roast(helper, Blocks.AIR, ButchersConstants.SHEEP_CARCASS_ID);
        ItemStack shears = new ItemStack(Items.SHEARS);
        use(helper, player, shears);
        assertCarcass(helper, SkinStage.SHEARED, MeatState.FRESH);
        helper.assertTrue(shears.getDamageValue() == 1, "Shears not worn");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void shearBeforeCut(GameTestHelper helper) {
        Player player = roast(helper, Blocks.AIR, ButchersConstants.SHEEP_CARCASS_ID);
        ItemStack cleaver = new ItemStack(item(ButchersConstants.CLEAVER_ID));
        use(helper, player, cleaver);
        use(helper, player, cleaver);
        helper.assertBlockProperty(CENTER, RoasterBlock.HAS_CARCASS, true);

        use(helper, player, new ItemStack(Items.SHEARS));
        use(helper, player, cleaver);
        helper.assertBlockProperty(CENTER, RoasterBlock.HAS_CARCASS, false);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void dropsCarcass(GameTestHelper helper) {
        BlockPos pos = new BlockPos(5, 2, 5);
        helper.setBlock(pos, block(ButchersConstants.ROASTER_ID));
        ((RoasterBlockEntity) helper.getBlockEntity(pos)).setCarcass(new ItemStack(block(ButchersConstants.COW_CARCASS_ID).asItem()));
        helper.destroyBlock(pos);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(block(ButchersConstants.COW_CARCASS_ID).asItem(), pos, 2));
    }

    private static Player roast(GameTestHelper helper, Block fire, String id) {
        helper.setBlock(CENTER.below(), fire);
        helper.setBlock(CENTER, block(ButchersConstants.ROASTER_ID));
        Player player = helper.makeMockSurvivalPlayer();
        use(helper, player, new ItemStack(item(id)));
        helper.assertBlockProperty(CENTER, RoasterBlock.HAS_CARCASS, true);
        return player;
    }

    private static void assertCarcass(GameTestHelper helper, SkinStage skin, MeatState meat) {
        ItemStack stack = ((RoasterBlockEntity) helper.getBlockEntity(CENTER)).getCarcass();
        BlockState carcass = AbstractCarcassBlock.applyBlockStateTag(
                Block.byItem(stack.getItem()).defaultBlockState(), stack.getTagElement("BlockStateTag"));
        helper.assertTrue(carcass.getValue(AbstractCarcassBlock.STAGE) == skin && carcass.getValue(AbstractCarcassBlock.MEAT) == meat,
                carcass.toString());
    }

}
