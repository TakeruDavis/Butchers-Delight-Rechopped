package net.takerudavis.butchers_delight_rechopped;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.entity.FallingCarcassEntity;

public class ModEntities {


    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ButchersConstants.MODID);

    public static final RegistryObject<EntityType<FallingCarcassEntity>> FALLING_CARCASS = ENTITIES.register(
            ButchersConstants.FALLING_CARCASS,
            () -> EntityType.Builder.of(FallingCarcassEntity::new, MobCategory.MISC)
                    .sized(0.98f, 0.98f).clientTrackingRange(10).updateInterval(20)
                    .build(ButchersConstants.FALLING_CARCASS)
    );

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        modEventBus.addListener((FMLCommonSetupEvent event) ->
                FallingCarcassEntity.TYPE = FALLING_CARCASS.get());
    }

}
