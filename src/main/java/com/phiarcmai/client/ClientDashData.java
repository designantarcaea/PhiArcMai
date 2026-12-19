package com.phiarcmai.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;

/**
 * What the client knows about the dash cooldown, filled in by DashCooldownPacket and read by the HUD.
 */
public final class ClientDashData
{
    private static long cooldownEnd;
    private static int cooldownTotal;

    private ClientDashData()
    {
    }

    public static void startCooldown(int ticks)
    {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null)
        {
            cooldownTotal = ticks;
            cooldownEnd = level.getGameTime() + ticks;
        }
    }

    // How much of the cooldown is left: 1 right after dashing, 0 when the dash is ready.
    public static float remainingFraction(long gameTime, float partialTick)
    {
        if (cooldownTotal <= 0)
        {
            return 0.0F;
        }
        float left = cooldownEnd - gameTime - partialTick;
        return Mth.clamp(left / cooldownTotal, 0.0F, 1.0F);
    }
}
