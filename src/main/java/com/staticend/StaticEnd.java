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
		if (Boolean.getBoolean("staticend.audit")) {
			// Dev check (gradlew runAudit): apply every mixin now so a bad target fails loudly, then quit.
			org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
			LOGGER.info("Static End mixin audit passed");
			System.exit(0);
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
