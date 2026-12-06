package com.staticend.client.scene;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** Draws {@link SceneRenderState}s. Registered with Fabric's picture-in-picture registry. */
public class SceneRenderer extends PictureInPictureRenderer<SceneRenderState> {
	@Override
	public Class<SceneRenderState> getRenderStateClass() {
		return SceneRenderState.class;
	}

	@Override
	protected void renderToTexture(SceneRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
		// Same orientation vanilla uses for items in GUIs: y up, facing the viewer. Then the camera
		// angle, in the same order as a block item's GUI transform (tilt, then turn).
		poseStack.scale(1.0F, -1.0F, -1.0F);
		poseStack.rotateDegrees(Axis.XP, state.tilt());
		poseStack.rotateDegrees(Axis.YP, state.spin());
		state.scene().submit(poseStack, collector, state.seconds());
	}

	@Override
	protected float getTranslateY(int height, int guiScale) {
		return height / 2.0F;  // scene origin in the middle of the rectangle
	}

	@Override
	protected String getTextureLabel() {
		return "staticend scene";
	}
}
