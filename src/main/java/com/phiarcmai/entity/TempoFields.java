package com.phiarcmai.entity;

import com.phiarcmai.PhiArcMai;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Tempo fields opened by Tempo Prisms. A field catches mobs and projectiles for 4 seconds.
 * Each caught thing crawls at 15% speed for 2 seconds, then bursts out:
 * projectiles fly on at 3 times their old speed, mobs are flung away from the center.
 * Players are never caught. Fields are short-lived, so they are kept in memory only and not saved.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class TempoFields
{
    private static final double RADIUS = 4.0;
    private static final int CATCH_TICKS = 80;  // how long the field catches new things
    private static final int SLOW_TICKS = 40;   // how long each caught thing is slowed
    private static final double SLOW_FACTOR = 0.15;
    private static final double BURST_FACTOR = 3.0;
    private static final Vector3f FIELD_COLOR = new Vector3f(0.55F, 0.85F, 1.0F);

    private static final List<Field> FIELDS = new ArrayList<>();

    private TempoFields()
    {
    }

    public static void open(ServerLevel level, Vec3 center)
    {
        FIELDS.add(new Field(level, center));
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    // Runs once per server tick, after every world has ticked.
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || FIELDS.isEmpty())
        {
            return;
        }
        FIELDS.removeIf(Field::tick); // tick() returns true when the field is finished
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event)
    {
        FIELDS.clear();
    }

    // What a field remembers about one caught entity.
    private record Caught(Vec3 velocity, int caughtAt, boolean hadNoGravity)
    {
    }

    private static final class Field
    {
        private final ServerLevel level;
        private final Vec3 center;
        private final Map<Integer, Caught> caught = new HashMap<>();
        private int age;

        private Field(ServerLevel level, Vec3 center)
        {
            this.level = level;
            this.center = center;
        }

        private boolean tick()
        {
            age++;
            if (age <= CATCH_TICKS)
            {
                catchNewEntities();
                if (age % 4 == 0)
                {
                    drawRing();
                }
            }

            Iterator<Map.Entry<Integer, Caught>> it = caught.entrySet().iterator();
            while (it.hasNext())
            {
                Map.Entry<Integer, Caught> entry = it.next();
                Entity entity = level.getEntity(entry.getKey());
                if (entity == null || entity.isRemoved())
                {
                    it.remove();
                    continue;
                }
                Caught info = entry.getValue();
                if (age - info.caughtAt() < SLOW_TICKS)
                {
                    slow(entity, info);
                }
                else
                {
                    burst(entity, info);
                    it.remove();
                }
            }
            return age > CATCH_TICKS && caught.isEmpty();
        }

        private void catchNewEntities()
        {
            AABB box = new AABB(center, center).inflate(RADIUS);
            for (Entity entity : level.getEntities((Entity) null, box, TempoFields::canCatch))
            {
                if (entity.position().distanceToSqr(center) <= RADIUS * RADIUS && !caught.containsKey(entity.getId()))
                {
                    caught.put(entity.getId(), new Caught(entity.getDeltaMovement(), age, entity.isNoGravity()));
                }
            }
        }

        private void slow(Entity entity, Caught info)
        {
            if (entity instanceof Projectile)
            {
                // Projectiles hang in the air, drifting at a fraction of their old speed.
                entity.setNoGravity(true);
                entity.setDeltaMovement(info.velocity().scale(SLOW_FACTOR));
            }
            else
            {
                entity.setDeltaMovement(entity.getDeltaMovement().scale(SLOW_FACTOR));
                if (entity instanceof LivingEntity living)
                {
                    // Velocity alone doesn't stop walking mobs, so add strong Slowness too.
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 5, false, false));
                }
            }
            entity.hasImpulse = true; // send the new velocity to clients now
            if ((age + entity.getId()) % 5 == 0)
            {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY(0.5), entity.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
            }
        }

        private void burst(Entity entity, Caught info)
        {
            if (entity instanceof Projectile)
            {
                Vec3 velocity = info.velocity().scale(BURST_FACTOR);
                entity.setNoGravity(info.hadNoGravity());
                entity.setDeltaMovement(velocity);
                if (entity instanceof AbstractHurtingProjectile fireball)
                {
                    // Fireballs also accelerate by their "power" every tick.
                    fireball.xPower *= BURST_FACTOR;
                    fireball.yPower *= BURST_FACTOR;
                    fireball.zPower *= BURST_FACTOR;
                }
            }
            else
            {
                if (entity instanceof LivingEntity living)
                {
                    living.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                }
                Vec3 away = entity.position().subtract(center).multiply(1.0, 0.0, 1.0);
                if (away.lengthSqr() < 1.0E-4)
                {
                    away = new Vec3(level.random.nextDouble() - 0.5, 0.0, level.random.nextDouble() - 0.5);
                }
                away = away.normalize();
                entity.setDeltaMovement(away.x * 1.6, 0.55, away.z * 1.6);
                entity.hurtMarked = true;
            }
            entity.hasImpulse = true;
            level.sendParticles(ParticleTypes.CRIT, entity.getX(), entity.getY(0.5), entity.getZ(), 8, 0.2, 0.2, 0.2, 0.4);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 0.6F, 1.4F);
        }

        private void drawRing()
        {
            DustParticleOptions dust = new DustParticleOptions(FIELD_COLOR, 1.0F);
            for (int i = 0; i < 24; i++)
            {
                double angle = Math.PI * 2 * i / 24 + age * 0.05;
                level.sendParticles(dust, center.x + Math.cos(angle) * RADIUS, center.y + 0.2, center.z + Math.sin(angle) * RADIUS,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    // Which entities a field can catch: living things that aren't players, and moving projectiles.
    private static boolean canCatch(Entity entity)
    {
        if (!entity.isAlive() || entity instanceof Player || entity instanceof TempoPrismEntity)
        {
            return false;
        }
        if (entity instanceof Projectile)
        {
            return entity.getDeltaMovement().lengthSqr() > 0.0025;
        }
        return entity instanceof LivingEntity;
    }
}
