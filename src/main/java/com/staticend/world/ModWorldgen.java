package com.staticend.world;

import com.staticend.StaticEnd;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModWorldgen {
	public static final ResourceKey<PlacedFeature> STATIC_DEBRIS = ResourceKey.create(Registries.PLACED_FEATURE, StaticEnd.id("static_debris"));

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, StaticEnd.id("static_debris"), StaticDebrisFeature.CODEC);

		// Every End biome, including ones added by other mods, main island included. Progression is
		// gated by the gateway (only there after the dragon) and the netherite pickaxe, not by place.
		BiomeModifications.addFeature(
			BiomeSelectors.foundInTheEnd().or(BiomeSelectors.tag(BiomeTags.IS_END)),
			GenerationStep.Decoration.UNDERGROUND_ORES,
			STATIC_DEBRIS
		);
	}

	private ModWorldgen() {
	}
}
