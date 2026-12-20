package com.phiarcmai.event;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.WhiteGloveItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the White Glove does:
 * bats back projectiles that hit you from the front, breaks glass faster,
 * and, once worn, sometimes lets the weapon in your other hand slip out.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class GloveEvents
{
    private static final float FUMBLE_CHANCE = 0.08F;

    private GloveEvents()
    {
    }

    // Fired when a projectile is about to hit something.
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event)
    {
        Projectile projectile = event.getProjectile();
        if (projectile.level().isClientSide()
                || !(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof Player player))
        {
            return;
        }
        InteractionHand hand = WhiteGloveItem.gloveHand(player);
        if (hand == null)
        {
            return;
        }
        ItemStack glove = player.getItemInHand(hand);
        Vec3 look = player.getLookAngle();
        Vec3 velocity = projectile.getDeltaMovement();
        if (velocity.dot(look) > 0 || player.getCooldowns().isOnCooldown(glove.getItem()))
        {
            return; // only things flying at your front, and not twice in a row
        }

        // Send it back where the player looks, from just in front of their face, a little faster.
        double speed = Math.max(velocity.length() * 1.2, 1.0);
        Vec3 out = look.scale(speed);
        Vec3 start = player.getEyePosition().add(look.scale(1.2));
        projectile.setPos(start.x, start.y - projectile.getBbHeight() / 2, start.z);
        projectile.setDeltaMovement(out);
        if (projectile instanceof AbstractHurtingProjectile fireball)
        {
            fireball.xPower = out.x * 0.1;
            fireball.yPower = out.y * 0.1;
            fireball.zPower = out.z * 0.1;
        }
        projectile.setOwner(player);
        projectile.hasImpulse = true;
        // The projectile ignores the player this time instead of hitting them.
        event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);

        player.swing(hand, true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0F, 1.4F);
        player.getCooldowns().addCooldown(glove.getItem(), 4);
        glove.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
    }

    // Fired while a player is breaking a block, to decide how fast it goes.
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event)
    {
        if (WhiteGloveItem.gloveHand(event.getEntity()) != null
                && (event.getState().is(Tags.Blocks.GLASS) || event.getState().is(Tags.Blocks.GLASS_PANES)))
        {
            event.setNewSpeed(event.getNewSpeed() * 4.0F);
        }
    }

    // A worn glove in the off hand: attacking may fling the main-hand weapon away.
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event)
    {
        Player player = event.getEntity();
        ItemStack glove = player.getOffhandItem();
        ItemStack weapon = player.getMainHandItem();
        if (player.level().isClientSide() || !(glove.getItem() instanceof WhiteGloveItem)
                || !WhiteGloveItem.isWorn(glove) || weapon.isEmpty()
                || player.getRandom().nextFloat() >= FUMBLE_CHANCE)
        {
            return;
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.drop(weapon, false, true); // thrown forward, like pressing Q
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 1.0F, 0.6F);
        player.displayClientMessage(Component.translatable("message.phiarcmai.white_glove.slip").withStyle(ChatFormatting.RED), true);
        event.setCanceled(true); // the swing misses
    }
}
