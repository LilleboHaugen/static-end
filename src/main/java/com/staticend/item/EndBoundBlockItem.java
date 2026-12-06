package com.staticend.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

/** The block item for Block of Static and its Dead version. */
public class EndBoundBlockItem extends BlockItem {
	private final boolean dead;

	public EndBoundBlockItem(Block block, Properties properties, boolean dead) {
		super(block, properties);
		this.dead = dead;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		EndBound.tickHeld(stack, level, owner, slot);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
		builder.accept(Component.translatable(this.dead ? "tooltip.staticend.dead" : "tooltip.staticend.alive").withStyle(ChatFormatting.GRAY));
	}
}
