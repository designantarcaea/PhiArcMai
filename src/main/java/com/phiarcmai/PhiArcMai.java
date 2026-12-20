package com.phiarcmai;

import com.mojang.logging.LogUtils;
import com.phiarcmai.block.ModBlocks;
import com.phiarcmai.block.entity.ModBlockEntities;
import com.phiarcmai.effect.ModEffects;
import com.phiarcmai.effect.ModPotions;
import com.phiarcmai.enchantment.ModEnchantments;
import com.phiarcmai.entity.ModEntities;
import com.phiarcmai.item.ModCreativeTabs;
import com.phiarcmai.item.ModItems;
import com.phiarcmai.loot.ModLootModifiers;
import com.phiarcmai.menu.ModMenus;
import com.phiarcmai.network.ModNetwork;
import com.phiarcmai.worldgen.ModFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * The mod's entry point. Forge creates this class once when the game starts.
 * The value in @Mod must match modId in META-INF/mods.toml (set from mod_id in gradle.properties).
 */
@Mod(PhiArcMai.MODID)
public class PhiArcMai
{
    public static final String MODID = "phiarcmai";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PhiArcMai(FMLJavaModLoadingContext context)
    {
        // The mod event bus carries loading events: registration, setup, creative tab contents.
        IEventBus modEventBus = context.getModEventBus();

        // Hand our registers to Forge. Blocks first: registering a block also registers its item.
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModEnchantments.register(modEventBus);
        ModEffects.register(modEventBus);
        ModPotions.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModMenus.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addToVanillaTabs);

        // Forge creates run/config/phiarcmai-common.toml from this spec and loads it.
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // In-game events are in the event package, and client-only code in the client package.
        // Forge finds those classes through @Mod.EventBusSubscriber.
    }

    // Runs once after everything is registered: a place for setup that needs registered content.
    private void commonSetup(FMLCommonSetupEvent event)
    {
        // enqueueWork runs the code on the main thread, for things that aren't thread-safe.
        event.enqueueWork(() -> {
            ModNetwork.register();
            ModPotions.registerBrewingRecipes();
        });
        LOGGER.info("PhiArcMai loaded: {} items, {} blocks",
                ModItems.ITEMS.getEntries().size(), ModBlocks.BLOCKS.getEntries().size());
    }

    // Adds our items to vanilla creative tabs too, next to similar vanilla items.
    private void addToVanillaTabs(BuildCreativeModeTabContentsEvent event)
    {
        ResourceKey<CreativeModeTab> tab = event.getTabKey();
        if (tab == CreativeModeTabs.INGREDIENTS)
        {
            event.accept(ModItems.RUBY);
        }
        else if (tab == CreativeModeTabs.BUILDING_BLOCKS)
        {
            event.accept(ModBlocks.RUBY_BLOCK);
            event.accept(ModBlocks.SKY_RAIL_BLOCK);
            event.accept(ModBlocks.STAIR_CRYSTAL);
            event.accept(ModBlocks.STAIR_CRYSTAL_STAIRS);
        }
        else if (tab == CreativeModeTabs.NATURAL_BLOCKS)
        {
            event.accept(ModBlocks.RUBY_ORE);
            event.accept(ModBlocks.PHANTOM_DIAMOND_ORE);
        }
        else if (tab == CreativeModeTabs.FUNCTIONAL_BLOCKS)
        {
            event.accept(ModBlocks.GROWTH_TOTEM);
            event.accept(ModBlocks.LOVE_FURNACE);
            event.accept(ModBlocks.WASHING_MACHINE);
            event.accept(ModBlocks.LAUNCH_RING);
        }
        else if (tab == CreativeModeTabs.REDSTONE_BLOCKS)
        {
            event.accept(ModBlocks.BOUNCE_PAD);
            event.accept(ModBlocks.TOUCH_GLASS);
            event.accept(ModBlocks.DECOY_MINE);
        }
        else if (tab == CreativeModeTabs.TOOLS_AND_UTILITIES)
        {
            event.accept(ModItems.RUBY_SHOVEL);
            event.accept(ModItems.RUBY_PICKAXE);
            event.accept(ModItems.RUBY_AXE);
            event.accept(ModItems.RUBY_HOE);
            event.accept(ModItems.RUBY_WAND);
            event.accept(ModItems.RECALL_SHARD);
            event.accept(ModItems.WHITE_GLOVE);
            event.accept(ModItems.DUALITY_CORE);
        }
        else if (tab == CreativeModeTabs.COMBAT)
        {
            event.accept(ModItems.RUBY_SWORD);
            event.accept(ModItems.RUBY_HELMET);
            event.accept(ModItems.RUBY_CHESTPLATE);
            event.accept(ModItems.RUBY_LEGGINGS);
            event.accept(ModItems.RUBY_BOOTS);
            event.accept(ModItems.BLAST_RUBY);
            event.accept(ModItems.TEMPO_PRISM);
            event.accept(ModItems.RESONANCE_HAMMER);
            event.accept(ModItems.AZURE_BLADE);
            event.accept(ModItems.CRIMSON_BLADE);
        }
        else if (tab == CreativeModeTabs.FOOD_AND_DRINKS)
        {
            event.accept(ModItems.RUBY_APPLE);
            event.accept(ModItems.STAMINA_BENTO);
        }
    }
}
