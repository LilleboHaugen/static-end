package com.staticend.world;

import com.staticend.registry.ModItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

public final class ModLoot {
	/** Chance that a chest in the End holds a Static Upgrade template: the same as a netherite one in a bastion chest. */
	private static final float TEMPLATE_CHANCE = 0.10F;

	public static void init() {
		// Adds the template to every chest loot table, from any mod, but it only rolls when the chest is in the End.
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			if (!key.identifier().getPath().contains("chest")) {
				return;
			}

			builder.withPool(
				LootPool.lootPool()
					.add(LootItem.lootTableItem(ModItems.STATIC_UPGRADE_SMITHING_TEMPLATE))
					.when(LocationCheck.checkLocation(LocationPredicate.Builder.inDimension(Level.END)))
					.when(LootItemRandomChanceCondition.randomChance(TEMPLATE_CHANCE))
			);
		});
	}

	private ModLoot() {
	}
}
