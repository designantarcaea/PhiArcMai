package com.phiarcmai.ability;

import com.phiarcmai.Config;
import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.ModItems;
import com.phiarcmai.network.DashCooldownPacket;
import com.phiarcmai.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

/**
 * The dash, decided on the server: needs Ruby Boots, has a cooldown, costs hunger.
 * The last dash time is kept in the player's persistent data (an NBT tag Forge gives every entity).
 */
public final class DashAbility
{
    private static final String LAST_DASH_KEY = PhiArcMai.MODID + ":last_dash";
    private static final double DASH_SPEED = 1.6;

    private DashAbility()
    {
    }

    public static void tryDash(ServerPlayer player)
    {
        if (!player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.RUBY_BOOTS.get()))
        {
            player.displayClientMessage(Component.translatable("message.phiarcmai.dash.need_boots").withStyle(ChatFormatting.RED), true);
            return;
        }

        long now = player.level().getGameTime();
        int cooldown = Config.DASH_COOLDOWN_TICKS.get();
        CompoundTag data = player.getPersistentData();
        if (data.contains(LAST_DASH_KEY) && now - data.getLong(LAST_DASH_KEY) < cooldown)
        {
            return; // still cooling down
        }
        if (!player.isCreative() && player.getFoodData().getFoodLevel() <= 6)
        {
            player.displayClientMessage(Component.translatable("message.phiarcmai.dash.too_hungry").withStyle(ChatFormatting.RED), true);
            return;
        }

        // Dash along the ground in the direction the player is looking.
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4)
        {
            return; // looking straight up or down
        }
        Vec3 push = flat.normalize().scale(DASH_SPEED);
        player.setDeltaMovement(push.x, 0.25, push.z);
        player.hurtMarked = true; // sends the new motion to the player's client; players move themselves

        data.putLong(LAST_DASH_KEY, now);
        player.causeFoodExhaustion(1.5F);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.6F, 1.6F);
        player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY() + 0.2, player.getZ(), 12, 0.3, 0.1, 0.3, 0.02);

        // Tell this player's client about the cooldown so it can draw the HUD bar.
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new DashCooldownPacket(cooldown));
    }
}
