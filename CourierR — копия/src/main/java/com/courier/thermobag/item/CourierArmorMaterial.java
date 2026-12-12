package com.courier.thermobag.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Armour material for the courier suit. The namespaced name is important: the
 * vanilla armour renderer uses it to resolve the texture path, so
 * "thermobag:courier_suit" becomes
 * "thermobag:textures/models/armor/courier_suit_layer_1.png".
 */
public final class CourierArmorMaterial implements ArmorMaterial {
    public static final CourierArmorMaterial INSTANCE = new CourierArmorMaterial();

    private static final int DURABILITY_MULTIPLIER = 7;
    private static final int[] DEFENSE = {1, 2, 3, 1}; // boots, leggings, chest, helmet

    private CourierArmorMaterial() {
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 11 * DURABILITY_MULTIPLIER;
            case CHESTPLATE -> 16 * DURABILITY_MULTIPLIER;
            case LEGGINGS -> 15 * DURABILITY_MULTIPLIER;
            case BOOTS -> 13 * DURABILITY_MULTIPLIER;
        };
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> DEFENSE[3];
            case CHESTPLATE -> DEFENSE[2];
            case LEGGINGS -> DEFENSE[1];
            case BOOTS -> DEFENSE[0];
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.LEATHER);
    }

    @Override
    public String getName() {
        return "thermobag:courier_suit";
    }

    @Override
    public float getToughness() {
        return 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
