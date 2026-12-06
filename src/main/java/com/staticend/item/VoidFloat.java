package com.staticend.item;

import com.staticend.mixin.ItemEntityAccessor;
import com.staticend.registry.ModComponents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Void-safe items: when one falls out of the bottom of the world it is not destroyed.
 * It drifts straight back up in the same column with normal block collision, and stops either
 * at the hover height or under whatever is above it (such as an island). It glows the whole time,
 * and its despawn timer restarts when it stops.
 */
public final class VoidFloat {
	public static final String FLOATING = "staticend_void_floating";
	public static final String ARRIVED = "staticend_void_arrived";

	/** Blocks per tick. Slow enough that collision is always exact. */
	private static final double RISE_SPEED = 0.3;
	/** Hover height in the End: about the level of the islands. */
	private static final int END_HOVER_Y = 50;

	public static boolean isVoidSafe(ItemEntity item) {
		return item.getItem().has(ModComponents.VOID_FLOATING);
	}

	public static double hoverY(Level level) {
		return level.dimension() == Level.END ? END_HOVER_Y : level.getSeaLevel();
	}

	/** Called every tick while the item is below the world. */
	public static void start(ItemEntity item) {
		if (item.entityTags().contains(FLOATING)) {
			return;
		}
		item.addTag(FLOATING);
		item.setNoGravity(true);
		item.setGlowingTag(true);
		item.setDeltaMovement(0.0, RISE_SPEED, 0.0);
	}

	/**
	 * Called at the start of every tick, on the server and the client. Items only send their position
	 * every 20 ticks, so the client must move a floating item exactly like the server does, or it
	 * drifts and snaps back. The client can't see entity tags, so it goes by "void-safe and no
	 * gravity", which only a floating item is.
	 */
	public static void tick(ItemEntity item) {
		if (!isVoidSafe(item) || !item.isNoGravity()) {
			return;
		}

		// Rise until the hover height; a block above (such as an island) stops it by normal collision.
		double target = hoverY(item.level());
		item.setDeltaMovement(0.0, Math.max(0.0, Math.min(RISE_SPEED, target - item.getY())), 0.0);

		if (item.level().isClientSide() || item.entityTags().contains(ARRIVED)) {
			return;
		}
		boolean hitCeiling = item.verticalCollision && !item.verticalCollisionBelow && item.getY() > item.level().getMinY() - 64;
		if (item.getY() >= target || hitCeiling) {
			item.addTag(ARRIVED);
			((ItemEntityAccessor) item).staticend$setAge(0);
		}
	}

	private VoidFloat() {
	}
}
