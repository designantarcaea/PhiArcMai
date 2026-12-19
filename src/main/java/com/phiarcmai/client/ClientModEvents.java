package com.phiarcmai.client;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.entity.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only setup on the mod event bus: entity renderers, key bindings, HUD overlays.
 * value = Dist.CLIENT keeps this class from loading on a dedicated server.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents
{
    private ClientModEvents()
    {
    }

    // Draw the flying Blast Ruby as its item, the way snowballs and eggs are drawn.
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(ModEntities.BLAST_RUBY.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event)
    {
        event.register(ModKeys.DASH);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event)
    {
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "dash_cooldown", DashHudOverlay.OVERLAY);
    }
}
