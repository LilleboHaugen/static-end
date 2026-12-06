package com.staticend.client.scene;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Building blocks for {@link Scene}s. Positions are block corners, like in the world. */
public final class SceneDrawing {
	public static final int FULL_BRIGHT = 15728880;
	private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
	private static final Identifier GATEWAY_BEAM = Identifier.withDefaultNamespace("textures/entity/end_portal/end_gateway_beam.png");

	public static void block(PoseStack poseStack, SubmitNodeCollector collector, BlockState state, float x, float y, float z) {
		BlockModelRenderState model = new BlockModelRenderState();
		new BlockModelResolver(Minecraft.getInstance().getModelManager()).update(model, state, DISPLAY_CONTEXT);
		poseStack.pushPose();
		poseStack.translate(x, y, z);
		model.submit(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	/** An item as it looks dropped on the ground, centred on (x, y, z) and turned by spin degrees. */
	public static void item(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack, float x, float y, float z, float spin, float size) {
		Minecraft minecraft = Minecraft.getInstance();
		ItemStackRenderState model = new ItemStackRenderState();
		minecraft.getItemModelResolver().updateForTopItem(model, stack, ItemDisplayContext.GROUND, minecraft.level, null, 0);
		poseStack.pushPose();
		poseStack.translate(x, y, z);
		poseStack.rotateDegrees(Axis.YP, spin);
		poseStack.scale(size, size, size);
		poseStack.translate(0.0F, -0.25F, 0.0F);  // ground items are drawn from their bottom; centre it
		model.submit(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	/** The End Gateway's starry cube, in the block at (x, y, z). */
	public static void gateway(PoseStack poseStack, SubmitNodeCollector collector, float x, float y, float z) {
		poseStack.pushPose();
		poseStack.translate(x, y, z);
		AbstractEndPortalRenderer.submitSpecial(RenderTypes.endGateway(), poseStack, collector, 0);
		poseStack.popPose();
	}

	/** The purple beam a gateway flashes when something goes through, reaching `reach` blocks up and down. */
	public static void gatewayBeam(PoseStack poseStack, SubmitNodeCollector collector, float x, float y, float z, int reach, float seconds) {
		poseStack.pushPose();
		poseStack.translate(x, y, z);
		BeaconRenderer.submitBeaconBeam(
			poseStack, collector, GATEWAY_BEAM, 1.0F, seconds, -reach, reach * 2, DyeColor.PURPLE.getTextureDiffuseColor(), 0.15F, 0.175F
		);
		poseStack.popPose();
	}

	private SceneDrawing() {
	}
}
