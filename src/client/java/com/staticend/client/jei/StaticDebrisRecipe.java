package com.staticend.client.jei;

import java.util.List;
import net.minecraft.world.item.ItemStack;

/** Static Debris, mined with any of the tools, drops the drop. */
record StaticDebrisRecipe(ItemStack debris, List<ItemStack> tools, ItemStack drop) {
}
