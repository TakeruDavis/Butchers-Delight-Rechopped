package net.takerudavis.butchers_delight_rechopped.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;

import java.util.Map;

public class LightTests extends Tests {

    private static final String GLOWING = "test:glowing";

    private static final String WHITE = "minecraft:white";

    private static final int LIGHT = 12;

    // goats keep their beard
    private static final Map<String, Integer> SHEARED_LIGHT = Map.of(
            ButchersConstants.SHEEP_CARCASS_ID, 0,
            ButchersConstants.LLAMA_CARCASS_ID, 0,
            ButchersConstants.GOAT_CARCASS_ID, LIGHT / 2
    );

    // vanilla dyes don't glow
    static {
        ColorDictionary.register(new ColorDictionary.Entry(GLOWING, new float[]{1, 1, 1}, "", new ResourceLocation("white_wool"),
                DyeColor.WHITE, LIGHT, null));
        ColorDictionary.registerDyeExtractor(item -> item == Items.GLOW_INK_SAC ? GLOWING : null);
    }

    @GameTest(template = EMPTY)
    public static void onHook(GameTestHelper helper) {
        SHEARED_LIGHT.forEach((id, sheared) -> {
            Player player = helper.makeMockSurvivalPlayer();
            hangItem(helper, player, stack(id, GLOWING));
            assertLight(helper, id, LIGHT);
            use(helper, player, new ItemStack(Items.SHEARS));
            assertLight(helper, id, sheared);
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void dyedOnHook(GameTestHelper helper) {
        SHEARED_LIGHT.keySet().forEach(id -> {
            Player player = helper.makeMockSurvivalPlayer();
            hangItem(helper, player, stack(id, WHITE));
            assertLight(helper, id, 0);
            use(helper, player, new ItemStack(Items.GLOW_INK_SAC));
            assertLight(helper, id, LIGHT);
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void onRoaster(GameTestHelper helper) {
        SHEARED_LIGHT.forEach((id, sheared) -> {
            Player player = roast(helper, stack(id, GLOWING));
            assertLight(helper, id, LIGHT);
            use(helper, player, new ItemStack(Items.SHEARS));
            assertLight(helper, id, sheared);
            use(helper, player, ItemStack.EMPTY);
            assertLight(helper, "Empty roaster", 0);
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void dyedOnRoaster(GameTestHelper helper) {
        SHEARED_LIGHT.keySet().forEach(id -> {
            Player player = roast(helper, stack(id, WHITE));
            assertLight(helper, id, 0);
            use(helper, player, new ItemStack(Items.GLOW_INK_SAC));
            assertLight(helper, id, LIGHT);
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void goatBeard(GameTestHelper helper) {
        ItemStack cleaver = new ItemStack(item(ButchersConstants.CLEAVER_ID));
        ItemStack shears = new ItemStack(Items.SHEARS);
        Player player = helper.makeMockSurvivalPlayer();

        hangItem(helper, player, stack(ButchersConstants.GOAT_CARCASS_ID, GLOWING));
        use(helper, player, shears);
        use(helper, player, cleaver);
        assertLight(helper, "Sheared goat", 0);

        hangItem(helper, player, stack(ButchersConstants.GOAT_CARCASS_ID, GLOWING));
        use(helper, player, cleaver);
        assertLight(helper, "Beheaded goat", LIGHT);
        use(helper, player, shears);
        assertLight(helper, "Sheared goat", 0);

        player = roast(helper, stack(ButchersConstants.GOAT_CARCASS_ID, GLOWING));
        use(helper, player, shears);
        use(helper, player, cleaver);
        assertLight(helper, "Roasted goat", 0);
        helper.succeed();
    }

    private static Player roast(GameTestHelper helper, ItemStack carcass) {
        Player player = helper.makeMockSurvivalPlayer();
        helper.setBlock(CENTER, Blocks.AIR);
        helper.setBlock(CENTER, block(ButchersConstants.ROASTER_ID));

        // llamas only fit without the head
        if (carcass.is(item(ButchersConstants.LLAMA_CARCASS_ID)))
            carcass.getOrCreateTagElement("BlockStateTag").putString(AbstractCarcassBlock.BEHEADED.getName(), "true");
        use(helper, player, carcass);
        return player;
    }

    private static ItemStack stack(String id, String color) {
        ItemStack stack = ((AbstractCarcassBlock) block(id)).getCreativeStack();
        CompoundTag data = CarcassBlockItem.getCarcassData(stack);
        data.putString(AbstractCarcassBlock.WOOL_COLOR_KEY, color);
        stack.getOrCreateTagElement("BlockEntityTag").put("CarcassData", data);
        return stack;
    }

    private static void assertLight(GameTestHelper helper, String what, int expected) {
        int light = helper.getBlockState(CENTER).getLightEmission();
        helper.assertTrue(light == expected, what + " has light " + light + ", not " + expected);
    }

}
