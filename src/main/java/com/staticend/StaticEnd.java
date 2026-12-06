package com.staticend;

import com.staticend.ability.Abilities;
import com.staticend.registry.ModBlocks;
import com.staticend.registry.ModComponents;
import com.staticend.registry.ModCreativeTab;
import com.staticend.registry.ModItems;
import com.staticend.world.ModLoot;
import com.staticend.world.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StaticEnd implements ModInitializer {
	public static final String MOD_ID = "staticend";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModComponents.init();
		ModBlocks.init();
		ModItems.init();
		ModCreativeTab.init();
		ModWorldgen.init();
		ModLoot.init();
		Abilities.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
