package com.staticend.registry;

import com.staticend.StaticEnd;
import com.staticend.item.EndBound;
import com.staticend.item.EndBoundBlockItem;
import com.staticend.item.EndBoundItem;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;

public final class ModItems {
	// Materials. Every Static item is fire-proof and floats back up out of the void.
	public static final Item STATIC_DEBRIS = registerBlock(ModBlocks.STATIC_DEBRIS, BlockItem::new, material());

	public static final Item STATIC_SHARD = register("static_shard", p -> new EndBoundItem(p, false), material());
	public static final Item CHARGED_STATIC_SHARD = register(
		"charged_static_shard", p -> new EndBoundItem(p, false), material().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
	);
	public static final Item STATIC_INGOT = register("static_ingot", p -> new EndBoundItem(p, false), material());
	public static final Item STATIC_BLOCK = registerBlock(ModBlocks.STATIC_BLOCK, (b, p) -> new EndBoundBlockItem(b, p, false), material());

	public static final Item DEAD_STATIC_SHARD = register("dead_static_shard", p -> new EndBoundItem(p, true), material());
	public static final Item DEAD_STATIC_INGOT = register("dead_static_ingot", p -> new EndBoundItem(p, true), material());
	public static final Item DEAD_STATIC_BLOCK = registerBlock(ModBlocks.DEAD_STATIC_BLOCK, (b, p) -> new EndBoundBlockItem(b, p, true), material());

	public static final Item STATIC_UPGRADE_SMITHING_TEMPLATE = register(
		"static_upgrade_smithing_template", ModItems::createUpgradeTemplate, new Item.Properties().rarity(Rarity.UNCOMMON)
	);

	// Gear.
	public static final Item STATIC_SWORD = register("static_sword", Item::new, gear().sword(ModMaterials.STATIC_TOOL, 3.0F, -2.4F));
	public static final Item STATIC_SHOVEL = register("static_shovel", Item::new, gear().shovel(ModMaterials.STATIC_TOOL, 1.5F, -3.0F));
	public static final Item STATIC_PICKAXE = register("static_pickaxe", Item::new, gear().pickaxe(ModMaterials.STATIC_TOOL, 1.0F, -2.8F));
	public static final Item STATIC_AXE = register("static_axe", Item::new, gear().axe(ModMaterials.STATIC_TOOL, 5.0F, -3.0F));
	public static final Item STATIC_HOE = register("static_hoe", Item::new, gear().hoe(ModMaterials.STATIC_TOOL, -5.0F, 0.0F));
	public static final Item STATIC_SPEAR = register(
		"static_spear", Item::new, gear().spear(ModMaterials.STATIC_TOOL, 1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F)
	);

	public static final Item STATIC_HELMET = register("static_helmet", Item::new, gear().humanoidArmor(ModMaterials.STATIC_ARMOR, ArmorType.HELMET));
	public static final Item STATIC_CHESTPLATE = register(
		"static_chestplate", Item::new, gear().humanoidArmor(ModMaterials.STATIC_ARMOR, ArmorType.CHESTPLATE)
	);
	public static final Item STATIC_LEGGINGS = register("static_leggings", Item::new, gear().humanoidArmor(ModMaterials.STATIC_ARMOR, ArmorType.LEGGINGS));
	public static final Item STATIC_BOOTS = register("static_boots", Item::new, gear().humanoidArmor(ModMaterials.STATIC_ARMOR, ArmorType.BOOTS));

	public static final List<Item> ALL = List.of(
		STATIC_DEBRIS, STATIC_SHARD, CHARGED_STATIC_SHARD, STATIC_INGOT, STATIC_BLOCK,
		DEAD_STATIC_SHARD, DEAD_STATIC_INGOT, DEAD_STATIC_BLOCK,
		STATIC_UPGRADE_SMITHING_TEMPLATE,
		STATIC_SWORD, STATIC_SHOVEL, STATIC_PICKAXE, STATIC_AXE, STATIC_HOE, STATIC_SPEAR,
		STATIC_HELMET, STATIC_CHESTPLATE, STATIC_LEGGINGS, STATIC_BOOTS
	);

	private static Item.Properties material() {
		return new Item.Properties().fireResistant().component(ModComponents.VOID_FLOATING, Unit.INSTANCE);
	}

	private static Item.Properties gear() {
		return material();
	}

	private static SmithingTemplateItem createUpgradeTemplate(Item.Properties properties) {
		Function<String, Identifier> slot = name -> Identifier.withDefaultNamespace("container/slot/" + name);
		return new SmithingTemplateItem(
			Component.translatable("item.staticend.smithing_template.static_upgrade.applies_to").withStyle(ChatFormatting.BLUE),
			Component.translatable("item.staticend.smithing_template.static_upgrade.ingredients").withStyle(ChatFormatting.BLUE),
			Component.translatable("item.staticend.smithing_template.static_upgrade.base_slot_description"),
			Component.translatable("item.staticend.smithing_template.static_upgrade.additions_slot_description"),
			List.of(
				slot.apply("helmet"), slot.apply("sword"), slot.apply("chestplate"), slot.apply("pickaxe"), slot.apply("leggings"),
				slot.apply("axe"), slot.apply("boots"), slot.apply("hoe"), slot.apply("shovel"), slot.apply("spear")
			),
			List.of(slot.apply("ingot")),
			properties
		);
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, StaticEnd.id(name));
		Item item = factory.apply(properties.setId(key));
		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	private static Item registerBlock(Block block, java.util.function.BiFunction<Block, Item.Properties, Item> factory, Item.Properties properties) {
		String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
		return register(name, p -> factory.apply(block, p), properties.useBlockDescriptionPrefix());
	}

	public static void init() {
		EndBound.dies(STATIC_SHARD, DEAD_STATIC_SHARD);
		EndBound.dies(CHARGED_STATIC_SHARD, DEAD_STATIC_SHARD);
		EndBound.dies(STATIC_INGOT, DEAD_STATIC_INGOT);
		EndBound.dies(STATIC_BLOCK, DEAD_STATIC_BLOCK);
		EndBound.revives(DEAD_STATIC_SHARD, STATIC_SHARD);
		EndBound.revives(DEAD_STATIC_INGOT, STATIC_INGOT);
		EndBound.revives(DEAD_STATIC_BLOCK, STATIC_BLOCK);
	}

	private ModItems() {
	}
}
