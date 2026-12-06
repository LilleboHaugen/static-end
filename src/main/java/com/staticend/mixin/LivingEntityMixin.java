package com.staticend.mixin;

import com.staticend.ability.Gear;
import com.staticend.ability.GhostSignal;
import com.staticend.ability.StaticState;
import com.staticend.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	/** Blocks per tick down while holding shift under Levitation. */
	@Unique
	private static final double STEADY_DRIFT = -0.1;

	/**
	 * Boots, Steady Signal: hold shift while levitating to drift down slowly. Runs on both sides,
	 * since the client moves its own player.
	 */
	@Inject(method = "travel", at = @At("TAIL"))
	private void staticend$steadyDrift(Vec3 input, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof Player player && player.isShiftKeyDown() && player.hasEffect(MobEffects.LEVITATION)
			&& !player.getAbilities().flying && Gear.wears(player, EquipmentSlot.FEET, ModItems.STATIC_BOOTS)) {
			Vec3 motion = player.getDeltaMovement();
			player.setDeltaMovement(motion.x, STEADY_DRIFT, motion.z);
		}
	}

	/** Boots, Steady Signal: no fall damage from the drop after a levitation ends. */
	@Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
	private void staticend$steadyLanding(double fallDistance, float damageModifier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		StaticState state = StaticState.of(this);
		if (state.staticend$steadyLanding()) {
			state.staticend$setSteadyLanding(false);
			cir.setReturnValue(false);
		}
	}

	/** Full set, Ghost Signal: float out of the void instead of taking void damage. */
	@Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
	private void staticend$ghostSignal(CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayer player && GhostSignal.rescue(player)) {
			ci.cancel();
		}
	}
}
