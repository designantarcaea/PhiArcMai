package com.phiarcmai.entity;

import com.phiarcmai.PhiArcMai;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Every entity type in the mod. Each also needs a renderer on the client (client/ClientModEvents.java).
 */
public final class ModEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, PhiArcMai.MODID);

    public static final RegistryObject<EntityType<BlastRubyEntity>> BLAST_RUBY = ENTITY_TYPES.register("blast_ruby",
            () -> EntityType.Builder.<BlastRubyEntity>of(BlastRubyEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)       // hitbox, same as a snowball
                    .clientTrackingRange(4)    // in chunks
                    .updateInterval(10)        // ticks between position updates sent to clients
                    .build("blast_ruby"));

    public static final RegistryObject<EntityType<TempoPrismEntity>> TEMPO_PRISM = ENTITY_TYPES.register("tempo_prism",
            () -> EntityType.Builder.<TempoPrismEntity>of(TempoPrismEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("tempo_prism"));

    private ModEntities()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        ENTITY_TYPES.register(modEventBus);
    }
}
