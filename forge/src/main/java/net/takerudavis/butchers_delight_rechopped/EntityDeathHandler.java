package net.takerudavis.butchers_delight_rechopped;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import net.takerudavis.butchers_delight_rechopped.block.ProcessingStage;
import net.takerudavis.butchers_delight_rechopped.common.ButchersConstants;

@Mod.EventBusSubscriber(modid = ButchersConstants.MODID)
public class EntityDeathHandler {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();

        if (!CarcassDictionary.becomesCarcass(entity, event.getSource())) return;

        AbstractCarcassBlock abstractCarcassBlock = CarcassDictionary.getForEntity(entity.getType());

        if (abstractCarcassBlock == null) return;

        ItemStack carcassStack = new ItemStack(abstractCarcassBlock.asItem());

        CompoundTag carcassData = abstractCarcassBlock.createCarcassData(entity);
        CompoundTag blockStateTag = carcassStack.getOrCreateTagElement("BlockStateTag");
        ProcessingStage stage = abstractCarcassBlock.getInitialStage(entity);

        if (carcassData != null) {
            CompoundTag blockEntityTag = new CompoundTag();
            blockEntityTag.put("CarcassData", carcassData);
            BlockItem.setBlockEntityData(
                    carcassStack,
                    ModBlocks.CARCASS_BLOCK_ENTITY.get(),
                    blockEntityTag
            );

            if (carcassData.contains(AbstractCarcassBlock.INITIAL_STAGE_KEY)) {
                stage = ProcessingStage.valueOf(carcassData.getString(AbstractCarcassBlock.INITIAL_STAGE_KEY));
                carcassData.remove(AbstractCarcassBlock.INITIAL_STAGE_KEY);
            }
        }

        blockStateTag.putString(AbstractCarcassBlock.STAGE.getName(), stage.getSerializedName());

        ItemEntity itemEntity = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), carcassStack);
        event.getDrops().add(itemEntity);
    }

}
