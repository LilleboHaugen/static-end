package com.staticend.registry;

import com.staticend.StaticEnd;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {
	public static final CreativeModeTab TAB = Registry.register(
		BuiltInRegistries.CREATIVE_MODE_TAB,
		StaticEnd.id("end_static"),
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.staticend"))
			.icon(() -> new ItemStack(ModItems.STATIC_INGOT))
			.displayItems((params, output) -> {
				for (Item item : ModItems.ALL) {
					output.accept(item);
				}
			})
			.build()
	);

	public static void init() {
	}

	private ModCreativeTab() {
	}
}
