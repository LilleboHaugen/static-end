package com.endstatic.mixin;

import com.endstatic.item.VoidFloat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/** Void-safe items are not deleted below the world; they start floating back up instead. */
	@Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
	private void endstatic$floatOutOfVoid(CallbackInfo ci) {
		if ((Object) this instanceof ItemEntity item && VoidFloat.isVoidSafe(item)) {
			if (!item.level().isClientSide()) {
				VoidFloat.start(item);
			}
			ci.cancel();
		}
	}
}
