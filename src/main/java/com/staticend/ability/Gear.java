package com.staticend.ability;

import com.staticend.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/** What a living entity is wearing or holding. The abilities work in every dimension. */
public final class Gear {
	public static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	public static boolean wears(LivingEntity entity, EquipmentSlot slot, Item item) {
		return entity.getItemBySlot(slot).is(item);
	}

	public static boolean holds(LivingEntity entity, Item item) {
		return entity.getMainHandItem().is(item);
	}

	public static boolean wearsFullSet(LivingEntity entity) {
		return wears(entity, EquipmentSlot.HEAD, ModItems.STATIC_HELMET)
			&& wears(entity, EquipmentSlot.CHEST, ModItems.STATIC_CHESTPLATE)
			&& wears(entity, EquipmentSlot.LEGS, ModItems.STATIC_LEGGINGS)
			&& wears(entity, EquipmentSlot.FEET, ModItems.STATIC_BOOTS);
	}

	private Gear() {
	}
}
