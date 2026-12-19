package com.phiarcmai.block.entity;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Block entity types. A block entity is extra data and logic attached to one placed block,
 * like a chest's items or a furnace's progress. It can tick and is saved with the world.
 */
public final class ModBlockEntities
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PhiArcMai.MODID);

    @SuppressWarnings("DataFlowIssue") // build(null): no data fixer, which is normal for mods
    public static final RegistryObject<BlockEntityType<GrowthTotemBlockEntity>> GROWTH_TOTEM =
            BLOCK_ENTITIES.register("growth_totem",
                    () -> BlockEntityType.Builder.of(GrowthTotemBlockEntity::new, ModBlocks.GROWTH_TOTEM.get()).build(null));

    private ModBlockEntities()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
