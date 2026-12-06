package com.staticend.client.jei;

import net.minecraft.world.item.ItemStack;

/** A Static Shard thrown into an End Gateway comes out charged. */
record GatewayChargingRecipe(ItemStack input, ItemStack output) {
}
