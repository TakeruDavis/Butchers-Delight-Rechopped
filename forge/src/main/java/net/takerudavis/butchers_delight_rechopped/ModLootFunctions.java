package net.takerudavis.butchers_delight_rechopped;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.ReplaceIfPresentFunction;

public class ModLootFunctions {

    public static final DeferredRegister<LootItemFunctionType> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, ButchersConstants.MODID);

    public static final RegistryObject<LootItemFunctionType> REPLACE_IF_PRESENT = register("replace_if_present");

    private static RegistryObject<LootItemFunctionType> register(String name) {
        return LOOT_FUNCTIONS.register(name, () ->  new
                LootItemFunctionType(new ReplaceIfPresentFunction.Serializer()));
    }

    public static void register(IEventBus modEventBus) {
        LOOT_FUNCTIONS.register(modEventBus);
    }

}
