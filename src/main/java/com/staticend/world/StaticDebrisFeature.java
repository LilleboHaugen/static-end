package com.staticend.world;

import com.staticend.registry.ModBlocks;
import com.staticend.registry.ModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Places Static Debris on the very bottom of an island: the lowest full block in the column, with
 * nothing but void below it. Works with any End terrain: it replaces whatever natural stone the
 * island is made of (a full block mined with a pickaxe, with no block entity), unless that block
 * is in the {@code staticend:static_debris_cannot_replace} block tag.
 */
public record StaticDebrisFeature() implements Feature {
	public static final MapCodec<StaticDebrisFeature> CODEC = MapCodec.unit(StaticDebrisFeature::new);

	@Override
	public MapCodec<StaticDebrisFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		BlockPos bottom = findUnderside(level, origin.getX(), origin.getZ());
		if (bottom == null) {
			return false;
		}

		level.setBlock(bottom, ModBlocks.STATIC_DEBRIS.defaultBlockState(), Block.UPDATE_CLIENTS);

		// Sometimes one more piece right next to it, staying inside this chunk.
		if (random.nextBoolean()) {
			Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			BlockPos next = findUnderside(level, bottom.getX() + direction.getStepX(), bottom.getZ() + direction.getStepZ());
			if (next != null && (next.getX() >> 4) == (origin.getX() >> 4) && (next.getZ() >> 4) == (origin.getZ() >> 4)) {
				level.setBlock(next, ModBlocks.STATIC_DEBRIS.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}

		return true;
	}

	/**
	 * The lowest full block in this column, if it is island stone. Hanging plants and other
	 * non-full blocks below an island are skipped, so they don't hide its underside.
	 */
	private static BlockPos findUnderside(WorldGenLevel level, int x, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getMinY(), z);
		int top = level.getMaxY();
		for (int y = level.getMinY() + 1; y < top; y++) {
			pos.setY(y);
			BlockState state = level.getBlockState(pos);
			if (state.isAir() || !state.isCollisionShapeFullBlock(level, pos)) {
				continue;
			}
			return isIslandStone(state) ? pos.immutable() : null;
		}
		return null;
	}

	private static boolean isIslandStone(BlockState state) {
		return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
			&& !state.hasBlockEntity()
			&& !state.is(ModTags.STATIC_DEBRIS_CANNOT_REPLACE);
	}
}
