package com.phiarcmai.network;

import com.phiarcmai.client.ClientDashData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server to client: "you dashed; the next dash is ready in N ticks". The client uses it for the HUD bar.
 */
public class DashCooldownPacket
{
    private final int cooldownTicks;

    public DashCooldownPacket(int cooldownTicks)
    {
        this.cooldownTicks = cooldownTicks;
    }

    public DashCooldownPacket(FriendlyByteBuf buf)
    {
        this.cooldownTicks = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf)
    {
        buf.writeVarInt(cooldownTicks);
    }

    // Runs on the client's main thread. DistExecutor keeps the client-only class (ClientDashData)
    // from being loaded on a dedicated server, which has no client classes and would crash.
    public void handle(Supplier<NetworkEvent.Context> context)
    {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDashData.startCooldown(cooldownTicks));
    }
}
