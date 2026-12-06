package com.staticend.client.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import com.staticend.client.scene.Scene;
import com.staticend.client.scene.SceneDrawing;
import com.staticend.registry.ModItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An End Gateway as it generates (bedrock above and below), with a Static Shard flying in from the
 * left, the beam flashing, and a Charged Static Shard coming out on the right.
 */
final class GatewayScene implements Scene {
	static final GatewayScene INSTANCE = new GatewayScene();

	private static final float CYCLE = 4.0F;
	private static final float FLY_IN_END = 1.6F;
	private static final float FLASH_END = 2.3F;
	private static final float FLY_OUT_END = 3.6F;
	private static final float SIDE = 2.6F;

	private final ItemStack shard = new ItemStack(ModItems.STATIC_SHARD);
	private final ItemStack charged = new ItemStack(ModItems.CHARGED_STATIC_SHARD);

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, float seconds) {
		BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
		// Vanilla's gateway shape: a bedrock plus above and below the gateway, capped by one more.
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					boolean centre = dx == 0 && dz == 0;
					boolean cross = dx == 0 || dz == 0;
					if (dy == 0 || (Math.abs(dy) == 2 ? !centre : !cross)) {
						continue;
					}
					SceneDrawing.block(poseStack, collector, bedrock, dx - 0.5F, dy - 0.5F, dz - 0.5F);
				}
			}
		}
		SceneDrawing.gateway(poseStack, collector, -0.5F, -0.5F, -0.5F);

		float t = seconds % CYCLE;
		float itemSpin = seconds * 90.0F;
		if (t < FLY_IN_END) {
			float p = t / FLY_IN_END;
			float x = Mth.lerp(p, -SIDE, -0.2F);
			float y = 0.35F * Mth.sin(p * Mth.PI);  // a small throwing arc
			SceneDrawing.item(poseStack, collector, shard, x, y, 0.0F, itemSpin, 1.2F);
		} else if (t < FLASH_END) {
			SceneDrawing.gatewayBeam(poseStack, collector, -0.5F, 0.0F, -0.5F, 3, seconds);
		} else if (t < FLY_OUT_END) {
			float p = (t - FLASH_END) / (FLY_OUT_END - FLASH_END);
			float eased = 1.0F - (1.0F - p) * (1.0F - p);  // shoots out, then slows down
			SceneDrawing.item(poseStack, collector, charged, Mth.lerp(eased, 0.2F, SIDE), 0.0F, 0.0F, itemSpin, 1.2F);
		}
	}

	private GatewayScene() {
	}
}
