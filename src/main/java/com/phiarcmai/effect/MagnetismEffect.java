package com.phiarcmai.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Magnetism: pulls nearby dropped items and experience orbs toward you.
 * Range is 6 blocks, plus 3 per extra level.
 */
public class MagnetismEffect extends MobEffect
{
    public MagnetismEffect()
    {
        // BENEFICIAL = shown as a good effect. The number is the particle and potion color (ruby red).
        super(MobEffectCategory.BENEFICIAL, 0xC8243A);
    }

    // Return true to run applyEffectTick every tick. (Poison, for comparison, only ticks every 25 ticks.)
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier)
    {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier)
    {
        if (entity.level().isClientSide())
        {
            return;
        }
        double range = 6.0 + amplifier * 3.0;
        AABB area = entity.getBoundingBox().inflate(range);
        Vec3 target = entity.position().add(0.0, entity.getBbHeight() / 2.0, 0.0);

        // Skip items with a pickup delay, such as ones the player just threw away.
        for (ItemEntity item : entity.level().getEntitiesOfClass(ItemEntity.class, area, i -> i.isAlive() && !i.hasPickUpDelay()))
        {
            pull(item, target);
        }
        for (ExperienceOrb orb : entity.level().getEntitiesOfClass(ExperienceOrb.class, area, Entity::isAlive))
        {
            pull(orb, target);
        }
    }

    private static void pull(Entity entity, Vec3 target)
    {
        Vec3 toTarget = target.subtract(entity.position());
        if (toTarget.lengthSqr() < 0.25)
        {
            return;
        }
        entity.setDeltaMovement(entity.getDeltaMovement().scale(0.6).add(toTarget.normalize().scale(0.3)));
        entity.hasImpulse = true; // send the new motion to clients right away
    }
}
