package net.takerudavis.butchers_delight_rechopped.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.takerudavis.butchers_delight_rechopped.common.dict.CarcassDictionary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected abstract void dropFromLootTable(DamageSource damageSource, boolean bl);

    @Redirect(method = "dropAllDeathLoot", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/LivingEntity;dropFromLootTable(Lnet/minecraft/world/damagesource/DamageSource;Z)V"))
    private void butchers$skipLootForCarcass(LivingEntity self, DamageSource damageSource, boolean bl) {
        if (CarcassDictionary.becomesCarcass(self, damageSource)) return;
        this.dropFromLootTable(damageSource, bl);
    }
}
