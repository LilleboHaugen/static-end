package com.staticend.client;

import com.staticend.client.ability.AbilityTooltips;
import com.staticend.client.ability.Antenna;
import com.staticend.client.scene.SceneRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;

public class StaticEndClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// 3D scenes in GUIs (used by the JEI recipe categories).
		PictureInPictureRendererRegistry.register(context -> new SceneRenderer());

		ClientTickEvents.END_CLIENT_TICK.register(Antenna::tick);
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> AbilityTooltips.append(stack, lines));
	}
}
