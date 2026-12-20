package com.phiarcmai.event;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.ResonanceHammerItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Resonance Hammer timing. After a hit, a gold ring shrinks around the target while the hammer
 * recharges (the vanilla attack cooldown). When it is fully charged the ring flashes and a bell rings:
 * hitting within WINDOW ticks of that is a Perfect Strike (1.5x damage, big knockback, double drops on a kill).
 * Spamming before it is nearly charged only gives a dull thud.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class HammerEvents
{
    private static final int WINDOW = 6;
    private static final String PERFECT_TAG = "phiarcmai.perfect_strike";
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.82F, 0.2F), 1.0F);

    // Per player: the tick count when the hammer became fully charged, and the last target's entity id.
    private static final Map<UUID, Integer> FULL_SINCE = new HashMap<>();
    private static final Map<UUID, Integer> RING_TARGET = new HashMap<>();
    // Per player: the tick count of a Perfect Strike that is about to deal its damage.
    private static final Map<UUID, Integer> PERFECT_AT = new HashMap<>();

    private HammerEvents()
    {
    }

    private static boolean holdsHammer(Player player)
    {
        return player.getMainHandItem().getItem() instanceof ResonanceHammerItem;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player))
        {
            return;
        }
        UUID id = player.getUUID();
        if (!holdsHammer(player))
        {
            FULL_SINCE.remove(id);
            RING_TARGET.remove(id);
            return;
        }

        float charge = player.getAttackStrengthScale(0.0F);
        boolean justFull = false;
        if (charge < 1.0F)
        {
            FULL_SINCE.remove(id);
        }
        else if (!FULL_SINCE.containsKey(id))
        {
            FULL_SINCE.put(id, player.tickCount);
            justFull = true;
        }

        Integer targetId = RING_TARGET.get(id);
        Entity target = targetId == null ? null : player.level().getEntity(targetId);
        if (!(target instanceof LivingEntity) || !target.isAlive() || target.distanceToSqr(player) > 16 * 16)
        {
            RING_TARGET.remove(id);
            return;
        }
        ServerLevel level = player.serverLevel();
        if (charge < 1.0F && player.tickCount % 2 == 0)
        {
            // The ring shrinks from 2 blocks wide to the target's size as the hammer charges.
            drawRing(level, target, 0.4 + 1.6 * (1.0 - charge), GOLD);
        }
        else if (justFull)
        {
            drawRing(level, target, 0.4, ParticleTypes.END_ROD);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.6F, 2.0F);
        }
    }

    private static void drawRing(ServerLevel level, Entity target, double radius, net.minecraft.core.particles.ParticleOptions particle)
    {
        double y = target.getY(0.5);
        for (int i = 0; i < 16; i++)
        {
            double angle = Math.PI * 2 * i / 16;
            level.sendParticles(particle, target.getX() + Math.cos(angle) * radius, y, target.getZ() + Math.sin(angle) * radius,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    // Fired before the attack happens, while the attack cooldown still shows how charged the swing is.
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event)
    {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !holdsHammer(player) || !(event.getTarget() instanceof LivingEntity))
        {
            return;
        }
        UUID id = player.getUUID();
        float charge = player.getAttackStrengthScale(0.5F);
        Integer fullSince = FULL_SINCE.get(id);
        RING_TARGET.put(id, event.getTarget().getId());

        if (charge >= 1.0F && fullSince != null && player.tickCount - fullSince <= WINDOW)
        {
            PERFECT_AT.put(id, player.tickCount);
        }
        else if (charge < 0.9F)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.PLAYERS, 1.0F, 0.5F);
        }
    }

    // The Perfect Strike lands: more damage, a burst, a bell, a big shove.
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event)
    {
        if (!(event.getSource().getEntity() instanceof Player player) || event.getSource().getDirectEntity() != player)
        {
            return;
        }
        Integer perfectAt = PERFECT_AT.remove(player.getUUID());
        if (perfectAt == null || perfectAt != player.tickCount)
        {
            return;
        }
        LivingEntity target = event.getEntity();
        event.setAmount(event.getAmount() * 1.5F);

        ServerLevel level = (ServerLevel) player.level();
        level.sendParticles(GOLD, target.getX(), target.getY(0.5), target.getZ(), 30, 0.5, 0.5, 0.5, 0.0);
        level.sendParticles(ParticleTypes.FIREWORK, target.getX(), target.getY(0.5), target.getZ(), 12, 0.2, 0.2, 0.2, 0.2);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.2F, 1.5F);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 1.0F);
        float yaw = player.getYRot() * Mth.DEG_TO_RAD;
        target.knockback(1.5, Mth.sin(yaw), -Mth.cos(yaw));
        target.getPersistentData().putLong(PERFECT_TAG, level.getGameTime());
        player.displayClientMessage(Component.translatable("message.phiarcmai.resonance_hammer.perfect")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }

    // Killed by a Perfect Strike this very tick: double the drops.
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event)
    {
        LivingEntity dead = event.getEntity();
        if (dead instanceof Player || dead.getPersistentData().getLong(PERFECT_TAG) != dead.level().getGameTime())
        {
            return;
        }
        List<ItemEntity> extra = new ArrayList<>();
        for (ItemEntity drop : event.getDrops())
        {
            extra.add(new ItemEntity(drop.level(), drop.getX(), drop.getY(), drop.getZ(), drop.getItem().copy()));
        }
        event.getDrops().addAll(extra);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event)
    {
        UUID id = event.getEntity().getUUID();
        FULL_SINCE.remove(id);
        RING_TARGET.remove(id);
        PERFECT_AT.remove(id);
    }
}
