package com.phiarcmai.network;

import com.phiarcmai.ability.DashAbility;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client to server: "I pressed the dash key". It carries no data; the server decides
 * whether the dash is allowed, so a modified client can't skip the cooldown.
 */
public class DashPacket
{
    public DashPacket()
    {
    }

    public DashPacket(FriendlyByteBuf buf)
    {
    }

    public void encode(FriendlyByteBuf buf)
    {
    }

    // Runs on the server's main thread (consumerMainThread in ModNetwork).
    public void handle(Supplier<NetworkEvent.Context> context)
    {
        ServerPlayer player = context.get().getSender();
        if (player != null)
        {
            DashAbility.tryDash(player);
        }
    }
}
