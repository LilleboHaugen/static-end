package com.staticend.ability;

import com.staticend.registry.ModItems;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Registers the gear abilities that hang off Fabric events. The rest are mixins. */
public final class Abilities {
	/** Jammed: ticks an enderman or shulker cannot teleport after a Static Sword hit. */
	public static final int JAM_TICKS = 100;
	/** Lag: ticks of Speed I after a hit while wearing Static Leggings. */
	private static final int LAG_TICKS = 40;
	/** Chorus Cutter: most blocks taken in one go, so a huge farm cannot stall the server. */
	private static final int CHORUS_LIMIT = 512;

	public static void init() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(Abilities::jam);
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> lag(entity, taken, blocked));
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> chorusCutter(level, player, pos, state));
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> fastForward(player, level, hit.getBlockPos()));
		UseBlockCallback.EVENT.register(Placeholder::useOnBlock);
		UseItemCallback.EVENT.register(Placeholder::use);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				steadySignalTick(player);
				GhostSignal.tick(player);
			}
		});
	}

	/** Sword, Jammed. Runs before the hit lands, so the hit itself cannot be dodged by teleporting. */
	private static boolean jam(LivingEntity target, net.minecraft.world.damagesource.DamageSource source, float amount) {
		if ((target instanceof Enderman || target instanceof Shulker)
			&& source.getDirectEntity() instanceof LivingEntity attacker
			&& source.getEntity() == attacker
			&& Gear.holds(attacker, ModItems.STATIC_SWORD)) {
			StaticState.of(target).staticend$setJammedUntil(target.level().getGameTime() + JAM_TICKS);
			if (target.level() instanceof ServerLevel level) {
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 15, 0.3, 0.5, 0.3, 0.1);
			}
		}
		return true;
	}

	/** Leggings, Lag. */
	private static void lag(LivingEntity entity, float taken, boolean blocked) {
		if (!blocked && taken > 0.0F && Gear.wears(entity, EquipmentSlot.LEGS, ModItems.STATIC_LEGGINGS)) {
			entity.addEffect(new MobEffectInstance(MobEffects.SPEED, LAG_TICKS, 0, true, true));
		}
	}

	/** Axe, Chorus Cutter: the whole plant comes down at once. */
	private static void chorusCutter(Level level, Player player, BlockPos origin, BlockState state) {
		if (level.isClientSide() || !isChorus(state) || !Gear.holds(player, ModItems.STATIC_AXE)) {
			return;
		}
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);
		int taken = 0;
		while (!queue.isEmpty() && taken < CHORUS_LIMIT) {
			BlockPos pos = queue.poll();
			for (Direction direction : Direction.values()) {
				BlockPos next = pos.relative(direction);
				if (seen.add(next) && isChorus(level.getBlockState(next))) {
					queue.add(next);
					level.destroyBlock(next, true, player);
					taken++;
				}
			}
		}
	}

	private static boolean isChorus(BlockState state) {
		return state.is(Blocks.CHORUS_PLANT) || state.is(Blocks.CHORUS_FLOWER);
	}

	/** Hoe, Fast Forward: a chorus flower grows one step, like bone meal. */
	private static InteractionResult fastForward(Player player, Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!state.is(Blocks.CHORUS_FLOWER) || state.getValue(ChorusFlowerBlock.AGE) >= ChorusFlowerBlock.DEAD_AGE
			|| !Gear.holds(player, ModItems.STATIC_HOE) || player.isSpectator()) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			state.randomTick(serverLevel, pos, serverLevel.getRandom());
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.4, 0.4, 0.4, 0.0);
			serverLevel.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.3F);
			player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
		}
		return InteractionResult.SUCCESS;
	}

	/** Boots, Steady Signal: remembers a levitation so the fall after it does no damage. */
	private static void steadySignalTick(ServerPlayer player) {
		StaticState state = StaticState.of(player);
		if (player.hasEffect(MobEffects.LEVITATION)) {
			if (Gear.wears(player, EquipmentSlot.FEET, ModItems.STATIC_BOOTS)) {
				state.staticend$setSteadyLanding(true);
			}
		} else if (player.onGround() || player.isInWater()) {
			state.staticend$setSteadyLanding(false);
		}
	}

	private Abilities() {
	}
}
