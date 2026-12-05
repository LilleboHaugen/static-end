package com.endstatic.mixin;

import com.endstatic.item.EndBound;
import com.endstatic.registry.ModTags;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
	/** Live Static can only be crafted with in the End (closes the ender chest loophole). */
	@Inject(method = "slotChangedCraftingGrid", at = @At("TAIL"))
	private static void endstatic$endOnly(
		AbstractContainerMenu menu, ServerLevel level, Player player, CraftingContainer container, ResultContainer resultSlots,
		@Nullable RecipeHolder<CraftingRecipe> recipeHint, CallbackInfo ci
	) {
		if (EndBound.isEnd(level) || resultSlots.getItem(0).isEmpty()) {
			return;
		}

		for (ItemStack stack : container.getItems()) {
			if (stack.is(ModTags.END_BOUND)) {
				resultSlots.setItem(0, ItemStack.EMPTY);
				menu.setRemoteSlot(0, ItemStack.EMPTY);
				((ServerPlayer) player).connection.send(new ClientboundContainerSetSlotPacket(menu.containerId, menu.incrementStateId(), 0, ItemStack.EMPTY));
				return;
			}
		}
	}
}
