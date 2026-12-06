package com.staticend.client.ability;

import com.staticend.ability.Gear;
import com.staticend.registry.ModBlocks;
import com.staticend.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * Helmet, Antenna: a faint radio crackle when Static Debris is near, faster and louder the closer
 * it is. Only you hear it.
 */
public final class Antenna {
	private static final int RANGE = 10;
	private static final int SCAN_EVERY = 10;  // ticks between searches

	private static double nearest = -1.0;  // distance to the closest debris, or -1 for none
	private static int untilCrackle;

	public static void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		ClientLevel level = minecraft.level;
		if (player == null || level == null || minecraft.isPaused() || !Gear.wears(player, EquipmentSlot.HEAD, ModItems.STATIC_HELMET)) {
			nearest = -1.0;
			return;
		}
		if (player.tickCount % SCAN_EVERY == 0) {
			nearest = scan(level, player.blockPosition());
		}
		if (nearest < 0.0 || --untilCrackle > 0) {
			return;
		}
		double closeness = 1.0 - Math.min(nearest, RANGE) / RANGE;  // 0 at the edge, 1 on top of it
		untilCrackle = 3 + (int) Math.round((1.0 - closeness) * 27.0);
		float volume = 0.15F + 0.55F * (float) closeness;
		float pitch = 1.5F + level.getRandom().nextFloat() * 0.5F;
		level.playLocalSound(player.getX(), player.getEyeY(), player.getZ(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.PLAYERS, volume, pitch, false);
	}

	private static double scan(ClientLevel level, BlockPos centre) {
		double best = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-RANGE, -RANGE, -RANGE), centre.offset(RANGE, RANGE, RANGE))) {
			if (level.getBlockState(pos).is(ModBlocks.STATIC_DEBRIS)) {
				best = Math.min(best, pos.distSqr(centre));
			}
		}
		double distance = Math.sqrt(best);
		return distance <= RANGE ? distance : -1.0;
	}

	private Antenna() {
	}
}
