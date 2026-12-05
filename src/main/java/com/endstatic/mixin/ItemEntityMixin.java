package com.endstatic.mixin;

import com.endstatic.item.EndBound;
import com.endstatic.item.VoidFloat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void endstatic$tick(CallbackInfo ci) {
		ItemEntity self = (ItemEntity) (Object) this;
		if (self.level().isClientSide()) {
			return;
		}

		VoidFloat.tick(self);

		// Dropped Static dies outside the End and revives in it, same as in an inventory.
		if (self.tickCount % 20 == 0) {
			Item target = EndBound.target(self.getItem(), self.level());
			if (target != null) {
				self.setItem(self.getItem().transmuteCopy(target));
			}
		}
	}
}
