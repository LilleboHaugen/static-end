package com.staticend.client.scene;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.util.Util;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/**
 * One scene to draw this frame, in a GUI rectangle. Drawn by {@link SceneRenderer} into its own
 * texture at full screen resolution, so blocks stay sharp at any GUI scale.
 *
 * @param scale GUI pixels per block
 * @param tilt  degrees the camera looks down (negative looks up from below)
 * @param spin  degrees the scene is turned around its vertical axis
 */
public record SceneRenderState(
	Scene scene,
	float seconds,
	float tilt,
	float spin,
	int x0,
	int y0,
	int x1,
	int y1,
	float scale,
	Matrix3x2fc pose,
	@Nullable ScreenRectangle scissorArea,
	@Nullable ScreenRectangle bounds
) implements PictureInPictureRenderState {
	/** Draws a scene in the rectangle (x, y, width, height), in the graphics' current coordinates. */
	public static void draw(GuiGraphicsExtractor graphics, Scene scene, int x, int y, int width, int height, float scale, float tilt, float spin) {
		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		ScreenRectangle scissor = graphics.scissorStack.peek();
		float seconds = Util.getMillis() / 1000.0F;
		graphics.guiRenderState.addPicturesInPictureState(new SceneRenderState(
			scene, seconds, tilt, spin, x, y, x + width, y + height, scale, pose, scissor,
			PictureInPictureRenderState.getBounds(x, y, x + width, y + height, pose, scissor)
		));
	}
}
