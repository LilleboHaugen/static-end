package com.endstatic;

import com.endstatic.registry.ModBlocks;
import com.endstatic.registry.ModComponents;
import com.endstatic.registry.ModCreativeTab;
import com.endstatic.registry.ModItems;
import com.endstatic.world.ModLoot;
import com.endstatic.world.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EndStatic implements ModInitializer {
	public static final String MOD_ID = "endstatic";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModComponents.init();
		ModBlocks.init();
		ModItems.init();
		ModCreativeTab.init();
		ModWorldgen.init();
		ModLoot.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
