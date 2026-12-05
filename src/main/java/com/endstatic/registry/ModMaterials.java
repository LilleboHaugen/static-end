package com.endstatic.registry;

import com.endstatic.EndStatic;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * One step above netherite, the same size as the diamond to netherite step:
 * same armor points, +1 toughness, +0.05 knockback resistance per piece,
 * about +12% armor durability; tools +1 speed, +1 damage, about +30% durability.
 */
public final class ModMaterials {
	public static final ResourceKey<EquipmentAsset> STATIC_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, EndStatic.id("static"));

	public static final ArmorMaterial STATIC_ARMOR = new ArmorMaterial(
		41,
		ArmorMaterials.makeDefense(3, 6, 8, 3, 19),
		15,
		SoundEvents.ARMOR_EQUIP_NETHERITE,
		4.0F,
		0.15F,
		ModTags.REPAIRS_STATIC_ARMOR,
		STATIC_ASSET
	);

	public static final ToolMaterial STATIC_TOOL = new ToolMaterial(
		BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2640, 10.0F, 5.0F, 15, ModTags.STATIC_TOOL_MATERIALS
	);

	private ModMaterials() {
	}
}
