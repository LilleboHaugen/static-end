package com.staticend.mixin;

import com.staticend.ability.StaticState;
import net.minecraft.world.entity.monster.Shulker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Shulker.class)
public abstract class ShulkerMixin {
	/** Jammed by a Static Sword: the shulker stays put and can be finished off. */
	@Inject(method = "teleportSomewhere", at = @At("HEAD"), cancellable = true)
	private void staticend$jammed(CallbackInfoReturnable<Boolean> cir) {
		Shulker self = (Shulker) (Object) this;
		if (self.level().getGameTime() < StaticState.of(self).staticend$jammedUntil()) {
			cir.setReturnValue(false);
		}
	}
}
