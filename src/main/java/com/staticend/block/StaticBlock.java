package com.staticend.block;

import com.staticend.item.EndBound;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block of Static and Dead Block of Static. Like coral blocks out of water, a live block placed
 * outside the End dies after a few seconds. A dead block placed in the End comes back to life.
 */
public class StaticBlock extends Block {
	private final boolean dead;
	private final Supplier<Block> other;

	public StaticBlock(Properties properties, boolean dead, Supplier<Block> other) {
		super(properties);
		this.dead = dead;
		this.other = other;
	}

	private boolean shouldTurn(Level level) {
		return EndBound.isEnd(level) == this.dead;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!level.isClientSide() && this.shouldTurn(level)) {
			level.scheduleTick(pos, this, 60 + level.getRandom().nextInt(40));
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (this.shouldTurn(level)) {
			level.setBlock(pos, this.other.get().defaultBlockState(), Block.UPDATE_CLIENTS);
		}
	}
}
