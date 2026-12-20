package com.phiarcmai.entity;

import com.phiarcmai.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * The flying Tempo Prism. When it hits something it opens a tempo field there and disappears.
 */
public class TempoPrismEntity extends ThrowableItemProjectile
{
    public TempoPrismEntity(EntityType<? extends TempoPrismEntity> type, Level level)
    {
        super(type, level);
    }

    public TempoPrismEntity(Level level, LivingEntity thrower)
    {
        super(ModEntities.TEMPO_PRISM.get(), thrower, level);
    }

    @Override
    protected Item getDefaultItem()
    {
        return ModItems.TEMPO_PRISM.get();
    }

    @Override
    protected void onHit(HitResult result)
    {
        super.onHit(result);
        if (level() instanceof ServerLevel server)
        {
            TempoFields.open(server, result.getLocation());
            discard();
        }
    }
}
