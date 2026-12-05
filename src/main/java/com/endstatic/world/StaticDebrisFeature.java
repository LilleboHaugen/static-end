package com.endstatic.world;

import com.endstatic.registry.ModBlocks;
import com.endstatic.registry.ModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Places Static Debris on the very bottom of an island: the lowest solid block in the column,
 * with nothing but void below it. Works with any End terrain whose stone is in the
 * {@code endstatic:static_debris_replaceable} block tag.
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

		// Sometimes a few more pieces right next to it, staying inside this chunk.
		int extra = random.nextInt(3);
		for (int i = 0; i < extra; i++) {
			Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			BlockPos next = findUnderside(level, bottom.getX() + direction.getStepX(), bottom.getZ() + direction.getStepZ());
			if (next != null && (next.getX() >> 4) == (origin.getX() >> 4) && (next.getZ() >> 4) == (origin.getZ() >> 4)) {
				level.setBlock(next, ModBlocks.STATIC_DEBRIS.defaultBlockState(), Block.UPDATE_CLIENTS);
				bottom = next;
			}
		}

		return true;
	}

	/** The lowest solid block in this column, if it is replaceable island stone. */
	private static BlockPos findUnderside(WorldGenLevel level, int x, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getMinY(), z);
		int top = level.getMaxY();
		for (int y = level.getMinY(); y < top; y++) {
			pos.setY(y);
			if (!level.getBlockState(pos).isAir()) {
				return level.getBlockState(pos).is(ModTags.STATIC_DEBRIS_REPLACEABLE) && y > level.getMinY() ? pos.immutable() : null;
			}
		}
		return null;
	}
}
