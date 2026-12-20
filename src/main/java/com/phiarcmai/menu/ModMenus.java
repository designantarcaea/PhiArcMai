package com.phiarcmai.menu;

import com.phiarcmai.PhiArcMai;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Menu types: the server-side half of a block's screen. The client-side screen for each is
 * registered in client/ClientModEvents.java.
 */
public final class ModMenus
{
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, PhiArcMai.MODID);

    public static final RegistryObject<MenuType<LoveFurnaceMenu>> LOVE_FURNACE = MENUS.register("love_furnace",
            () -> new MenuType<>(LoveFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        MENUS.register(modEventBus);
    }
}
