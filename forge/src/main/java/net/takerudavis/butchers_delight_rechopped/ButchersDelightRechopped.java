package net.takerudavis.butchers_delight_rechopped;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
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
import net.takerudavis.butchers_delight_rechopped.block.CarcassRegistry;
import net.takerudavis.butchers_delight_rechopped.block.ProcessingStage;
import net.takerudavis.butchers_delight_rechopped.block.carcass.RabbitCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.client.*;
import net.takerudavis.butchers_delight_rechopped.client.carcass.*;
import net.takerudavis.butchers_delight_rechopped.client.head.*;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.common.CommonSounds;
import net.takerudavis.butchers_delight_rechopped.common.compat.DyeDepotCompat;
import net.takerudavis.butchers_delight_rechopped.compat.DyenamicsCompat;
import net.takerudavis.butchers_delight_rechopped.item.carcass.CarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.carcass.SheepCarcassBlockItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractFurItem;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractHideItem;

@Mod(ButchersConstants.MODID)
public class ButchersDelightRechopped {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, ButchersConstants.MODID);

    // Creates a creative tab with the id "butchers_delight_rechopped:main_tab" for mod's items, that is placed after the combat tab
    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS
            .register("main_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.butchers_delight_rechopped"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> ModItems.CLEAVER.get().getDefaultInstance())
            .build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public ButchersDelightRechopped() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        ModBlocks.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ModItems.register(modEventBus);
        // Register the Deferred Register to the mod event bus so sound events get registered
        ModSounds.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ButchersDelightRechopped) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        MinecraftForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        CommonSounds.CLEAVER_CHOP   = ModSounds.CLEAVER_CHOP.get();
        CommonSounds.ROASTER_SINGE  = ModSounds.ROASTER_SINGE.get();
        CommonSounds.ROASTER_SIZZLE = ModSounds.ROASTER_SIZZLE.get();
        CommonSounds.TANNING_PLACE   = ModSounds.TANNING_PLACE.get();
        CommonSounds.TANNING_CUT   = ModSounds.TANNING_CUT.get();

        if (ModList.get().isLoaded("dyenamics")) {
            event.enqueueWork(DyenamicsCompat::init);
        }

        if (ModList.get().isLoaded("dye_depot")) {
            event.enqueueWork(DyeDepotCompat::init);
        }
    }

    // Add the mod's items to the mod's main tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == MAIN_TAB.getKey()) {
            event.accept(ModItems.CLEAVER);
            event.accept(ModBlocks.HOOK);
            event.accept(ModBlocks.ROASTER);
            event.accept(ModBlocks.TANNING_RACK);
            CarcassRegistry.getAll().forEach(b-> event.accept(b.getCreativeStack()));
            event.accept(ModItems.SHEEP_HEAD);
            event.accept(ModItems.COW_HEAD);
            event.accept(ModItems.COW_SKULL);
            event.accept(ModItems.PIG_HEAD);
            event.accept(ModItems.GOAT_HEAD);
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

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = ButchersConstants.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            TanningRackBlockEntityRenderer.MODEL_LOOKUP = id -> Minecraft.getInstance().getModelManager().getModel(id);

            event.enqueueWork(
                    () -> {
                        ItemProperties.register(
                                ModItems.RABBIT_CARCASS.get(),
                                new ResourceLocation(ButchersConstants.MODID, "variant"),
                                (stack, level, entity, seed) -> {
                                    CompoundTag bst = stack.getTagElement("BlockStateTag");
                                    if (bst != null &&  bst.getString(AbstractCarcassBlock.STAGE.getName()).equals(ProcessingStage.SKINNED.getSerializedName())) {
                                        return 6f;
                                    }
                                    return switch (CarcassBlockItem.getCarcassData(stack).getString(RabbitCarcassBlock.VARIANT_KEY)) {
                                        case "white" -> 1f;
                                        case "black" -> 2f;
                                        case "white_splotched" -> 3f;
                                        case "salt" -> 5f;
                                        case "gold" -> 4f;
                                        default -> 0f;
                                    };
                                }
                        );

                        ItemProperties.register(
                                ModItems.CHICKEN_CARCASS.get(),
                                new ResourceLocation(ButchersConstants.MODID, "variant"),
                                (stack, level, entity, seed) -> {
                                    CompoundTag bst = stack.getTagElement("BlockStateTag");
                                    if (bst != null &&  bst.getString(AbstractCarcassBlock.STAGE.getName()).equals(ProcessingStage.SHEARED.getSerializedName())) {
                                        return 1f;
                                    }
                                    return 0f;
                                }
                        );
                    }
            );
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

                        float[] rgb = fur.isRainbow(stack) ? SheepCarcassBlockItem.rainbowNow() :  fur.getRackTint(stack);
                        return Mth.color(rgb[0], rgb[1], rgb[2]);
                    },
                    ModItems.SHEEP_FUR.get(), ModItems.LLAMA_FUR.get()
            );
        }

    }
}
