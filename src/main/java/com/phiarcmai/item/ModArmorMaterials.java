package com.phiarcmai.item;

import com.phiarcmai.PhiArcMai;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Armor materials: durability, protection and the texture worn on the player.
 * The worn texture comes from getName(): "phiarcmai:ruby" means
 * assets/phiarcmai/textures/models/armor/ruby_layer_1.png (helmet, chestplate, boots)
 * and ruby_layer_2.png (leggings).
 */
public enum ModArmorMaterials implements ArmorMaterial
{
    // Protection: helmet 3, chestplate 7, leggings 5, boots 2 (iron is 2/6/5/2, diamond 3/8/6/3).
    RUBY("ruby", 25, 3, 7, 5, 2, 18, 1.0F, 0.0F);

    private final String name;
    private final int durabilityMultiplier;
    private final int helmet;
    private final int chestplate;
    private final int leggings;
    private final int boots;
    private final int enchantmentValue;
    private final float toughness;
    private final float knockbackResistance;

    ModArmorMaterials(String name, int durabilityMultiplier, int helmet, int chestplate, int leggings, int boots,
                      int enchantmentValue, float toughness, float knockbackResistance)
    {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.helmet = helmet;
        this.chestplate = chestplate;
        this.leggings = leggings;
        this.boots = boots;
        this.enchantmentValue = enchantmentValue;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type)
    {
        // Same base values vanilla uses, times this material's multiplier.
        int base = switch (type)
        {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
        };
        return base * durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type)
    {
        return switch (type)
        {
            case HELMET -> helmet;
            case CHESTPLATE -> chestplate;
            case LEGGINGS -> leggings;
            case BOOTS -> boots;
        };
    }

    @Override
    public int getEnchantmentValue()
    {
        return enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound()
    {
        return SoundEvents.ARMOR_EQUIP_DIAMOND;
    }

    @Override
    public Ingredient getRepairIngredient()
    {
        return Ingredient.of(ModItems.RUBY.get());
    }

    @Override
    public String getName()
    {
        return PhiArcMai.MODID + ":" + name;
    }

    @Override
    public float getToughness()
    {
        return toughness;
    }

    @Override
    public float getKnockbackResistance()
    {
        return knockbackResistance;
    }
}
