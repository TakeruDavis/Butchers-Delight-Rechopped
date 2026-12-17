package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

}
