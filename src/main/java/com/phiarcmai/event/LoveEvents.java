package com.phiarcmai.event;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.block.entity.LoveFurnaceBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.player.TradeWithVillagerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Loving things happening near a Love-Powered Furnace charge it up.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class LoveEvents
{
    private static final int LOVE_PER_BABY = 20;
    private static final int LOVE_PER_TRADE = 10;

    private LoveEvents()
    {
    }

    // Two animals had a baby.
    @SubscribeEvent
    public static void onBaby(BabyEntitySpawnEvent event)
    {
        Level level = event.getParentA().level();
        if (!level.isClientSide())
        {
            LoveFurnaceBlockEntity.giveLoveNear(level, event.getParentA().blockPosition(), LOVE_PER_BABY);
        }
    }

    // A player traded with a villager or wandering trader.
    @SubscribeEvent
    public static void onTrade(TradeWithVillagerEvent event)
    {
        Level level = event.getAbstractVillager().level();
        if (!level.isClientSide())
        {
            LoveFurnaceBlockEntity.giveLoveNear(level, event.getAbstractVillager().blockPosition(), LOVE_PER_TRADE);
        }
    }
}
