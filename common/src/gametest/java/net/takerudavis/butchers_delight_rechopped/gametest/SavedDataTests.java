package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;

import java.util.List;
import java.util.Map;

public class SavedDataTests extends Tests {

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

}
