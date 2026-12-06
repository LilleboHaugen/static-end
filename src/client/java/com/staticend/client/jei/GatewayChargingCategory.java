package com.staticend.client.jei;

import com.staticend.StaticEnd;
import com.staticend.client.scene.Scene;
import com.staticend.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;

final class GatewayChargingCategory extends SceneCategory<GatewayChargingRecipe> {
	static final IRecipeType<GatewayChargingRecipe> TYPE = IRecipeType.create(StaticEnd.MOD_ID, "gateway_charging", GatewayChargingRecipe.class);

	GatewayChargingCategory(IGuiHelper guiHelper) {
		super(TYPE, "gateway_charging", guiHelper.createDrawableItemLike(ModItems.CHARGED_STATIC_SHARD));
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, GatewayChargingRecipe recipe, IFocusGroup focuses) {
		builder.addSlot(RecipeIngredientRole.INPUT, 4, OUTPUT_Y + 4).add(recipe.input()).setStandardSlotBackground();
		builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X + 4, OUTPUT_Y + 4).add(recipe.output()).setOutputSlotBackground();
	}

	@Override
	Scene scene() {
		return GatewayScene.INSTANCE;
	}

	@Override
	float scale() {
		return 10.0F;
	}

	@Override
	float tilt() {
		return 20.0F;
	}

	@Override
	float spin(float seconds) {
		return -25.0F;  // fixed, so the shard's flight reads left to right
	}
}
