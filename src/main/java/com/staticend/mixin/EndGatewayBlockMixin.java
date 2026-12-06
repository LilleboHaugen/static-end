package com.staticend.mixin;

import com.staticend.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndGatewayBlock.class)
public abstract class EndGatewayBlockMixin {
	/**
	 * A Static Shard thrown into an End Gateway travels like any other item, and is charged on the
	 * way: it comes out at the exit gateway as a Charged Static Shard. Players follow it with an
	 * ender pearl to pick it up.
	 */
	@Inject(method = "getPortalDestination", at = @At("RETURN"))
	private void staticend$chargeShards(ServerLevel level, Entity entity, BlockPos portalEntryPos, CallbackInfoReturnable<TeleportTransition> cir) {
		TeleportTransition transition = cir.getReturnValue();
		if (transition == null || !(entity instanceof ItemEntity item) || !item.getItem().is(ModItems.STATIC_SHARD)) {
			return;
		}
		item.setItem(item.getItem().transmuteCopy(ModItems.CHARGED_STATIC_SHARD));

		// Sparks where it went in, and where it comes out.
		Vec3 entry = Vec3.atCenterOf(portalEntryPos);
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entry.x, entry.y, entry.z, 40, 0.4, 0.4, 0.4, 0.25);
		level.playSound(null, portalEntryPos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.4F);
		Vec3 exit = transition.position();
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, exit.x, exit.y + 0.5, exit.z, 40, 0.4, 0.4, 0.4, 0.25);
		level.playSound(null, BlockPos.containing(exit), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.4F);
	}
}
