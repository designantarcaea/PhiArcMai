package com.phiarcmai.effect;

import com.phiarcmai.PhiArcMai;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Every status effect in the mod. An effect's icon is assets/phiarcmai/textures/mob_effect/<name>.png (18x18).
 */
public final class ModEffects
{
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, PhiArcMai.MODID);

    public static final RegistryObject<MobEffect> MAGNETISM = MOB_EFFECTS.register("magnetism", MagnetismEffect::new);

    private ModEffects()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        MOB_EFFECTS.register(modEventBus);
    }
}
