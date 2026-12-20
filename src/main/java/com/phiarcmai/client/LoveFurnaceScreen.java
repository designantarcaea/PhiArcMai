package com.phiarcmai.client;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.block.entity.LoveFurnaceBlockEntity;
import com.phiarcmai.menu.LoveFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * The Love-Powered Furnace's screen. The picture is assets/phiarcmai/textures/gui/love_furnace.png:
 * the panel is its top-left 176x166 pixels; the filled heart meter and arrow sit to the right of it
 * and are drawn over the empty ones, cut to size by how full they are.
 */
public class LoveFurnaceScreen extends AbstractContainerScreen<LoveFurnaceMenu>
{
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PhiArcMai.MODID, "textures/gui/love_furnace.png");

    // Where the heart meter and arrow are on the panel, and where their filled versions are in the texture.
    private static final int METER_X = 26, METER_Y = 17, METER_W = 12, METER_H = 52;
    private static final int METER_U = 176, METER_V = 31;
    private static final int ARROW_X = 79, ARROW_Y = 34, ARROW_W = 24, ARROW_H = 17;
    private static final int ARROW_U = 176, ARROW_V = 14;

    public LoveFurnaceScreen(LoveFurnaceMenu menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY)
    {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int love = menu.getLoveScaled(METER_H);
        if (love > 0)
        {
            // Fill from the bottom up.
            graphics.blit(TEXTURE, leftPos + METER_X, topPos + METER_Y + METER_H - love,
                    METER_U, METER_V + METER_H - love, METER_W, love);
        }
        int arrow = menu.getProgressScaled(ARROW_W);
        if (arrow > 0)
        {
            graphics.blit(TEXTURE, leftPos + ARROW_X, topPos + ARROW_Y, ARROW_U, ARROW_V, arrow, ARROW_H);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(METER_X, METER_Y, METER_W, METER_H, mouseX, mouseY))
        {
            graphics.renderTooltip(font, Component.translatable("gui.phiarcmai.love_furnace.love",
                    menu.getLove(), LoveFurnaceBlockEntity.MAX_LOVE), mouseX, mouseY);
        }
    }
}
