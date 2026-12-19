package com.phiarcmai.effect;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Potions and their brewing recipes. Vanilla brewing then also makes splash, lingering
 * and tipped-arrow versions of every registered potion automatically.
 */
public final class ModPotions
{
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, PhiArcMai.MODID);

    // The name "magnetism" is used for both, so they share the translation "item.minecraft.potion.effect.magnetism".
    public static final RegistryObject<Potion> MAGNETISM = POTIONS.register("magnetism",
            () -> new Potion("magnetism", new MobEffectInstance(ModEffects.MAGNETISM.get(), 3600, 0)));   // 3:00
    public static final RegistryObject<Potion> STRONG_MAGNETISM = POTIONS.register("strong_magnetism",
            () -> new Potion("magnetism", new MobEffectInstance(ModEffects.MAGNETISM.get(), 1800, 1)));   // 1:30, level II

    private ModPotions()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        POTIONS.register(modEventBus);
    }

    // Called from common setup. BrewingRecipeRegistry isn't thread-safe, so this runs through enqueueWork.
    public static void registerBrewingRecipes()
    {
        // Awkward Potion + Ruby = Potion of Magnetism
        BrewingRecipeRegistry.addRecipe(potionIngredient(Potions.AWKWARD), Ingredient.of(ModItems.RUBY.get()),
                PotionUtils.setPotion(new ItemStack(Items.POTION), MAGNETISM.get()));
        // Potion of Magnetism + Glowstone Dust = Potion of Magnetism II
        BrewingRecipeRegistry.addRecipe(potionIngredient(MAGNETISM.get()), Ingredient.of(Items.GLOWSTONE_DUST),
                PotionUtils.setPotion(new ItemStack(Items.POTION), STRONG_MAGNETISM.get()));
    }

    // A plain Ingredient ignores NBT, so it couldn't tell an Awkward Potion from a Water Bottle.
    // StrictNBTIngredient also compares the potion type stored in the item's NBT.
    private static Ingredient potionIngredient(Potion potion)
    {
        return StrictNBTIngredient.of(PotionUtils.setPotion(new ItemStack(Items.POTION), potion));
    }
}
