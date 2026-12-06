package com.staticend.ability;

import com.staticend.item.VoidFloat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Full set, Ghost Signal: the void cannot kill you. Like a Static item, you float back up to the
 * level of the islands (sea level outside the End), or until you bump into the bottom of one. Each rescue costs every armor
 * piece a tenth of its durability (Unbreaking helps, as usual).
 *
 * <p>Player movement is decided by the client, so the rise is done with a hidden Levitation
 * effect the client already knows how to simulate. At the top it switches on and off, so you bob
 * like a floating item. The rescue ends when you stand on something, glide or fly.
 */
public final class GhostSignal {
	private static final int FAST_RISE = 5;   // Levitation VI: 0.3 blocks a tick, the speed items rise at
	private static final int SLOW_RISE = 0;   // Levitation I: for the last few blocks, and under islands
	private static final int SLOW_DOWN_BELOW = 4;  // blocks under the hover height where it slows down

	/** Called instead of void damage. Returns true if the player is (now) being rescued. */
	public static boolean rescue(ServerPlayer player) {
		StaticState state = StaticState.of(player);
		if (state.staticend$ghostRescue()) {
			return true;
		}
		if (player.isSpectator() || !Gear.wearsFullSet(player)) {
			return false;
		}
		for (EquipmentSlot slot : Gear.ARMOR) {
			ItemStack stack = player.getItemBySlot(slot);
			stack.hurtAndBreak(Math.max(1, stack.getMaxDamage() / 10), player, slot);
		}
		state.staticend$setGhostRescue(true);

		// Stop the fall at once, or a long drop carries you far below the world before rising.
		Vec3 motion = player.getDeltaMovement();
		player.setDeltaMovement(motion.x * 0.2, 0.0, motion.z * 0.2);
		player.connection.send(new ClientboundSetEntityMotionPacket(player));
		player.resetFallDistance();

		ServerLevel level = player.level();
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.0F, 1.6F);
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY(1.0), player.getZ(), 40, 0.4, 0.8, 0.4, 0.2);
		return true;
	}

	public static void tick(ServerPlayer player) {
		StaticState state = StaticState.of(player);
		if (!state.staticend$ghostRescue()) {
			return;
		}
		if (!player.isAlive() || player.isSpectator() || !Gear.wearsFullSet(player)
			|| player.onGround() || player.isFallFlying() || player.getAbilities().flying || player.isInWater()) {
			state.staticend$setGhostRescue(false);
			stopLevitation(player);
			return;
		}

		boolean underIsland = !player.level().noCollision(player, player.getBoundingBox().move(0.0, 0.5, 0.0));
		double below = VoidFloat.hoverY(player.level()) - player.getY();
		if (underIsland || (below > 0.0 && below <= SLOW_DOWN_BELOW)) {
			levitate(player, SLOW_RISE);
		} else if (below > 0.0) {
			levitate(player, FAST_RISE);
		} else {
			stopLevitation(player);  // above the hover height: drop back a little
		}
		player.resetFallDistance();
		if (player.tickCount % 4 == 0) {
			player.level().sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY(0.3), player.getZ(), 1, 0.3, 0.3, 0.3, 0.02);
		}
	}

	private static void levitate(ServerPlayer player, int amplifier) {
		MobEffectInstance current = player.getEffect(MobEffects.LEVITATION);
		if (current != null && current.getAmplifier() == amplifier && current.getDuration() > 5) {
			return;
		}
		if (current != null && current.isVisible()) {
			return;  // a real Levitation (shulker bullet, potion) takes over
		}
		player.removeEffect(MobEffects.LEVITATION);
		player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20, amplifier, true, false, false));
	}

	/** Removes the Levitation this ability added, and only that one. */
	private static void stopLevitation(ServerPlayer player) {
		MobEffectInstance current = player.getEffect(MobEffects.LEVITATION);
		if (current != null && !current.isVisible()) {
			player.removeEffect(MobEffects.LEVITATION);
		}
	}

	private GhostSignal() {
	}
}
