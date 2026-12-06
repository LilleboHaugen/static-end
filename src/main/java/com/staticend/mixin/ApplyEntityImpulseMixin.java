package com.staticend.mixin;

import com.staticend.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ApplyEntityImpulse;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ApplyEntityImpulse.class)
public abstract class ApplyEntityImpulseMixin {
	@Unique
	private static final double LONG_WAVE = 1.5;

	/** Spear, Long Wave: the Lunge enchantment pushes half as far again. */
	@Redirect(
		method = "apply",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")
	)
	private void staticend$longWave(Entity target, Vec3 impulse, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position) {
		if (item.itemStack().is(ModItems.STATIC_SPEAR)) {
			impulse = impulse.scale(LONG_WAVE);
		}
		target.addDeltaMovement(impulse);
	}
}
