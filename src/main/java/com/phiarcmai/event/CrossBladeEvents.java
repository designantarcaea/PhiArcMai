package com.phiarcmai.event;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.CrossBladeItem;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Cross Blades combos. With the azure blade in the main hand and the crimson blade in the off hand,
 * left-click attacks with the main hand and right-click on an enemy attacks with the off hand.
 * Alternating hands builds a combo: faster attacks, and from 3 hits on, a two-colored slash that also
 * hits enemies in front. Using the same hand twice in a row makes the blades clash: the hit misses
 * and the combo resets.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class CrossBladeEvents
{
    private static final int COMBO_TIMEOUT = 40;   // ticks without a hit before the combo ends
    private static final int OFFHAND_COOLDOWN = 8; // ticks between off-hand hits
    private static final int MAX_COMBO = 8;
    private static final UUID SPEED_MODIFIER = UUID.fromString("6f1b3e0e-5f0b-4c39-9a52-2d7d6c1f4e11");
    private static final DustParticleOptions AZURE = new DustParticleOptions(new Vector3f(0.25F, 0.55F, 1.0F), 1.2F);
    private static final DustParticleOptions CRIMSON = new DustParticleOptions(new Vector3f(1.0F, 0.2F, 0.3F), 1.2F);

    private static final class Combo
    {
        int count;
        InteractionHand lastHand;
        int lastHitTick;
        int lastOffhandTick = -100;
    }

    private static final Map<UUID, Combo> COMBOS = new HashMap<>();

    private CrossBladeEvents()
    {
    }

    // Left click with the azure blade.
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event)
    {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !CrossBladeItem.holdsPair(player) || !(event.getTarget() instanceof LivingEntity target))
        {
            return;
        }
        if (!registerHit(player, InteractionHand.MAIN_HAND, target))
        {
            event.setCanceled(true);
        }
    }

    // Right click on an entity. Fires on both sides: the client swings the off-hand arm, the server does the hit.
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event)
    {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.OFF_HAND || !CrossBladeItem.holdsPair(player)
                || !(event.getTarget() instanceof LivingEntity target) || !target.isAttackable())
        {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (player.level().isClientSide())
        {
            return;
        }

        Combo combo = COMBOS.computeIfAbsent(player.getUUID(), k -> new Combo());
        if (player.tickCount - combo.lastOffhandTick < OFFHAND_COOLDOWN)
        {
            event.setCancellationResult(InteractionResult.CONSUME);
            return;
        }
        combo.lastOffhandTick = player.tickCount;
        if (registerHit(player, InteractionHand.OFF_HAND, target))
        {
            float damage = ((CrossBladeItem) player.getOffhandItem().getItem()).getDamage() + 1.0F;
            target.hurt(player.damageSources().playerAttack(player), damage);
            float yaw = player.getYRot() * ((float) Math.PI / 180F);
            target.knockback(0.3, Math.sin(yaw), -Math.cos(yaw));
            player.getOffhandItem().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.OFF_HAND));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
    }

    /**
     * Records a hit with one hand. Returns false if it was the same hand as last time (a clash):
     * the combo resets and the hit should not land.
     */
    private static boolean registerHit(Player player, InteractionHand hand, LivingEntity target)
    {
        Combo combo = COMBOS.computeIfAbsent(player.getUUID(), k -> new Combo());
        boolean active = player.tickCount - combo.lastHitTick <= COMBO_TIMEOUT && combo.lastHand != null;

        if (active && combo.lastHand == hand)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.3F, 2.0F);
            resetCombo(player, combo);
            player.resetAttackStrengthTicker();
            return false;
        }

        combo.count = active ? Math.min(combo.count + 1, MAX_COMBO) : 1;
        combo.lastHand = hand;
        combo.lastHitTick = player.tickCount;
        // Alternating hits land at full force, ignoring the usual half second of hit protection.
        target.invulnerableTime = 0;
        setSpeedBonus(player, combo.count);
        if (combo.count >= 3)
        {
            slash(player, target, hand);
        }
        return true;
    }

    // A two-colored arc in front of the player that also hurts other enemies in it.
    private static void slash(Player player, LivingEntity mainTarget, InteractionHand hand)
    {
        ServerLevel level = (ServerLevel) player.level();
        Vec3 look = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        Vec3 side = new Vec3(-look.z, 0.0, look.x);
        Vec3 origin = player.position().add(0.0, player.getBbHeight() * 0.6, 0.0);
        DustParticleOptions first = hand == InteractionHand.MAIN_HAND ? AZURE : CRIMSON;
        DustParticleOptions second = hand == InteractionHand.MAIN_HAND ? CRIMSON : AZURE;
        for (int i = -6; i <= 6; i++)
        {
            double t = i / 6.0;
            Vec3 point = origin.add(look.scale(2.2 - Math.abs(t) * 0.8)).add(side.scale(t * 1.8));
            level.sendParticles(i % 2 == 0 ? first : second, point.x, point.y + t * 0.3, point.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.3F);

        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(3.5, 1.0, 3.5),
                e -> e != player && e != mainTarget && e.isAlive() && e.isAttackable() && !player.isAlliedTo(e)))
        {
            Vec3 toOther = other.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
            if (toOther.lengthSqr() > 1.0E-4 && toOther.normalize().dot(look) > 0.5)
            {
                other.hurt(player.damageSources().playerAttack(player), 2.0F);
            }
        }
    }

    private static void setSpeedBonus(Player player, int combo)
    {
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed == null)
        {
            return;
        }
        speed.removeModifier(SPEED_MODIFIER);
        if (combo > 1)
        {
            speed.addTransientModifier(new AttributeModifier(SPEED_MODIFIER, "Cross Blades combo",
                    0.25 * (combo - 1), AttributeModifier.Operation.ADDITION));
        }
    }

    private static void resetCombo(Player player, Combo combo)
    {
        combo.count = 0;
        combo.lastHand = null;
        setSpeedBonus(player, 0);
    }

    // End the combo after a pause, or when the blades are put away.
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide())
        {
            return;
        }
        Combo combo = COMBOS.get(player.getUUID());
        if (combo != null && combo.count > 0
                && (player.tickCount - combo.lastHitTick > COMBO_TIMEOUT || !CrossBladeItem.holdsPair(player)))
        {
            resetCombo(player, combo);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event)
    {
        Combo combo = COMBOS.remove(event.getEntity().getUUID());
        if (combo != null)
        {
            setSpeedBonus(event.getEntity(), 0);
        }
    }
}
