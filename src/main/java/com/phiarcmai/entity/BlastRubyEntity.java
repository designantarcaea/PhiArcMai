package com.phiarcmai.entity;

import com.phiarcmai.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * The flying Blast Ruby. ThrowableItemProjectile handles flight and gravity, and
 * the client draws it with ThrownItemRenderer (registered in client/ClientModEvents.java).
 */
public class BlastRubyEntity extends ThrowableItemProjectile
{
    // Used by the EntityType (for example when a saved world loads the entity).
    public BlastRubyEntity(EntityType<? extends BlastRubyEntity> type, Level level)
    {
        super(type, level);
    }

    // Used when a player throws one.
    public BlastRubyEntity(Level level, LivingEntity thrower)
    {
        super(ModEntities.BLAST_RUBY.get(), thrower, level);
    }

    @Override
    protected Item getDefaultItem()
    {
        return ModItems.BLAST_RUBY.get();
    }

    // Called when it hits a block or an entity.
    @Override
    protected void onHit(HitResult result)
    {
        super.onHit(result);
        if (!level().isClientSide())
        {
            // ExplosionInteraction.NONE: hurts and pushes entities but never breaks blocks.
            level().explode(this, getX(), getY(), getZ(), 2.0F, Level.ExplosionInteraction.NONE);
            discard();
        }
    }
}
