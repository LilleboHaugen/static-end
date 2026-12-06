package com.staticend.client.jei;

import com.staticend.client.scene.Scene;
import com.staticend.client.scene.SceneRenderState;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * A recipe category laid out as: inputs on the left, a 3D scene in the middle, the output on the
 * right, and a one-line hint underneath.
 */
abstract class SceneCategory<T> implements IRecipeCategory<T> {
	static final int WIDTH = 160;
	static final int HEIGHT = 74;
	static final int SCENE_X = 24;
	static final int SCENE_WIDTH = 112;
	static final int SCENE_HEIGHT = 62;
	static final int OUTPUT_X = 136;
	static final int OUTPUT_Y = 22;

	private final IRecipeType<T> type;
	private final Component title;
	private final Component hint;
	private final IDrawable icon;

	SceneCategory(IRecipeType<T> type, String key, IDrawable icon) {
		this.type = type;
		this.title = Component.translatable("jei.staticend." + key);
		this.hint = Component.translatable("jei.staticend." + key + ".hint");
		this.icon = icon;
	}

	/** The scene and how to look at it: GUI pixels per block, tilt and turn in degrees. */
	abstract Scene scene();

	abstract float scale();

	abstract float tilt();

	abstract float spin(float seconds);

	@Override
	public IRecipeType<T> getRecipeType() {
		return type;
	}

	@Override
	public Component getTitle() {
		return title;
	}

	@Override
	public int getWidth() {
		return WIDTH;
	}

	@Override
	public int getHeight() {
		return HEIGHT;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, T recipe, mezz.jei.api.recipe.IFocusGroup focuses) {
		builder.addText(hint, WIDTH, HEIGHT - SCENE_HEIGHT)
			.setPosition(0, SCENE_HEIGHT, WIDTH, HEIGHT - SCENE_HEIGHT, HorizontalAlignment.CENTER, VerticalAlignment.CENTER)
			.setColor(0xFF808080);
	}

	@Override
	public void draw(T recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		float seconds = net.minecraft.util.Util.getMillis() / 1000.0F;
		SceneRenderState.draw(graphics, scene(), SCENE_X, 0, SCENE_WIDTH, SCENE_HEIGHT, scale(), tilt(), spin(seconds));
	}
}
