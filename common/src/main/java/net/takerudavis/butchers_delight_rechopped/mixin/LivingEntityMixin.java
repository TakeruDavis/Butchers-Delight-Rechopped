package net.takerudavis.butchers_delight_rechopped.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.takerudavis.butchers_delight_rechopped.block.CarcassRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "dropFromLootTable", at = @At("HEAD"), cancellable = true)
    private void butchers$skipLootForCarcass(DamageSource damageSource, boolean bl, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (CarcassRegistry.becomesCarcass(self, damageSource)) ci.cancel();
    }
}
