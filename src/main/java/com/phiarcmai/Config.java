package com.phiarcmai;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Settings players can change in run/config/phiarcmai-common.toml (or config/ in a normal install).
 * Read a value with .get(), for example Config.WAND_COOLDOWN_TICKS.get().
 */
public final class Config
{
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue WAND_SPEED_SECONDS = BUILDER
            .comment("How many seconds of Speed II the Ruby Wand gives")
            .defineInRange("wandSpeedSeconds", 10, 1, 600);

    public static final ForgeConfigSpec.IntValue WAND_COOLDOWN_TICKS = BUILDER
            .comment("How long before the Ruby Wand can be used again, in ticks (20 ticks = 1 second)")
            .defineInRange("wandCooldownTicks", 40, 0, 72000);

    public static final ForgeConfigSpec.BooleanValue WELCOME_MESSAGE = BUILDER
            .comment("Whether players get a welcome message when they join a world")
            .define("welcomeMessage", true);

    public static final ForgeConfigSpec.IntValue DASH_COOLDOWN_TICKS = BUILDER
            .comment("Ticks between dashes with Ruby Boots (20 ticks = 1 second)")
            .defineInRange("dashCooldownTicks", 40, 0, 1200);

    public static final ForgeConfigSpec.IntValue GROWTH_TOTEM_INTERVAL = BUILDER
            .comment("Ticks between Growth Totem pulses; each pulse gives 4 random nearby crops or saplings a growth tick")
            .defineInRange("growthTotemInterval", 40, 1, 12000);

    public static final ForgeConfigSpec.IntValue GROWTH_TOTEM_RADIUS = BUILDER
            .comment("How far the Growth Totem reaches sideways, in blocks")
            .defineInRange("growthTotemRadius", 4, 1, 16);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private Config()
    {
    }
}
