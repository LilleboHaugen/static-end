package com.endstatic.item;

import com.endstatic.mixin.ItemEntityAccessor;
import com.endstatic.registry.ModComponents;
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
	public static final String FLOATING = "endstatic_void_floating";
	public static final String ARRIVED = "endstatic_void_arrived";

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

	/** Called at the start of every server tick for floating items. */
	public static void tick(ItemEntity item) {
		if (!item.entityTags().contains(FLOATING)) {
			return;
		}

		if (item.entityTags().contains(ARRIVED)) {
			item.setDeltaMovement(Vec3.ZERO);
			return;
		}

		double target = hoverY(item.level());
		boolean hitCeiling = item.verticalCollision && !item.verticalCollisionBelow && item.getY() > item.level().getMinY() - 64;
		if (item.getY() >= target || hitCeiling) {
			item.addTag(ARRIVED);
			item.setDeltaMovement(Vec3.ZERO);
			((ItemEntityAccessor) item).endstatic$setAge(0);
		} else {
			item.setDeltaMovement(0.0, Math.min(RISE_SPEED, target - item.getY()), 0.0);
		}
	}

	private VoidFloat() {
	}
}
