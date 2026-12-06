package com.staticend.mixin;

import com.staticend.ability.Gear;
import com.staticend.registry.ModItems;
import com.staticend.registry.ModTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
	/** Three times as fast: with Efficiency V that mines End stone instantly. */
	@Unique
	private static final float FREQUENCY_BOOST = 3.0F;

	/** Pickaxe, Frequency: End stone and purpur come apart much faster. */
	@Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
	private void staticend$frequency(BlockState state, CallbackInfoReturnable<Float> cir) {
		Player self = (Player) (Object) this;
		if (state.is(ModTags.FREQUENCY_MINEABLE) && Gear.holds(self, ModItems.STATIC_PICKAXE)) {
			cir.setReturnValue(cir.getReturnValueF() * FREQUENCY_BOOST);
		}
	}
}
