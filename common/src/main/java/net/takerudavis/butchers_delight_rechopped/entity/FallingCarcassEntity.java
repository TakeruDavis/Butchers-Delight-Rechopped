package net.takerudavis.butchers_delight_rechopped.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.block.entity.CarcassBlockEntity;

public class FallingCarcassEntity extends FallingBlockEntity {

    public static EntityType<FallingCarcassEntity> TYPE;

    private static final EntityDataAccessor<CompoundTag> CARCASS_DATA =
            SynchedEntityData.defineId(FallingCarcassEntity.class, EntityDataSerializers.COMPOUND_TAG);

    private CarcassBlockEntity renderCarcass;

    public FallingCarcassEntity(EntityType<? extends FallingCarcassEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CARCASS_DATA, new CompoundTag());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (blockData != null) entityData.set(CARCASS_DATA, blockData);
    }

    public static void drop(ServerLevel level, BlockPos pos, BlockState state, CompoundTag data) {
        CompoundTag tag = new CompoundTag();
        tag.put("BlockState", NbtUtils.writeBlockState(state));
        tag.put("TileEntityData", data);

        FallingCarcassEntity entity = new FallingCarcassEntity(TYPE, level);
        entity.readAdditionalSaveData(tag);
        entity.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        entity.setStartPos(pos);

        level.removeBlock(pos, false);
        level.addFreshEntity(entity);
    }

    public CarcassBlockEntity getRenderCarcass() {
        if (renderCarcass == null) {
            renderCarcass = new CarcassBlockEntity(blockPosition(), getBlockState());
            renderCarcass.setLevel(level());
            renderCarcass.load(entityData.get(CARCASS_DATA));
        }
        return renderCarcass;
    }

    @Override
    public ItemEntity spawnAtLocation(ItemLike item) {
        BlockState state = getBlockState();
        ItemStack stack = state.getBlock().getCloneItemStack(level(), blockPosition(), state);
        if (blockData != null) stack.addTagElement("BlockEntityTag", blockData.copy());
        return spawnAtLocation(stack);
    }

    @Override
    public void tick() {
        super.tick();
        // Vanilla sends the landed block before its data, which shows a default carcass for a frame
        if (isRemoved() && level() instanceof ServerLevel server
                && server.getBlockEntity(blockPosition()) instanceof CarcassBlockEntity be) {
            server.getServer().getPlayerList().broadcast(null, getX(), getY(), getZ(), 64,
                    server.dimension(), be.getUpdatePacket());
        }
    }

}
