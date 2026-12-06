package com.staticend.registry;

import com.staticend.StaticEnd;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;

public final class ModComponents {
	/**
	 * Items with this component float back up out of the void instead of being destroyed.
	 * Any mod or datapack can add or remove it on any item.
	 */
	public static final DataComponentType<Unit> VOID_FLOATING = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		StaticEnd.id("void_floating"),
		DataComponentType.<Unit>builder().persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC).build()
	);

	public static void init() {
	}

	private ModComponents() {
	}
}
