package com.phiarcmai.client;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.entity.ModEntities;
import com.phiarcmai.item.DualityCoreItem;
import com.phiarcmai.item.ModItems;
import com.phiarcmai.item.WhiteGloveItem;
import com.phiarcmai.menu.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only setup on the mod event bus: entity renderers, screens, item properties, key bindings, HUD overlays.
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
        event.registerEntityRenderer(ModEntities.TEMPO_PRISM.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(() -> {
            // Connect the Love-Powered Furnace's menu to the screen that draws it.
            MenuScreens.register(ModMenus.LOVE_FURNACE.get(), LoveFurnaceScreen::new);

            // Item properties let an item model switch textures (see the "overrides" in its model JSON).
            ItemProperties.register(ModItems.WHITE_GLOVE.get(),
                    ResourceLocation.fromNamespaceAndPath(PhiArcMai.MODID, "worn"),
                    (stack, level, entity, seed) -> WhiteGloveItem.isWorn(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ModItems.DUALITY_CORE.get(),
                    ResourceLocation.fromNamespaceAndPath(PhiArcMai.MODID, "dark"),
                    (stack, level, entity, seed) -> DualityCoreItem.isDark(stack) ? 1.0F : 0.0F);
        });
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
