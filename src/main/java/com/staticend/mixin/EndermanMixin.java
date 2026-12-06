package com.staticend.mixin;

import com.staticend.ability.StaticState;
import com.staticend.registry.ModTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enderman.class)
public abstract class EndermanMixin {
	private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	/** Jammed by a Static Sword: no teleporting, not even to dodge or to escape water. */
	@Inject(method = "teleport(DDD)Z", at = @At("HEAD"), cancellable = true)
	private void staticend$jammed(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
		Enderman self = (Enderman) (Object) this;
		if (self.level().getGameTime() < StaticState.of(self).staticend$jammedUntil()) {
			cir.setReturnValue(false);
		}
	}

	/** Wearing any piece of Static armor lets you look at endermen, like gold armor with piglins. */
	@Inject(method = "isBeingStaredBy", at = @At("HEAD"), cancellable = true)
	private void staticend$staticCalms(Player player, CallbackInfoReturnable<Boolean> cir) {
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			if (player.getItemBySlot(slot).is(ModTags.CALMS_ENDERMEN)) {
				cir.setReturnValue(false);
				return;
			}
		}
	}
}
