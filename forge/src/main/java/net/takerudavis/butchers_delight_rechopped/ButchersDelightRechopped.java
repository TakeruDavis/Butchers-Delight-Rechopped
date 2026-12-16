package net.takerudavis.butchers_delight_rechopped;

import net.takerudavis.butchers_delight_rechopped.client.effect.DinnerboneEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.client.effect.JebEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.client.effect.NameEffectRenderer;
import net.takerudavis.butchers_delight_rechopped.common.KeepDataSmeltingRecipe;
import net.takerudavis.butchers_delight_rechopped.common.dict.NameEffectDictionary;
import net.takerudavis.butchers_delight_rechopped.compat.ColourfulGoatsCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.*;
import net.takerudavis.butchers_delight_rechopped.client.carcass.*;
import net.takerudavis.butchers_delight_rechopped.client.head.*;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.CommonSounds;
import net.takerudavis.butchers_delight_rechopped.common.ReplaceIfPresentFunction;
import net.takerudavis.butchers_delight_rechopped.common.compat.DyeDepotCompat;
import net.takerudavis.butchers_delight_rechopped.common.compat.MoreMobVariantsCompat;
import net.takerudavis.butchers_delight_rechopped.compat.ColourfulLlamasCompat;
import net.takerudavis.butchers_delight_rechopped.compat.CreateCompat;
import net.takerudavis.butchers_delight_rechopped.compat.DyenamicsCompat;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractFurItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractHideItem;

import java.util.HashMap;
import java.util.Map;

@Mod(ButchersConstants.MODID)
public class ButchersDelightRechopped {

    private static final Map<ResourceLocation, Boolean> resourceCache = new HashMap<>();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, ButchersConstants.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS
            .register("main_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.butchers_delight_rechopped"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> ModItems.CLEAVER.get().getDefaultInstance())
            .build());

    public ButchersDelightRechopped() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::commonSetup);

        ModBlocks.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModSounds.register(modEventBus);
        ModLootFunctions.register(modEventBus);
        ReplaceIfPresentFunction.TYPE = ModLootFunctions.REPLACE_IF_PRESENT;
        ModRecipes.register(modEventBus);
        KeepDataSmeltingRecipe.SERIALIZER = ModRecipes.KEEP_DATA_SMELTING;
        CREATIVE_MODE_TABS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::addCreative);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        CommonSounds.CLEAVER_CHOP   = ModSounds.CLEAVER_CHOP.get();
        CommonSounds.CARCASS_PLACE = ModSounds.CARCASS_PLACE.get();
        CommonSounds.CARCASS_BREAK = ModSounds.CARCASS_BREAK.get();
        CommonSounds.CARCASS_TAKE = ModSounds.CARCASS_TAKE.get();
        CommonSounds.CARCASS_SHEAR = ModSounds.CARCASS_SHEAR.get();
        CommonSounds.CARCASS_THUD = ModSounds.CARCASS_THUD.get();
        CommonSounds.CARCASS_SQUELCH = ModSounds.CARCASS_SQUELCH.get();
        CommonSounds.HOOK_PLACE   = ModSounds.HOOK_PLACE.get();
        CommonSounds.HOOK_BREAK   = ModSounds.HOOK_BREAK.get();
        CommonSounds.HOOK_PUT   = ModSounds.HOOK_PUT.get();
        CommonSounds.HOOK_TAKE   = ModSounds.HOOK_TAKE.get();
        CommonSounds.ROASTER_PLACE  = ModSounds.ROASTER_PLACE.get();
        CommonSounds.ROASTER_BREAK  = ModSounds.ROASTER_BREAK.get();
        CommonSounds.ROASTER_SINGE  = ModSounds.ROASTER_SINGE.get();
        CommonSounds.ROASTER_SIZZLE = ModSounds.ROASTER_SIZZLE.get();
        CommonSounds.ROASTER_PUT = ModSounds.ROASTER_PUT.get();
        CommonSounds.ROASTER_TAKE = ModSounds.ROASTER_TAKE.get();
        CommonSounds.TANNING_PLACE = ModSounds.TANNING_PLACE.get();
        CommonSounds.TANNING_BREAK = ModSounds.TANNING_BREAK.get();
        CommonSounds.TANNING_SHEAR = ModSounds.TANNING_SHEAR.get();
        CommonSounds.TANNING_PUT = ModSounds.TANNING_PUT.get();
        CommonSounds.TANNING_CUT = ModSounds.TANNING_CUT.get();
        CommonSounds.TANNING_TAKE   = ModSounds.TANNING_TAKE.get();

        if (ModList.get().isLoaded("dyenamics")) {
            event.enqueueWork(DyenamicsCompat::init);
        }

        if (ModList.get().isLoaded("dye_depot")) {
            event.enqueueWork(DyeDepotCompat::init);
        }

        if (ModList.get().isLoaded("moremobvariants")) {
            event.enqueueWork(MoreMobVariantsCompat::init);
        }

        if (ModList.get().isLoaded("colourfulllamas")) {
            event.enqueueWork(ColourfulLlamasCompat::init);
        }

        if (ModList.get().isLoaded("colourfulgoats")) {
            event.enqueueWork(ColourfulGoatsCompat::init);
        }

        if (ModList.get().isLoaded("create")) {
            event.enqueueWork(CreateCompat::init);
        }

    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == MAIN_TAB.getKey()) {
            event.accept(ModItems.CLEAVER);
            event.accept(ModBlocks.HOOK);
            event.accept(ModBlocks.ROASTER);
            event.accept(ModBlocks.TANNING_RACK);
            CarcassDictionary.getAll().forEach(b-> event.accept(b.getCreativeStack()));
            event.accept(ModItems.SHEEP_HEAD);
            event.accept(ModItems.SHEEP_SKULL);
            event.accept(ModItems.COW_HEAD);
            event.accept(ModItems.COW_SKULL);
            event.accept(ModItems.PIG_HEAD);
            event.accept(ModItems.GOAT_HEAD);
            event.accept(ModItems.GOAT_SKULL);
            event.accept(ModItems.LLAMA_HEAD);
            event.accept(ModItems.LEATHER_SCRAP);
            event.accept(ModItems.SHEEP_FUR);
            event.accept(ModItems.SHEEP_HIDE);
            event.accept(ModItems.COW_HIDE);
            event.accept(ModItems.PIG_HIDE);
            event.accept(ModItems.GOAT_FUR);
            event.accept(ModItems.GOAT_HIDE);
            event.accept(ModItems.LLAMA_FUR);
            event.accept(ModItems.LLAMA_HIDE);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
    }

    @Mod.EventBusSubscriber(modid = ButchersConstants.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            TanningRackBlockEntityRenderer.MODEL_LOOKUP = id -> Minecraft.getInstance().getModelManager().getModel(id);
            AbstractCarcassBlock.TEXTURE_EXISTS = rl -> resourceCache.computeIfAbsent(rl, r -> Minecraft.getInstance().getResourceManager().getResource(r).isPresent());
            event.enqueueWork(() -> {
                NameEffectRenderer.register(NameEffectDictionary.JEB, new JebEffectRenderer());
                NameEffectRenderer.register(NameEffectDictionary.DINNERBONE, new DinnerboneEffectRenderer());
            });
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(
                    ModBlocks.CARCASS_BLOCK_ENTITY.get(),
                    CarcassBlockEntityRenderer::new
            );
            event.registerBlockEntityRenderer(
                    ModBlocks.ROASTER_BLOCK_ENTITY.get(),
                    RoasterBlockEntityRenderer::new
            );
            event.registerEntityRenderer(
                    ModEntities.FALLING_CARCASS.get(),
                    FallingCarcassRenderer::new
            );

            event.registerBlockEntityRenderer(
                    ModBlocks.TANNING_RACK_BLOCK_ENTITY.get(),
                    TanningRackBlockEntityRenderer::new
            );

            for (ModBlocks.HeadRegistration<? extends AbstractHeadBlockEntity> head : ModBlocks.HEADS) {
                event.registerBlockEntityRenderer(
                        head.blockEntity().get(),
                        HeadBlockEntityRenderer::new
                );
            }
        }

        @SubscribeEvent
        public static void registerModels(ModelEvent.RegisterAdditional event) {
            for (Item item : ForgeRegistries.ITEMS.getValues()) {
                if (item instanceof AbstractHideItem hide) {
                    event.register(hide.getRackModel());
                }
            }
        }

        @SubscribeEvent
        public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
            event.register(
                    (stack, tintIndex) -> {
                        if (tintIndex != 0 || !(stack.getItem() instanceof AbstractFurItem<?> fur)) return -1;

                        float[] rgb = NameEffectRenderer.get(fur.getNameEffect(stack)).tintIcon(fur.getRackTint(stack));
                        return Mth.color(rgb[0], rgb[1], rgb[2]);
                    },
                    ModItems.SHEEP_FUR.get(), ModItems.LLAMA_FUR.get(), ModItems.GOAT_FUR.get()
            );
        }

    }
}
