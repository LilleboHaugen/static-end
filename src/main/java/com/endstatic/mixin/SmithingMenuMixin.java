package com.endstatic.mixin;

import com.endstatic.item.EndBound;
import com.endstatic.registry.ModTags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
	@Shadow
	@Final
	private Level level;

	/** The Static upgrade only works in the End. Slots 0-2 are the inputs, slot 3 the result. */
	@Inject(method = "createResult", at = @At("TAIL"))
	private void endstatic$endOnly(CallbackInfo ci) {
		if (this.level.isClientSide() || EndBound.isEnd(this.level)) {
			return;
		}

		AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
		for (int i = 0; i < 3; i++) {
			if (menu.getSlot(i).getItem().is(ModTags.END_BOUND)) {
				menu.getSlot(3).set(ItemStack.EMPTY);
				return;
			}
		}
	}
}
