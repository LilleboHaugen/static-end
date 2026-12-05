package com.endstatic.registry;

import com.endstatic.EndStatic;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
	/** Live items that only work in the End. Recipes using them only work in the End. */
	public static final TagKey<Item> END_BOUND = TagKey.create(Registries.ITEM, EndStatic.id("end_bound"));
	/** Wearing any of these in an armor slot stops endermen getting angry when you look at them. */
	public static final TagKey<Item> CALMS_ENDERMEN = TagKey.create(Registries.ITEM, EndStatic.id("calms_endermen"));
	public static final TagKey<Item> REPAIRS_STATIC_ARMOR = TagKey.create(Registries.ITEM, EndStatic.id("repairs_static_armor"));
	public static final TagKey<Item> STATIC_TOOL_MATERIALS = TagKey.create(Registries.ITEM, EndStatic.id("static_tool_materials"));

	/** Blocks Static Debris can replace on the underside of End islands. */
	public static final TagKey<Block> STATIC_DEBRIS_REPLACEABLE = TagKey.create(Registries.BLOCK, EndStatic.id("static_debris_replaceable"));

	private ModTags() {
	}
}
