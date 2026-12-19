package com.phiarcmai.event;

import com.phiarcmai.Config;
import com.phiarcmai.PhiArcMai;
import com.phiarcmai.enchantment.ModEnchantments;
import com.phiarcmai.item.RubyArmorItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Reacts to things happening in the game. @Mod.EventBusSubscriber makes Forge call every
 * static @SubscribeEvent method here. Browse net.minecraftforge.event for the events you can use.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class ModEvents
{
    private ModEvents()
    {
    }

    // Fired on the server when a player joins a world.
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        if (Config.WELCOME_MESSAGE.get())
        {
            event.getEntity().sendSystemMessage(
                    Component.translatable("message.phiarcmai.welcome").withStyle(ChatFormatting.GOLD));
        }
    }

    // Full ruby armor set bonus: Fire Resistance while all four pieces are worn.
    // Fired twice per tick per player (START and END phase) on both sides; act once, on the server, once a second.
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide() || player.tickCount % 20 != 0)
        {
            return;
        }
        if (RubyArmorItem.isWearingFullSet(player))
        {
            // 3 seconds, refreshed every second, so it lasts exactly as long as the armor is worn.
            // The last three flags: not ambient, no particles, show the icon.
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false, true));
        }
    }

    // Lifesteal: when a living thing hits something in melee with a Lifesteal weapon, it heals.
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event)
    {
        // getEntity() is who caused the damage; getDirectEntity() is what touched the target.
        // Requiring them to be the same skips arrows and other projectiles.
        if (event.getSource().getEntity() instanceof LivingEntity attacker && event.getSource().getDirectEntity() == attacker)
        {
            int level = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.LIFESTEAL.get(), attacker.getMainHandItem());
            if (level > 0)
            {
                attacker.heal(event.getAmount() * 0.1F * level);
            }
        }
    }
}
