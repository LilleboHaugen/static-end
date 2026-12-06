package com.staticend.client.jei;

import com.staticend.StaticEnd;
import com.staticend.registry.ModItems;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** JEI support: only loaded by JEI, through the jei_mod_plugin entrypoint. */
public class StaticEndJeiPlugin implements IModPlugin {
	@Override
	public Identifier getPluginUid() {
		return StaticEnd.id("jei");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
		registration.addRecipeCategories(new StaticDebrisCategory(guiHelper), new GatewayChargingCategory(guiHelper));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		registration.addRecipes(StaticDebrisCategory.TYPE, List.of(new StaticDebrisRecipe(
			new ItemStack(ModItems.STATIC_DEBRIS),
			List.of(new ItemStack(Items.NETHERITE_PICKAXE), new ItemStack(ModItems.STATIC_PICKAXE)),
			new ItemStack(ModItems.STATIC_SHARD)
		)));
		registration.addRecipes(GatewayChargingCategory.TYPE, List.of(new GatewayChargingRecipe(
			new ItemStack(ModItems.STATIC_SHARD),
			new ItemStack(ModItems.CHARGED_STATIC_SHARD)
		)));
	}
}
