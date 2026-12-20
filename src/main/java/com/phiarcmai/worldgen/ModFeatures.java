package com.phiarcmai.worldgen;

import com.phiarcmai.PhiArcMai;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * World generation features written in Java. Where and how often they appear is set by JSON in
 * data/phiarcmai/worldgen (configured_feature, placed_feature) and data/phiarcmai/forge/biome_modifier.
 */
public final class ModFeatures
{
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, PhiArcMai.MODID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ENDLESS_STAIR = FEATURES.register("endless_stair",
            () -> new EndlessStairFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        FEATURES.register(modEventBus);
    }
}
