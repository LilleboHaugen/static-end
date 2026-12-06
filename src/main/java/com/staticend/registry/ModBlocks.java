package com.staticend.registry;

import com.staticend.StaticEnd;
import com.staticend.block.PlaceholderBlock;
import com.staticend.block.StaticBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	/** Found on the void-facing underside of outer End islands. Needs a netherite pickaxe. */
	public static final Block STATIC_DEBRIS = register(
		"static_debris",
		Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(30.0F, 1200.0F).sound(SoundType.ANCIENT_DEBRIS)
	);

	public static final Block STATIC_BLOCK = register(
		"static_block",
		p -> new StaticBlock(p, false, () -> ModBlocks.DEAD_STATIC_BLOCK),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(50.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK)
	);

	public static final Block DEAD_STATIC_BLOCK = register(
		"dead_static_block",
		p -> new StaticBlock(p, true, () -> ModBlocks.STATIC_BLOCK),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().strength(50.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK)
	);

	/** The Static Shovel's temporary block (Placeholder). No item, no drops, gone in ten seconds. */
	public static final Block STATIC_PLACEHOLDER = register(
		"static_placeholder",
		PlaceholderBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.instabreak()
			.noLootTable()
			.sound(SoundType.AMETHYST)
			.lightLevel(state -> 4)
			.noOcclusion()
			.isSuffocating((state, level, pos) -> false)
			.isViewBlocking((state, level, pos, box) -> false)
			.pushReaction(PushReaction.POPPED)
			.isValidSpawn((state, level, pos, type) -> false)
	);

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, StaticEnd.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
	}

	private ModBlocks() {
	}
}
