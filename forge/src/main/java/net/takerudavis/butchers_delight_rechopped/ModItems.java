package net.takerudavis.butchers_delight_rechopped;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.AbstractHeadBlockEntity;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.client.carcass.CarcassItemRenderer;
import net.takerudavis.butchers_delight_rechopped.item.*;
import net.takerudavis.butchers_delight_rechopped.item.carcass.*;
import net.takerudavis.butchers_delight_rechopped.item.hide.*;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ButchersConstants.MODID);

    public static final RegistryObject<CleaverItem> CLEAVER = ITEMS.register(
                    ButchersConstants.CLEAVER_ID,
                    () -> new CleaverItem(Tiers.IRON, new Item.Properties())
    );

    public static final RegistryObject<BlockItem> HOOK = ITEMS.register(ButchersConstants.HOOK_ID, () -> new BlockItem(ModBlocks.HOOK.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> ROASTER = ITEMS.register(ButchersConstants.ROASTER_ID, () -> new RoasterBlockItem(ModBlocks.ROASTER.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> TANNING_RACK = ITEMS.register(ButchersConstants.TANNING_RACK_ID, () -> new BlockItem(ModBlocks.TANNING_RACK.get(), new Item.Properties()));

    public static final RegistryObject<LeatherScrap> LEATHER_SCRAP = ITEMS.register(ButchersConstants.LEATHER_SCRAP_ID, () -> new LeatherScrap(new Item.Properties()));

    public static final RegistryObject<CarcassBlockItem> CHICKEN_CARCASS = ITEMS.register(ButchersConstants.CHICKEN_CARCASS_ID, () -> new CarcassBlockItem(ModBlocks.CHICKEN_CARCASS.get(), new Item.Properties()) {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(newCarcassExtensions());
        }
    });

    public static final RegistryObject<CarcassBlockItem> RABBIT_CARCASS = ITEMS.register(ButchersConstants.RABBIT_CARCASS_ID, () -> new RabbitCarcassBlockItem(ModBlocks.RABBIT_CARCASS.get(), new Item.Properties()) {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(newCarcassExtensions());
        }
    });



    public static final RegistryObject<SheepCarcassBlockItem> SHEEP_CARCASS = ITEMS.register(ButchersConstants.SHEEP_CARCASS_ID, () -> new SheepCarcassBlockItem(ModBlocks.SHEEP_CARCASS.get(), new Item.Properties()) {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(newCarcassExtensions());
        }
    });

    public static final RegistryObject<StandingAndWallBlockItem> SHEEP_HEAD = registerHeadItem(
            ButchersConstants.SHEEP_HEAD_ID, ModBlocks.SHEEP_HEAD
    );

    public static final RegistryObject<StandingAndWallBlockItem> SHEEP_SKULL = registerHeadItem(
            ButchersConstants.SHEEP_SKULL_ID, ModBlocks.SHEEP_SKULL
    );

    public static final RegistryObject<SheepHide> SHEEP_HIDE = ITEMS.register(ButchersConstants.SHEEP_HIDE_ID, () -> new SheepHide(new Item.Properties()));

    public static final RegistryObject<SheepFur> SHEEP_FUR = ITEMS.register(ButchersConstants.SHEEP_FUR_ID, () -> new SheepFur(new Item.Properties(), SHEEP_HIDE));



    public static final RegistryObject<CarcassBlockItem> COW_CARCASS = ITEMS.register(ButchersConstants.COW_CARCASS_ID, () -> new CarcassBlockItem(ModBlocks.COW_CARCASS.get(), new Item.Properties()) {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(newCarcassExtensions());
        }
    });

    public static final RegistryObject<StandingAndWallBlockItem> COW_HEAD = registerHeadItem(
            ButchersConstants.COW_HEAD_ID, ModBlocks.COW_HEAD
    );

    public static final RegistryObject<StandingAndWallBlockItem> COW_SKULL = registerHeadItem(
            ButchersConstants.COW_SKULL_ID, ModBlocks.COW_SKULL
    );

    public static final RegistryObject<CowHide> COW_HIDE = ITEMS.register(ButchersConstants.COW_HIDE_ID, () -> new CowHide(new Item.Properties()));



    public static final RegistryObject<CarcassBlockItem> PIG_CARCASS = ITEMS.register(ButchersConstants.PIG_CARCASS_ID, () -> new CarcassBlockItem(ModBlocks.PIG_CARCASS.get(), new Item.Properties()) {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(newCarcassExtensions());
        }
    });

    public static final RegistryObject<StandingAndWallBlockItem> PIG_HEAD = registerHeadItem(
            ButchersConstants.PIG_HEAD_ID, ModBlocks.PIG_HEAD
    );

    public static final RegistryObject<PigHide> PIG_HIDE = ITEMS.register(ButchersConstants.PIG_HIDE_ID, () -> new PigHide(new Item.Properties()));



    public static final RegistryObject<CarcassBlockItem> GOAT_CARCASS = ITEMS.register(ButchersConstants.GOAT_CARCASS_ID, () -> new GoatCarcassBlockItem(ModBlocks.GOAT_CARCASS.get(), new Item.Properties()) {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(newCarcassExtensions());
        }
    });

    public static final RegistryObject<StandingAndWallBlockItem> GOAT_HEAD = registerHeadItem(
            ButchersConstants.GOAT_HEAD_ID, ModBlocks.GOAT_HEAD
    );

    public static final RegistryObject<StandingAndWallBlockItem> GOAT_SKULL = registerHeadItem(
            ButchersConstants.GOAT_SKULL_ID, ModBlocks.GOAT_SKULL
    );

    public static final RegistryObject<GoatHide> GOAT_HIDE = ITEMS.register(ButchersConstants.GOAT_HIDE_ID, () -> new GoatHide(new Item.Properties()));

    public static final RegistryObject<GoatFur> GOAT_FUR = ITEMS.register(ButchersConstants.GOAT_FUR_ID, () -> new GoatFur(new Item.Properties(), GOAT_HIDE));



    public static final RegistryObject<CarcassBlockItem> LLAMA_CARCASS = ITEMS.register(ButchersConstants.LLAMA_CARCASS_ID, () -> new LlamaCarcassBlockItem(ModBlocks.LLAMA_CARCASS.get(), new Item.Properties()) {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(newCarcassExtensions());
        }
    });

    public static final RegistryObject<StandingAndWallBlockItem> LLAMA_HEAD = registerHeadItem(
            ButchersConstants.LLAMA_HEAD_ID, ModBlocks.LLAMA_HEAD
    );

    public static final RegistryObject<LlamaHide> LLAMA_HIDE = ITEMS.register(ButchersConstants.LLAMA_HIDE_ID, () -> new LlamaHide(new Item.Properties()));

    public static final RegistryObject<LlamaFur> LLAMA_FUR = ITEMS.register(ButchersConstants.LLAMA_FUR_ID, () -> new LlamaFur(new Item.Properties(), LLAMA_HIDE));



    public static <E extends AbstractHeadBlockEntity> RegistryObject<StandingAndWallBlockItem> registerHeadItem(String id, ModBlocks.HeadRegistration<E> head) {
        return ITEMS.register(
                id, () -> new StandingAndWallBlockItem(
                        head.standing().get(), head.wall().get(),
                        new Item.Properties(), Direction.DOWN) {

                    private String headId;

                    private CompoundTag defaultData;

                    @Override
                    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
                        if (level.isClientSide() || stack.hasTag()) return;
                        if (defaultData == null)
                            defaultData = head.factory().create(BlockPos.ZERO, head.standing().get().defaultBlockState())
                                    .saveWithoutMetadata();
                        if (!defaultData.isEmpty()) stack.addTagElement("BlockEntityTag", defaultData.copy());
                    }

                    @Override
                    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                                List<Component> tooltip, TooltipFlag flag) {
                        super.appendHoverText(stack, level, tooltip, flag);

                        if (headId == null)
                            headId = head.factory().create(BlockPos.ZERO, head.standing().get().defaultBlockState()).getHeadId();

                        CompoundTag bet = BlockItem.getBlockEntityData(stack);
                        if (bet == null) bet = new CompoundTag();

                        if (getBlock() instanceof ItemTooltipProvider itemTooltipProvider) {
                            itemTooltipProvider.appendWoolTooltip(bet, tooltip);
                            itemTooltipProvider.appendVariantTooltip(bet, tooltip);
                            itemTooltipProvider.appendHornTooltip(bet, tooltip);
                            CarcassBlockItem.nameEffectTooltip(bet, tooltip);
                        }

                        AbstractCarcassBlock.appendAddonTooltips(headId, bet.getList(AbstractCarcassBlock.ADDONS_KEY, Tag.TAG_COMPOUND), tooltip);
                    }

                    @Override
                    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
                        consumer.accept(new IClientItemExtensions() {
                            private BlockEntityWithoutLevelRenderer renderer;
                            @Override
                            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                                if (renderer == null) {
                                    Minecraft mc = Minecraft.getInstance();
                                    renderer = new BlockEntityWithoutLevelRenderer(
                                            mc.getBlockEntityRenderDispatcher(), mc.getEntityModels()) {
                                        private final SkullBlockEntity be = head.factory().create(
                                                BlockPos.ZERO, head.standing().get().defaultBlockState());
                                        @Override
                                        public void renderByItem(ItemStack stack, ItemDisplayContext ctx,
                                                                 PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
                                            pose.translate(0.5, 0, 0.5);
                                            pose.mulPose(Axis.YP.rotationDegrees(180));
                                            pose.translate(-0.5, 0, -0.5);
                                            CompoundTag bet = BlockItem.getBlockEntityData(stack);
                                            be.load(bet != null ? bet : new CompoundTag());
                                            if (be instanceof AbstractHeadBlockEntity hbe) hbe.setWorn(ctx == ItemDisplayContext.HEAD);
                                            mc.getBlockEntityRenderDispatcher().renderItem(be, pose, buffer, light, overlay);
                                        }
                                    };
                                }
                                return renderer;
                            }
                        });
                    }
                });
    }

    private static IClientItemExtensions newCarcassExtensions() {
        return new IClientItemExtensions() {
            private CarcassItemRenderer renderer;
            @Override
            public CarcassItemRenderer getCustomRenderer() {
                if (renderer == null) renderer = new CarcassItemRenderer();
                return renderer;
            }
        };
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

}
