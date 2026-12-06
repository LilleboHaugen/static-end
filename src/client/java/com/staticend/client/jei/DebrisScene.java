package com.staticend.client.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import com.staticend.client.scene.Scene;
import com.staticend.client.scene.SceneDrawing;
import com.staticend.registry.ModBlocks;
import com.staticend.registry.ModItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A small End island seen from below, with Static Debris on the bottom of its columns, and a
 * shard floating under it.
 */
final class DebrisScene implements Scene {
	static final DebrisScene INSTANCE = new DebrisScene();

	private static final int RADIUS = 2;
	private final ItemStack shard = new ItemStack(ModItems.STATIC_SHARD);

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, float seconds) {
		BlockState endStone = Blocks.END_STONE.defaultBlockState();
		BlockState debris = ModBlocks.STATIC_DEBRIS.defaultBlockState();
		for (int x = -RADIUS; x <= RADIUS; x++) {
			for (int z = -RADIUS; z <= RADIUS; z++) {
				if (Math.abs(x) == RADIUS && Math.abs(z) == RADIUS) {
					continue;  // round off the corners
				}
				int bottom = -Math.max(0, 3 - Math.abs(x) - Math.abs(z));  // deepest in the middle
				boolean hasDebris = (x == 0 && z == 0) || (x == 1 && z == 0);
				for (int y = bottom; y <= 0; y++) {
					BlockState state = hasDebris && y == bottom ? debris : endStone;
					SceneDrawing.block(poseStack, collector, state, x - 0.5F, y + 1.0F, z - 0.5F);
				}
			}
		}
		// The drop, bobbing in the void under the debris.
		float bob = 0.1F * Mth.sin(seconds * 2.0F);
		SceneDrawing.item(poseStack, collector, shard, 0.0F, -2.7F + bob, 0.0F, seconds * 60.0F, 1.2F);
	}

	private DebrisScene() {
	}
}
