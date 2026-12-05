package com.endstatic.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

/** A Static material item: alive in the End, Dead everywhere else. */
public class EndBoundItem extends Item {
	private final boolean dead;

	public EndBoundItem(Properties properties, boolean dead) {
		super(properties);
		this.dead = dead;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		EndBound.tickHeld(stack, level, owner, slot);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
		builder.accept(Component.translatable(this.dead ? "tooltip.endstatic.dead" : "tooltip.endstatic.alive").withStyle(ChatFormatting.GRAY));
	}
}
