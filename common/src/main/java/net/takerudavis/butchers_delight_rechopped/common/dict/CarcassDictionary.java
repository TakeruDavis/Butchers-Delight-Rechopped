package net.takerudavis.butchers_delight_rechopped.common.dict;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.item.CleaverItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class CarcassDictionary {

    private static final List<Supplier<? extends AbstractCarcassBlock>> blocks = new ArrayList<>();
    private static final Map<EntityType<? extends LivingEntity>, Supplier<? extends AbstractCarcassBlock>> byEntity = new HashMap<>();

    public static void register(Supplier<? extends AbstractCarcassBlock> block, EntityType<? extends LivingEntity> entityType) {
        if (!blocks.contains(block)) blocks.add(block);
        byEntity.put(entityType, block);
    }

    public static List<AbstractCarcassBlock> getAll() {
        return blocks.stream().<AbstractCarcassBlock>map(Supplier::get).toList();
    }

    @Nullable
    public static AbstractCarcassBlock getForEntity(EntityType<?> entityType) {
        Supplier<? extends AbstractCarcassBlock> s = byEntity.get(entityType);
        return s != null ? s.get() : null;
    }

    public static boolean becomesCarcass(LivingEntity entity, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker)) {
            return false; // Only proceed if killed by a living entity
        }

        ItemStack weapon = attacker.getMainHandItem();
        if (!(weapon.getItem() instanceof CleaverItem)) {
            return false; // Only proceed if killed with a cleaver
        }

        if (getForEntity(entity.getType()) == null) return false;

        return !(entity instanceof AgeableMob mob) || !mob.isBaby();
    }

}
