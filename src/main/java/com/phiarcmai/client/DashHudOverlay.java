package com.phiarcmai.client;

import com.phiarcmai.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * A HUD element: a small bar under the crosshair that empties while the dash cools down.
 * Registered in ClientModEvents, drawn every frame the game screen is visible.
 */
public final class DashHudOverlay
{
    private static final int WIDTH = 30;
    private static final int HEIGHT = 2;
    private static final int BACKGROUND = 0x90000000; // ARGB: semi-transparent black
    private static final int FILL = 0xFFE8384C;       // ruby red

    public static final IGuiOverlay OVERLAY = (gui, graphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.options.hideGui)
        {
            return;
        }
        if (!minecraft.player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.RUBY_BOOTS.get()))
        {
            return;
        }
        float remaining = ClientDashData.remainingFraction(minecraft.level.getGameTime(), partialTick);
        if (remaining <= 0.0F)
        {
            return; // ready: draw nothing
        }

        int x = screenWidth / 2 - WIDTH / 2;
        int y = screenHeight / 2 + 9;
        graphics.fill(x - 1, y - 1, x + WIDTH + 1, y + HEIGHT + 1, BACKGROUND);
        graphics.fill(x, y, x + Math.round(WIDTH * remaining), y + HEIGHT, FILL);
    };

    private DashHudOverlay()
    {
    }
}
