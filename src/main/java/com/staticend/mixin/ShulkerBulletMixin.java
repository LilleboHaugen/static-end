package com.staticend.mixin;

import com.staticend.ability.Fizzles;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShulkerBullet.class)
public abstract class ShulkerBulletMixin implements Fizzles {
	@Unique
	private boolean staticend$fizzle;

	@Override
	public void staticend$fizzle() {
		this.staticend$fizzle = true;
	}

	/**
	 * Glitch Dodge marks the bullet while the game is looking for what it hits; removing it then
	 * would change the entity lists mid-search. It goes once its tick is done.
	 */
	@Inject(method = "tick", at = @At("RETURN"))
	private void staticend$fizzleOut(CallbackInfo ci) {
		if (this.staticend$fizzle) {
			((ShulkerBullet) (Object) this).discard();
		}
	}
}
