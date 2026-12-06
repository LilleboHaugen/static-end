package com.staticend.client.jei;

import com.staticend.StaticEnd;
import com.staticend.client.scene.Scene;
import com.staticend.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;

final class StaticDebrisCategory extends SceneCategory<StaticDebrisRecipe> {
	static final IRecipeType<StaticDebrisRecipe> TYPE = IRecipeType.create(StaticEnd.MOD_ID, "static_debris", StaticDebrisRecipe.class);

	StaticDebrisCategory(IGuiHelper guiHelper) {
		super(TYPE, "static_debris", guiHelper.createDrawableItemLike(ModItems.STATIC_DEBRIS));
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, StaticDebrisRecipe recipe, IFocusGroup focuses) {
		builder.addSlot(RecipeIngredientRole.INPUT, 4, 14).add(recipe.debris()).setStandardSlotBackground();
		builder.addSlot(RecipeIngredientRole.INPUT, 4, 36).addItemStacks(recipe.tools()).setStandardSlotBackground();
		builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X + 4, OUTPUT_Y + 4).add(recipe.drop()).setOutputSlotBackground();
	}

	@Override
	Scene scene() {
		return DebrisScene.INSTANCE;
	}

	@Override
	float scale() {
		return 9.0F;
	}

	@Override
	float tilt() {
		return -25.0F;  // from below, where the debris is
	}

	@Override
	float spin(float seconds) {
		return seconds * 20.0F;  // slowly turning
	}
}
