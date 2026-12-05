package com.endstatic.mixin;

import com.endstatic.registry.ModItems;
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
	/** A Static Shard thrown through an End Gateway comes out charged. */
	@Inject(method = "getPortalDestination", at = @At("RETURN"))
	private void endstatic$chargeShards(ServerLevel level, Entity entity, BlockPos portalEntryPos, CallbackInfoReturnable<TeleportTransition> cir) {
		TeleportTransition destination = cir.getReturnValue();
		if (destination == null || !(entity instanceof ItemEntity item) || !item.getItem().is(ModItems.STATIC_SHARD)) {
			return;
		}

		item.setItem(item.getItem().transmuteCopy(ModItems.CHARGED_STATIC_SHARD));

		Vec3 out = destination.position();
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, portalEntryPos.getX() + 0.5, portalEntryPos.getY() + 0.5, portalEntryPos.getZ() + 0.5, 30, 0.4, 0.4, 0.4, 0.2);
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, out.x, out.y + 0.5, out.z, 30, 0.4, 0.4, 0.4, 0.2);
		level.playSound(null, portalEntryPos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.4F);
		level.playSound(null, out.x, out.y, out.z, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.4F);
	}
}
