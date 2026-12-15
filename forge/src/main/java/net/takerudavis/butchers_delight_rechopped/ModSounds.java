package net.takerudavis.butchers_delight_rechopped;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

import java.util.function.Supplier;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, ButchersConstants.MODID);

    public static final RegistryObject<SoundEvent> CLEAVER_CHOP = register("item.cleaver.chop");
    public static final RegistryObject<SoundEvent> CARCASS_PLACE = register("block.carcass.place");
    public static final RegistryObject<SoundEvent> CARCASS_BREAK = register("block.carcass.break");
    public static final RegistryObject<SoundEvent> CARCASS_TAKE = register("block.carcass.take");
    public static final RegistryObject<SoundEvent> CARCASS_SHEAR = register("block.carcass.shear");
    public static final RegistryObject<SoundEvent> CARCASS_THUD = register("block.carcass.fall.thud");
    public static final RegistryObject<SoundEvent> CARCASS_SQUELCH = register("block.carcass.fall.squelch");
    public static final RegistryObject<SoundEvent> HOOK_PLACE = register("block.hook.place");
    public static final RegistryObject<SoundEvent> HOOK_BREAK = register("block.hook.break");
    public static final RegistryObject<SoundEvent> HOOK_PUT = register("block.hook.put");
    public static final RegistryObject<SoundEvent> HOOK_TAKE = register("block.hook.take");
    public static final RegistryObject<SoundEvent> ROASTER_PLACE = register("block.roaster.place");
    public static final RegistryObject<SoundEvent> ROASTER_BREAK = register("block.roaster.break");
    public static final RegistryObject<SoundEvent> ROASTER_SINGE = register("block.roaster.singe");
    public static final RegistryObject<SoundEvent> ROASTER_SIZZLE = register("block.roaster.sizzle");
    public static final RegistryObject<SoundEvent> ROASTER_PUT = register("block.roaster.put");
    public static final RegistryObject<SoundEvent> ROASTER_TAKE = register("block.roaster.take");
    public static final RegistryObject<SoundEvent> TANNING_PLACE = register("block.tanning_rack.place");
    public static final RegistryObject<SoundEvent> TANNING_BREAK = register("block.tanning_rack.break");
    public static final RegistryObject<SoundEvent> TANNING_PUT = register("block.tanning_rack.put");
    public static final RegistryObject<SoundEvent> TANNING_SHEAR = register("block.tanning_rack.shear");
    public static final RegistryObject<SoundEvent> TANNING_CUT = register("block.tanning_rack.cut");
    public static final RegistryObject<SoundEvent> TANNING_TAKE = register("block.tanning_rack.take");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(ButchersConstants.MODID, name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }

    protected static SoundType hookSounds() {
        return new ForgeSoundType(1.0f, 1.0f, () -> ModSounds.HOOK_BREAK.get(), () -> SoundEvents.EMPTY,
                () -> ModSounds.HOOK_PLACE.get(), () -> SoundEvents.EMPTY, () -> SoundEvents.EMPTY);
    }

    protected static SoundType woodSounds(Supplier<SoundEvent> breakSound, Supplier<SoundEvent> placeSound) {
        return new ForgeSoundType(1.0f, 1.0f, breakSound, () -> SoundEvents.WOOD_STEP,
                placeSound, () -> SoundEvents.WOOD_HIT, () -> SoundEvents.WOOD_FALL);
    }

    protected static SoundType carcassSounds() {
        return new ForgeSoundType(1.0f, 1.0f, ModSounds.CARCASS_BREAK, () -> SoundEvents.WOOL_STEP,
                ModSounds.CARCASS_PLACE, () -> SoundEvents.WOOL_HIT, () -> SoundEvents.WOOL_FALL);
    }

}
