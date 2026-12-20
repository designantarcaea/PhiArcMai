package com.phiarcmai.item;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.block.ModBlocks;
import com.phiarcmai.effect.ModPotions;
import com.phiarcmai.enchantment.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * The mod's own creative inventory tab, holding everything the mod adds.
 */
public final class ModCreativeTabs
{
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PhiArcMai.MODID);

    public static final RegistryObject<CreativeModeTab> PHIARCMAI_TAB = CREATIVE_MODE_TABS.register("phiarcmai_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.phiarcmai.phiarcmai_tab"))
                    .icon(() -> new ItemStack(ModItems.RUBY.get()))
                    .withTabsBefore(CreativeModeTabs.SPAWN_EGGS) // place it after the vanilla tabs
                    .displayItems((parameters, output) -> {
                        // Shard world: items
                        output.accept(ModItems.RECALL_SHARD.get());
                        output.accept(ModItems.WHITE_GLOVE.get());
                        output.accept(ModItems.DUALITY_CORE.get());
                        output.accept(ModItems.TEMPO_PRISM.get());
                        output.accept(ModItems.RESONANCE_HAMMER.get());
                        output.accept(ModItems.AZURE_BLADE.get());
                        output.accept(ModItems.CRIMSON_BLADE.get());
                        output.accept(ModItems.STAMINA_BENTO.get());
                        // Shard world: blocks
                        output.accept(ModBlocks.LAUNCH_RING.get());
                        output.accept(ModBlocks.WASHING_MACHINE.get());
                        output.accept(ModBlocks.LOVE_FURNACE.get());
                        output.accept(ModBlocks.SKY_RAIL_BLOCK.get());
                        output.accept(ModBlocks.TOUCH_GLASS.get());
                        output.accept(ModBlocks.DECOY_MINE.get());
                        output.accept(ModBlocks.PHANTOM_DIAMOND_ORE.get());
                        output.accept(ModBlocks.STAIR_CRYSTAL.get());
                        output.accept(ModBlocks.STAIR_CRYSTAL_STAIRS.get());
                        output.accept(ModBlocks.STAMINA_GATE.get());
                        // Materials and blocks
                        output.accept(ModItems.RUBY.get());
                        output.accept(ModBlocks.RUBY_BLOCK.get());
                        output.accept(ModBlocks.RUBY_ORE.get());
                        // Tools and weapons
                        output.accept(ModItems.RUBY_SWORD.get());
                        output.accept(ModItems.RUBY_PICKAXE.get());
                        output.accept(ModItems.RUBY_AXE.get());
                        output.accept(ModItems.RUBY_SHOVEL.get());
                        output.accept(ModItems.RUBY_HOE.get());
                        // Armor
                        output.accept(ModItems.RUBY_HELMET.get());
                        output.accept(ModItems.RUBY_CHESTPLATE.get());
                        output.accept(ModItems.RUBY_LEGGINGS.get());
                        output.accept(ModItems.RUBY_BOOTS.get());
                        // Special items
                        output.accept(ModItems.RUBY_WAND.get());
                        output.accept(ModItems.BLAST_RUBY.get());
                        output.accept(ModItems.RUBY_APPLE.get());
                        // Functional blocks
                        output.accept(ModBlocks.BOUNCE_PAD.get());
                        output.accept(ModBlocks.GROWTH_TOTEM.get());
                        // Potions and enchanted books are items with NBT data
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.MAGNETISM.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.STRONG_MAGNETISM.get()));
                        output.accept(EnchantedBookItem.createForEnchantment(
                                new EnchantmentInstance(ModEnchantments.LIFESTEAL.get(), 3)));
                    })
                    .build());

    private ModCreativeTabs()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
