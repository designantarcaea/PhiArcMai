package com.phiarcmai.event;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * New villager and wandering trader trades.
 * MerchantOffer(cost, result, max uses before restock, villager XP, price multiplier).
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class ModTrades
{
    private ModTrades()
    {
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event)
    {
        if (event.getType() == VillagerProfession.TOOLSMITH)
        {
            // The map key is the villager level: 1 Novice, 2 Apprentice, 3 Journeyman, 4 Expert, 5 Master.
            Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();
            // Apprentice sells: 6 emeralds -> 1 ruby
            trades.get(2).add((trader, random) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 6), new ItemStack(ModItems.RUBY.get()), 12, 5, 0.05F));
            // Journeyman buys: 3 rubies -> 9 emeralds
            trades.get(3).add((trader, random) -> new MerchantOffer(
                    new ItemStack(ModItems.RUBY.get(), 3), new ItemStack(Items.EMERALD, 9), 12, 10, 0.05F));
            // Expert sells: 20 emeralds -> 1 ruby pickaxe
            trades.get(4).add((trader, random) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 20), new ItemStack(ModItems.RUBY_PICKAXE.get()), 3, 15, 0.2F));
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event)
    {
        // Generic trades are common; rare trades show up less often.
        event.getGenericTrades().add((trader, random) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 5), new ItemStack(ModItems.BLAST_RUBY.get(), 4), 8, 1, 0.05F));
        event.getRareTrades().add((trader, random) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 16), new ItemStack(ModItems.RUBY_APPLE.get()), 2, 1, 0.05F));
    }
}
