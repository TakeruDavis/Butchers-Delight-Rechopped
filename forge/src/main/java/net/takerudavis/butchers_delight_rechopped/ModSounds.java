package net.takerudavis.butchers_delight_rechopped;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, ButchersConstants.MODID);

    public static final RegistryObject<SoundEvent> CLEAVER_CHOP = register("item.cleaver.chop");
    public static final RegistryObject<SoundEvent> ROASTER_SINGE = register("block.roaster.singe");
    public static final RegistryObject<SoundEvent> ROASTER_SIZZLE = register("block.roaster.sizzle");
    public static final RegistryObject<SoundEvent> TANNING_PLACE = register("block.tanning_rack.place");
    public static final RegistryObject<SoundEvent> TANNING_CUT = register("block.tanning_rack.cut");
    public static final RegistryObject<SoundEvent> FALL_THUD = register("block.carcass.fall.thud");
    public static final RegistryObject<SoundEvent> FALL_SQUELCH = register("block.carcass.fall.squelch");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(ButchersConstants.MODID, name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }

}
