package com.staticend.ability;

import com.staticend.registry.ModBlocks;
import com.staticend.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Shovel, Placeholder: right-click the air and a flickering block of static appears two blocks
 * in front of you, for about ten seconds. Look down to build a bridge under your feet. Right-click
 * a placeholder to build another onto it, like placing a block; other blocks work as usual.
 */
public final class Placeholder {
	private static final double REACH = 2.0;

	public static InteractionResult use(Player player, Level level, InteractionHand hand) {
		if (!canUse(player, hand)) {
			return InteractionResult.PASS;
		}

		// Only into the air: if a block is in reach, the shovel works on that block as usual.
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		BlockHitResult hit = level.clip(new ClipContext(
			eye, eye.add(look.scale(player.blockInteractionRange())), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player
		));
		if (hit.getType() != HitResult.Type.MISS) {
			return InteractionResult.PASS;
		}

		return place(player, level, BlockPos.containing(eye.add(look.scale(REACH))));
	}

	/** Right-click a placeholder: a new one goes on the clicked face. */
	public static InteractionResult useOnBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (!canUse(player, hand) || !level.getBlockState(hit.getBlockPos()).is(ModBlocks.STATIC_PLACEHOLDER)) {
			return InteractionResult.PASS;
		}
		place(player, level, hit.getBlockPos().relative(hit.getDirection()));
		return InteractionResult.SUCCESS;  // even if blocked: a shovel does nothing else to a placeholder
	}

	private static boolean canUse(Player player, InteractionHand hand) {
		return hand == InteractionHand.MAIN_HAND && Gear.holds(player, ModItems.STATIC_SHOVEL) && !player.isSpectator();
	}

	private static InteractionResult place(Player player, Level level, BlockPos pos) {
		BlockState placeholder = ModBlocks.STATIC_PLACEHOLDER.defaultBlockState();
		if (!level.isInWorldBounds(pos) || !level.getBlockState(pos).canBeReplaced()
			|| !level.isUnobstructed(placeholder, pos, CollisionContext.empty())) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			level.setBlockAndUpdate(pos, placeholder);
			level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.BLOCKS, 0.8F, 1.8F);
			player.getMainHandItem().hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
		}
		return InteractionResult.SUCCESS;
	}

	private Placeholder() {
	}
}
