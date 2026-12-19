package com.phiarcmai.client;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.network.DashPacket;
import com.phiarcmai.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only game events on the Forge event bus.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents
{
    private ClientForgeEvents()
    {
    }

    // Once per client tick: if the dash key was pressed, ask the server to dash.
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null)
        {
            return;
        }
        while (ModKeys.DASH.consumeClick())
        {
            ModNetwork.CHANNEL.sendToServer(new DashPacket());
        }
    }
}
