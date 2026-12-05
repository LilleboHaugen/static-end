package com.endstatic.item;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Static only stays alive in the End. Outside it, live items turn into their Dead versions,
 * the way coral dies out of water. Unlike coral, Dead items come back to life in the End.
 */
public final class EndBound {
	private static final Map<Item, Item> TO_DEAD = new HashMap<>();
	private static final Map<Item, Item> TO_ALIVE = new HashMap<>();

	public static void dies(Item alive, Item dead) {
		TO_DEAD.put(alive, dead);
	}

	public static void revives(Item dead, Item alive) {
		TO_ALIVE.put(dead, alive);
	}

	public static boolean isEnd(Level level) {
		return level.dimension() == Level.END;
	}

	/** The item this stack should become in this level, or null if it is already right. */
	public static @Nullable Item target(ItemStack stack, Level level) {
		return (isEnd(level) ? TO_ALIVE : TO_DEAD).get(stack.getItem());
	}

	/** Swaps a stack held by an entity (player inventory or equipment) for its alive or dead version. */
	public static void tickHeld(ItemStack stack, Level level, Entity owner, @Nullable EquipmentSlot slot) {
		Item target = target(stack, level);
		if (target == null) {
			return;
		}

		ItemStack converted = stack.transmuteCopy(target);
		if (owner instanceof Player player) {
			Inventory inventory = player.getInventory();
			for (int i = 0; i < inventory.getContainerSize(); i++) {
				if (inventory.getItem(i) == stack) {
					inventory.setItem(i, converted);
					return;
				}
			}
		}

		if (slot != null && owner instanceof LivingEntity living && living.getItemBySlot(slot) == stack) {
			living.setItemSlot(slot, converted);
		}
	}

	private EndBound() {
	}
}
