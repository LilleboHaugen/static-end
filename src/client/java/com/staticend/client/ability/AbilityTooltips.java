package com.staticend.client.ability;

import com.staticend.registry.ModItems;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Names each piece of gear's ability in its tooltip, so players can find out what it does. */
public final class AbilityTooltips {
	private static final Map<Item, String> ABILITIES = Map.ofEntries(
		Map.entry(ModItems.STATIC_HELMET, "antenna"),
		Map.entry(ModItems.STATIC_CHESTPLATE, "glitch_dodge"),
		Map.entry(ModItems.STATIC_LEGGINGS, "lag"),
		Map.entry(ModItems.STATIC_BOOTS, "steady_signal"),
		Map.entry(ModItems.STATIC_SWORD, "jammed"),
		Map.entry(ModItems.STATIC_SHOVEL, "placeholder"),
		Map.entry(ModItems.STATIC_PICKAXE, "frequency"),
		Map.entry(ModItems.STATIC_AXE, "chorus_cutter"),
		Map.entry(ModItems.STATIC_HOE, "fast_forward"),
		Map.entry(ModItems.STATIC_SPEAR, "long_wave")
	);
	private static final List<Item> ARMOR = List.of(ModItems.STATIC_HELMET, ModItems.STATIC_CHESTPLATE, ModItems.STATIC_LEGGINGS, ModItems.STATIC_BOOTS);

	public static void append(ItemStack stack, List<Component> lines) {
		String ability = ABILITIES.get(stack.getItem());
		if (ability == null) {
			return;
		}
		int at = Math.min(1, lines.size());  // right under the name
		at = add(lines, at, ability);
		if (ARMOR.contains(stack.getItem())) {
			add(lines, at, "ghost_signal");
		}
	}

	private static int add(List<Component> lines, int at, String ability) {
		lines.add(at++, Component.translatable("ability.staticend." + ability).withStyle(ChatFormatting.DARK_PURPLE));
		lines.add(at++, Component.literal(" ").append(Component.translatable("ability.staticend." + ability + ".description")).withStyle(ChatFormatting.DARK_GRAY));
		return at;
	}

	private AbilityTooltips() {
	}
}
