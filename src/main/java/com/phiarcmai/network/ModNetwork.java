package com.phiarcmai.network;

import com.phiarcmai.PhiArcMai;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * The mod's network channel. The client and the server are separate programs (even in single player),
 * so anything one side knows that the other needs, like "the dash key was pressed", travels as a packet.
 */
public final class ModNetwork
{
    // Bump this when packets change, so mismatched client and server versions refuse to connect.
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(PhiArcMai.MODID, "main"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    private ModNetwork()
    {
    }

    // Each packet type gets an ID, a direction, and how to write, read and handle it.
    public static void register()
    {
        int id = 0;
        CHANNEL.messageBuilder(DashPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(DashPacket::encode)
                .decoder(DashPacket::new)
                .consumerMainThread(DashPacket::handle)
                .add();
        CHANNEL.messageBuilder(DashCooldownPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(DashCooldownPacket::encode)
                .decoder(DashCooldownPacket::new)
                .consumerMainThread(DashCooldownPacket::handle)
                .add();
    }
}
