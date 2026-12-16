package net.takerudavis.butchers_delight_rechopped.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.takerudavis.butchers_delight_rechopped.common.dict.ColorDictionary;
import net.takerudavis.butchers_delight_rechopped.item.hide.AbstractFurItem;
import org.jetbrains.annotations.Nullable;

public class TanningRackBlockEntity extends BlockEntity implements Clearable {

    public static BlockEntityType<TanningRackBlockEntity> TYPE;

    private ItemStack hide = ItemStack.EMPTY;

    public TanningRackBlockEntity(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
    }

    public ItemStack getHide() {
        return hide;
    }

    public void setHide(ItemStack stack) {
        hide = stack.copyWithCount(1);
        setChanged();

        if (level == null || level.isClientSide()) return;
        BlockState current = level.getBlockState(worldPosition);
        if (!current.is(getBlockState().getBlock())) return;
        int lum = hide.getItem() instanceof AbstractFurItem<?> fur ? fur.getRackLuminosity(stack) : 0;
        if (current.getValue(ColorDictionary.LIGHT) != lum) {
            level.setBlock(worldPosition, current.setValue(ColorDictionary.LIGHT, lum), Block.UPDATE_ALL);
        }
    }

    @Override
    public void clearContent() {
        removeHide();
    }

    public ItemStack removeHide() {
        ItemStack removed = hide;
        setHide(ItemStack.EMPTY);
        return removed;
    }

    public boolean hasHide() {
        return !hide.isEmpty();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Hide", hide.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        hide = tag.contains("Hide") ? ItemStack.of(tag.getCompound("Hide")) : ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

}
