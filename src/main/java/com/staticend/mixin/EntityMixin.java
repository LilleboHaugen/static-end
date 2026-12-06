package com.staticend.mixin;

import com.staticend.ability.StaticState;
import com.staticend.item.VoidFloat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin implements StaticState {
	@Unique
	private long staticend$jammedUntil;
	@Unique
	private boolean staticend$steadyLanding;
	@Unique
	private boolean staticend$ghostRescue;

	/** Void-safe items are not deleted below the world; they start floating back up instead. */
	@Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
	private void staticend$floatOutOfVoid(CallbackInfo ci) {
		if ((Object) this instanceof ItemEntity item && VoidFloat.isVoidSafe(item)) {
			if (!item.level().isClientSide()) {
				VoidFloat.start(item);
			}
			ci.cancel();
		}
	}

	@Override
	public long staticend$jammedUntil() {
		return this.staticend$jammedUntil;
	}

	@Override
	public void staticend$setJammedUntil(long gameTime) {
		this.staticend$jammedUntil = gameTime;
	}

	@Override
	public boolean staticend$steadyLanding() {
		return this.staticend$steadyLanding;
	}

	@Override
	public void staticend$setSteadyLanding(boolean value) {
		this.staticend$steadyLanding = value;
	}

	@Override
	public boolean staticend$ghostRescue() {
		return this.staticend$ghostRescue;
	}

	@Override
	public void staticend$setGhostRescue(boolean value) {
		this.staticend$ghostRescue = value;
	}
}
