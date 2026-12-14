package com.firekatana.mixin;

import com.firekatana.FireShield;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
	private void firekatana$shield(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.level().isClientSide() || !FireShield.isActive(self)) return;
		cir.setReturnValue(cir.getReturnValueF() * FireShield.DAMAGE_MULTIPLIER);
		if (source.getEntity() instanceof LivingEntity attacker && attacker != self) {
			attacker.igniteForSeconds(5.0F);
		}
	}
}
