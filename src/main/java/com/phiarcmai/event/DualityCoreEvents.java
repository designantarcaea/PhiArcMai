package com.phiarcmai.event;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.DualityCoreItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * The Duality Core's two modes. DualityCoreItem.activeMode() tells which one a player has:
 * FALSE = Soft Light, TRUE = Lingering Dark, null = no core.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class DualityCoreEvents
{
    private DualityCoreEvents()
    {
    }

    // Damage taken and dealt.
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event)
    {
        float amount = event.getAmount();
        if (event.getEntity() instanceof Player victim)
        {
            Boolean dark = DualityCoreItem.activeMode(victim);
            if (dark != null)
            {
                amount *= dark ? 1.25F : 0.8F;
            }
        }
        if (event.getSource().getEntity() instanceof Player attacker && Boolean.TRUE.equals(DualityCoreItem.activeMode(attacker)))
        {
            amount *= 1.25F;
        }
        event.setAmount(amount);
    }

    // Dark mode heals half as much, from any source.
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event)
    {
        if (event.getEntity() instanceof Player player && Boolean.TRUE.equals(DualityCoreItem.activeMode(player)))
        {
            event.setAmount(event.getAmount() * 0.5F);
        }
    }

    // Light mode: fall gently. Checked 4 times a second on the server.
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide() || player.tickCount % 5 != 0)
        {
            return;
        }
        if (!player.onGround() && !player.isFallFlying() && player.fallDistance > 3.0F
                && Boolean.FALSE.equals(DualityCoreItem.activeMode(player)))
        {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false, true));
        }
    }

    // Mob drops: halved (rounded up) in light mode, doubled in dark mode. Players' own drops are never changed.
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event)
    {
        if (event.getEntity() instanceof Player || !(event.getSource().getEntity() instanceof Player killer))
        {
            return;
        }
        Boolean dark = DualityCoreItem.activeMode(killer);
        if (dark == null)
        {
            return;
        }
        if (dark)
        {
            List<ItemEntity> extra = new ArrayList<>();
            for (ItemEntity drop : event.getDrops())
            {
                ItemStack copy = drop.getItem().copy();
                extra.add(new ItemEntity(drop.level(), drop.getX(), drop.getY(), drop.getZ(), copy));
            }
            event.getDrops().addAll(extra);
        }
        else
        {
            for (ItemEntity drop : event.getDrops())
            {
                ItemStack stack = drop.getItem();
                stack.setCount((stack.getCount() + 1) / 2);
            }
        }
    }

    // Dark mode doubles experience from mobs.
    @SubscribeEvent
    public static void onExperience(LivingExperienceDropEvent event)
    {
        if (event.getAttackingPlayer() != null && !(event.getEntity() instanceof Player)
                && Boolean.TRUE.equals(DualityCoreItem.activeMode(event.getAttackingPlayer())))
        {
            event.setDroppedExperience(event.getDroppedExperience() * 2);
        }
    }
}
