package com.staticend.mixin;

import com.staticend.ability.Fizzles;
import com.staticend.ability.Gear;
import com.staticend.registry.ModItems;
import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {
	@Unique
	private static final float GLITCH_CHANCE = 0.2F;

	/** Per target: did this projectile glitch through? Rolled once, the first time it could hit. */
	@Unique
	private Int2BooleanOpenHashMap staticend$glitched;

	/**
	 * Chestplate, Glitch Dodge: one projectile in five passes straight through you with a flicker
	 * of static. Shulker bullets would turn around and try again, so they fizzle out instead.
	 */
	@Inject(method = "canHitEntity", at = @At("HEAD"), cancellable = true)
	private void staticend$glitchDodge(Entity target, CallbackInfoReturnable<Boolean> cir) {
		Projectile self = (Projectile) (Object) this;
		if (!(self.level() instanceof ServerLevel level) || !(target instanceof LivingEntity living)
			|| !Gear.wears(living, EquipmentSlot.CHEST, ModItems.STATIC_CHESTPLATE)) {
			return;
		}
		if (this.staticend$glitched == null) {
			this.staticend$glitched = new Int2BooleanOpenHashMap();
		}
		boolean glitched;
		if (this.staticend$glitched.containsKey(target.getId())) {
			glitched = this.staticend$glitched.get(target.getId());
		} else {
			glitched = level.getRandom().nextFloat() < GLITCH_CHANCE;
			this.staticend$glitched.put(target.getId(), glitched);
			if (glitched) {
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.5), target.getZ(), 25, 0.3, 0.6, 0.3, 0.15);
				level.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY(0.5), target.getZ(), 15, 0.3, 0.6, 0.3, 0.05);
				level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 2.0F);
				if (self instanceof Fizzles bullet) {
					bullet.staticend$fizzle();  // not now: the game is in the middle of a search of entities
				}
			}
		}
		if (glitched) {
			cir.setReturnValue(false);
		}
	}
}
