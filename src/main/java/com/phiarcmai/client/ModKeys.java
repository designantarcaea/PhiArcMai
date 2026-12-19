package com.phiarcmai.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * Key bindings. Players can change them in Options > Controls > Key Binds, under "PhiArcMai".
 * Client-only: a dedicated server has no keyboard and no KeyMapping class.
 */
public final class ModKeys
{
    public static final String CATEGORY = "key.categories.phiarcmai";

    // IN_GAME: only works while playing, not while typing in chat or a menu.
    public static final KeyMapping DASH = new KeyMapping("key.phiarcmai.dash",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    private ModKeys()
    {
    }
}
