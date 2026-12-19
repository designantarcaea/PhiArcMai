package com.phiarcmai.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * Lifesteal I-III: melee hits heal you for 10% of the damage per level.
 * This class only describes the enchantment (which items, how rare, max level);
 * the healing happens in event/ModEvents.java when something gets hurt.
 */
public class LifestealEnchantment extends Enchantment
{
    public LifestealEnchantment()
    {
        // WEAPON = swords. MAINHAND = it only counts in the main hand.
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel()
    {
        return 3;
    }

    // The enchanting-table power range at which each level can appear.
    @Override
    public int getMinCost(int level)
    {
        return 15 + (level - 1) * 9;
    }

    @Override
    public int getMaxCost(int level)
    {
        return getMinCost(level) + 30;
    }
}
