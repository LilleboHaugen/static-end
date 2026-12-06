package com.staticend.client.scene;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

/**
 * A small 3D scene drawn into a GUI, like a diorama in a recipe viewer. One unit is one block,
 * with y up and the scene's centre at the origin. The camera angle is set by whoever draws it.
 */
@FunctionalInterface
public interface Scene {
	/** @param seconds time since the game started, for animation */
	void submit(PoseStack poseStack, SubmitNodeCollector collector, float seconds);
}
