package com.endstatic.world;

import com.endstatic.EndStatic;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModWorldgen {
	public static final ResourceKey<PlacedFeature> STATIC_DEBRIS = ResourceKey.create(Registries.PLACED_FEATURE, EndStatic.id("static_debris"));

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, EndStatic.id("static_debris"), StaticDebrisFeature.CODEC);

		// Every End biome except the main island, including End biomes added by other mods.
		BiomeModifications.addFeature(
			BiomeSelectors.foundInTheEnd().and(BiomeSelectors.excludeByKey(Biomes.THE_END)),
			GenerationStep.Decoration.UNDERGROUND_ORES,
			STATIC_DEBRIS
		);
	}

	private ModWorldgen() {
	}
}
