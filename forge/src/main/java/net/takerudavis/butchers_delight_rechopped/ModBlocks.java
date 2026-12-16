package net.takerudavis.butchers_delight_rechopped;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.takerudavis.butchers_delight_rechopped.block.*;
import net.takerudavis.butchers_delight_rechopped.block.head.*;
import net.takerudavis.butchers_delight_rechopped.block.entity.*;
import net.takerudavis.butchers_delight_rechopped.block.entity.head.*;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;
import net.takerudavis.butchers_delight_rechopped.block.carcass.*;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ButchersConstants.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ButchersConstants.MODID);

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        modEventBus.addListener((FMLCommonSetupEvent event) -> {
            CarcassBlockEntity.TYPE = CARCASS_BLOCK_ENTITY.get();
            RoasterBlockEntity.TYPE = ROASTER_BLOCK_ENTITY.get();
            TanningRackBlockEntity.TYPE = TANNING_RACK_BLOCK_ENTITY.get();
            SheepHeadBlockEntity.TYPE = SHEEP_HEAD.blockEntity().get();
            SheepSkullBlockEntity.TYPE = SHEEP_SKULL.blockEntity().get();
            CowHeadBlockEntity.TYPE = COW_HEAD.blockEntity().get();
            CowSkullBlockEntity.TYPE = COW_SKULL.blockEntity().get();
            PigHeadBlockEntity.TYPE = PIG_HEAD.blockEntity().get();
            GoatHeadBlockEntity.TYPE = GOAT_HEAD.blockEntity().get();
            GoatSkullBlockEntity.TYPE = GOAT_SKULL.blockEntity().get();
            LlamaHeadBlockEntity.TYPE = LLAMA_HEAD.blockEntity().get();
        });
    }

    public static final List<HeadRegistration<? extends AbstractHeadBlockEntity>> HEADS = new ArrayList<>();

    public static final RegistryObject<HookBlock> HOOK = BLOCKS.register(
            ButchersConstants.HOOK_ID,
            () -> new HookBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.hookSounds())
            )
    );

    public static final RegistryObject<RoasterBlock> ROASTER = BLOCKS.register(
            ButchersConstants.ROASTER_ID,
            () -> new RoasterBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.woodSounds(ModSounds.ROASTER_BREAK, ModSounds.ROASTER_PLACE))
                            .lightLevel(state -> state.getValue(ColorDictionary.LIGHT))
            )
    );

    public static final RegistryObject<BlockEntityType<RoasterBlockEntity>> ROASTER_BLOCK_ENTITY = BLOCK_ENTITIES.register(
            ButchersConstants.ROASTER_ID,
            () -> BlockEntityType.Builder.of(RoasterBlockEntity::new, ROASTER.get()).build(null)
    );

    public static final RegistryObject<TanningRackBlock> TANNING_RACK = BLOCKS.register(
            ButchersConstants.TANNING_RACK_ID,
            () -> new TanningRackBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.woodSounds(ModSounds.TANNING_BREAK, ModSounds.TANNING_PLACE))
                            .lightLevel(state -> state.getValue(ColorDictionary.LIGHT))
            )
    );

    public static final RegistryObject<BlockEntityType<TanningRackBlockEntity>> TANNING_RACK_BLOCK_ENTITY = BLOCK_ENTITIES.register(
            ButchersConstants.TANNING_RACK_ID,
            () -> BlockEntityType.Builder.of(TanningRackBlockEntity::new, TANNING_RACK.get()).build(null)
    );

    public static <T extends AbstractCarcassBlock> RegistryObject<T> registerCarcass(
            RegistryObject<T> carcassBlock,
            EntityType<? extends LivingEntity> entityType
    ) {
        CarcassDictionary.register(carcassBlock, entityType);
        return carcassBlock;
    }

    public static final RegistryObject<ChickenCarcassBlock> CHICKEN_CARCASS = registerCarcass(
            BLOCKS.register(ButchersConstants.CHICKEN_CARCASS_ID, () -> new ChickenCarcassBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.carcassSounds())
            )),
            EntityType.CHICKEN
    );

    public static final RegistryObject<RabbitCarcassBlock> RABBIT_CARCASS = registerCarcass(
            BLOCKS.register(ButchersConstants.RABBIT_CARCASS_ID, () -> new RabbitCarcassBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.carcassSounds())
            )),
            EntityType.RABBIT
    );

    public static final RegistryObject<SheepCarcassBlock> SHEEP_CARCASS = registerCarcass(
        BLOCKS.register(ButchersConstants.SHEEP_CARCASS_ID, () -> new SheepCarcassBlock(
                BlockBehaviour.Properties.of().noOcclusion()
                        .sound(ModSounds.carcassSounds())
                        .lightLevel(state -> state.getValue(ColorDictionary.LIGHT)))
        ), EntityType.SHEEP
    );

    public static final HeadRegistration<SheepHeadBlockEntity> SHEEP_HEAD = registerHead(
            ButchersConstants.SHEEP_HEAD_ID,
            ButchersConstants.SHEEP_WALL_HEAD_ID,
            SheepHeadBlock::new,
            SheepHeadBlock.Wall::new,
            SheepHeadBlockEntity::new,
            true
    );

    public static final HeadRegistration<SheepSkullBlockEntity> SHEEP_SKULL = registerHead(
            ButchersConstants.SHEEP_SKULL_ID,
            ButchersConstants.SHEEP_WALL_SKULL_ID,
            SheepSkullBlock::new,
            SheepSkullBlock.Wall::new,
            SheepSkullBlockEntity::new
    );

    public static final RegistryObject<CowCarcassBlock> COW_CARCASS = registerCarcass(
            BLOCKS.register(ButchersConstants.COW_CARCASS_ID, () -> new CowCarcassBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.carcassSounds())
            )),
            EntityType.COW
    );

    public static final HeadRegistration<CowHeadBlockEntity> COW_HEAD = registerHead(
            ButchersConstants.COW_HEAD_ID,
            ButchersConstants.COW_WALL_HEAD_ID,
            CowHeadBlock::new,
            CowHeadBlock.Wall::new,
            CowHeadBlockEntity::new
    );

    public static final HeadRegistration<CowSkullBlockEntity> COW_SKULL = registerHead(
            ButchersConstants.COW_SKULL_ID,
            ButchersConstants.COW_WALL_SKULL_ID,
            CowSkullBlock::new,
            CowSkullBlock.Wall::new,
            CowSkullBlockEntity::new
    );

    public static final RegistryObject<PigCarcassBlock> PIG_CARCASS = registerCarcass(
            BLOCKS.register(ButchersConstants.PIG_CARCASS_ID, () -> new PigCarcassBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.carcassSounds())
            )),
            EntityType.PIG
    );

    public static final HeadRegistration<PigHeadBlockEntity> PIG_HEAD = registerHead(
            ButchersConstants.PIG_HEAD_ID,
            ButchersConstants.PIG_WALL_HEAD_ID,
            PigHeadBlock::new,
            PigHeadBlock.Wall::new,
            PigHeadBlockEntity::new
    );

    public static final RegistryObject<GoatCarcassBlock> GOAT_CARCASS = registerCarcass(
            BLOCKS.register(ButchersConstants.GOAT_CARCASS_ID, () -> new GoatCarcassBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.carcassSounds())
                            .lightLevel(state -> state.getValue(ColorDictionary.LIGHT)))
            ), EntityType.GOAT
    );

    public static final HeadRegistration<GoatHeadBlockEntity> GOAT_HEAD = registerHead(
            ButchersConstants.GOAT_HEAD_ID,
            ButchersConstants.GOAT_WALL_HEAD_ID,
            GoatHeadBlock::new,
            GoatHeadBlock.Wall::new,
            GoatHeadBlockEntity::new,
            true
    );

    public static final HeadRegistration<GoatSkullBlockEntity> GOAT_SKULL = registerHead(
            ButchersConstants.GOAT_SKULL_ID,
            ButchersConstants.GOAT_WALL_SKULL_ID,
            GoatSkullBlock::new,
            GoatSkullBlock.Wall::new,
            GoatSkullBlockEntity::new
    );

    public static final RegistryObject<LlamaCarcassBlock> LLAMA_CARCASS = registerCarcass(
            BLOCKS.register(ButchersConstants.LLAMA_CARCASS_ID, () -> new LlamaCarcassBlock(
                    BlockBehaviour.Properties.of().noOcclusion()
                            .sound(ModSounds.carcassSounds())
                            .lightLevel(state -> state.getValue(ColorDictionary.LIGHT)))
            ), EntityType.LLAMA
    );

    static { registerCarcass(LLAMA_CARCASS, EntityType.TRADER_LLAMA); }

    public static final HeadRegistration<LlamaHeadBlockEntity> LLAMA_HEAD = registerHead(
            ButchersConstants.LLAMA_HEAD_ID,
            ButchersConstants.LLAMA_WALL_HEAD_ID,
            LlamaHeadBlock::new,
            LlamaHeadBlock.Wall::new,
            LlamaHeadBlockEntity::new,
            true
    );

    public static final RegistryObject<BlockEntityType<CarcassBlockEntity>> CARCASS_BLOCK_ENTITY = BLOCK_ENTITIES.register(
            ButchersConstants.CARCASS_BLOCK_ENTITY_ID,
            () -> BlockEntityType.Builder.of(
                    CarcassBlockEntity::new,
                    CarcassDictionary.getAll().stream().toArray(AbstractCarcassBlock[]::new)
            ).build(null)
    );

    public static BlockBehaviour.Properties headProperties() {
        return BlockBehaviour.Properties.of().strength(1.0f).noOcclusion()
                .instrument(NoteBlockInstrument.CUSTOM_HEAD);
    }

    public record HeadRegistration<E extends AbstractHeadBlockEntity>(
            RegistryObject<Block> standing,
            RegistryObject<Block> wall,
            RegistryObject<BlockEntityType<E>> blockEntity,
            BlockEntityType.BlockEntitySupplier<E> factory) {}


    public static <E extends AbstractHeadBlockEntity> HeadRegistration<E> registerHead(
            String id, String wallId,
            Function<BlockBehaviour.Properties, ? extends Block> standingFactory,
            Function<BlockBehaviour.Properties, ? extends Block> wallFactory,
            BlockEntityType.BlockEntitySupplier<E> beFactory
    ) {
        return registerHead(id, wallId, standingFactory, wallFactory, beFactory, false);
    }

    public static <E extends AbstractHeadBlockEntity> HeadRegistration<E> registerHead(
            String id, String wallId,
            Function<BlockBehaviour.Properties, ? extends Block> standingFactory,
            Function<BlockBehaviour.Properties, ? extends Block> wallFactory,
            BlockEntityType.BlockEntitySupplier<E> beFactory,
            boolean emmisive
    ) {
        Supplier<BlockBehaviour.Properties> props = () ->
               emmisive
                    ? headProperties().lightLevel(state -> state.getValue(ColorDictionary.LIGHT))
                    : headProperties();
        RegistryObject<Block> standing = BLOCKS.register(id, () -> standingFactory.apply(props.get()));
        RegistryObject<Block> wall = BLOCKS.register(wallId, () -> wallFactory.apply(props.get()));
        HeadRegistration<E> headRegistration = new HeadRegistration<>(
                standing,
                wall,
                BLOCK_ENTITIES.register(
                        id,
                        () -> BlockEntityType.Builder.of(beFactory, standing.get(), wall.get()).build(null)
                ),
                beFactory
        );
        HEADS.add(headRegistration);

        return headRegistration;
    }

}
