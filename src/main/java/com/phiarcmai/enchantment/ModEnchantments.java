package com.phiarcmai.enchantment;

import com.phiarcmai.PhiArcMai;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Every enchantment in the mod. Registered enchantments show up in enchanting tables,
 * as enchanted books in the creative inventory, and in /enchant automatically.
 */
public final class ModEnchantments
{
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, PhiArcMai.MODID);

    public static final RegistryObject<Enchantment> LIFESTEAL = ENCHANTMENTS.register("lifesteal", LifestealEnchantment::new);

    private ModEnchantments()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        ENCHANTMENTS.register(modEventBus);
    }
}
