package com.phiarcmai.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Recall Shard: a one-use "go back" item.
 * <ul>
 *   <li>Right-click a blank shard to make it remember where you stand (dimension, position and facing).</li>
 *   <li>Hold right-click on a remembering shard for 1.5 seconds to crush it and teleport back there,
 *       even from another dimension. The shard is used up.</li>
 *   <li>Sneak + right-click makes a shard remember the current spot instead.</li>
 * </ul>
 * The remembered place is stored in the item's NBT, so it survives in chests and across restarts.
 */
public class RecallShardItem extends Item
{
    private static final String TAG = "RecallPos";
    private static final int CRUSH_TICKS = 30; // 1.5 seconds of holding right-click
    private static final int COOLDOWN_TICKS = 20; // stops crushing a second shard straight away

    public RecallShardItem(Properties properties)
    {
        super(properties);
    }

    public static boolean remembers(ItemStack stack)
    {
        return stack.getTagElement(TAG) != null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        if (!remembers(stack) || player.isShiftKeyDown())
        {
            if (!level.isClientSide())
            {
                remember(stack, player);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        // Start "using" the item, like drawing a bow. finishUsingItem() runs if the player
        // keeps holding right-click until getUseDuration() ticks have passed.
        player.startUsingItem(hand);
        if (!level.isClientSide())
        {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.consume(stack);
    }

    // Writes the player's current place into one shard. In a stack, one shard is split off,
    // because shards that remember different places must not stack together.
    private static void remember(ItemStack stack, Player player)
    {
        CompoundTag pos = new CompoundTag();
        pos.putString("Dim", player.level().dimension().location().toString());
        pos.putDouble("X", player.getX());
        pos.putDouble("Y", player.getY());
        pos.putDouble("Z", player.getZ());
        pos.putFloat("Yaw", player.getYRot());
        pos.putFloat("Pitch", player.getXRot());

        if (stack.getCount() == 1)
        {
            stack.addTagElement(TAG, pos);
        }
        else
        {
            ItemStack single = stack.copyWithCount(1);
            single.addTagElement(TAG, pos);
            if (!player.getAbilities().instabuild)
            {
                stack.shrink(1);
            }
            if (!player.getInventory().add(single))
            {
                player.drop(single, false);
            }
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.5F);
        player.displayClientMessage(Component.translatable("message.phiarcmai.recall_shard.remembered")
                .withStyle(ChatFormatting.AQUA), true);
    }

    // Runs every tick while right-click is held. Sparkles spiral in toward the player.
    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks)
    {
        if (level.isClientSide() && remainingTicks % 2 == 0)
        {
            double angle = remainingTicks * 0.6;
            double radius = 0.3 + (double) remainingTicks / CRUSH_TICKS; // shrinks from 1.3 to 0.3
            level.addParticle(ParticleTypes.END_ROD,
                    entity.getX() + Math.cos(angle) * radius, entity.getY() + 1.0, entity.getZ() + Math.sin(angle) * radius,
                    0.0, 0.02, 0.0);
        }
    }

    // Runs once when right-click has been held long enough: crush the shard and teleport.
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity)
    {
        CompoundTag pos = stack.getTagElement(TAG);
        if (level.isClientSide() || !(entity instanceof ServerPlayer player) || pos == null)
        {
            return stack;
        }

        // The place may be in another dimension. Look that dimension up on the server.
        ResourceLocation dimId = ResourceLocation.tryParse(pos.getString("Dim"));
        ServerLevel target = dimId == null ? null
                : player.server.getLevel(ResourceKey.create(Registries.DIMENSION, dimId));
        if (target == null)
        {
            player.displayClientMessage(Component.translatable("message.phiarcmai.recall_shard.lost")
                    .withStyle(ChatFormatting.RED), true);
            return stack;
        }

        double x = pos.getDouble("X");
        double y = pos.getDouble("Y");
        double z = pos.getDouble("Z");

        // Collision checks treat unloaded chunks as empty, so load the chunk first.
        // Then refuse if something has been built where the player would appear.
        target.getChunkAt(BlockPos.containing(x, y, z));
        AABB box = player.getDimensions(Pose.STANDING).makeBoundingBox(x, y, z);
        if (!target.noCollision(box))
        {
            player.displayClientMessage(Component.translatable("message.phiarcmai.recall_shard.blocked")
                    .withStyle(ChatFormatting.RED), true);
            return stack;
        }

        // The shard shatters where the player stands now.
        ServerLevel from = player.serverLevel();
        from.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack.copyWithCount(1)),
                player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.3, 0.4, 0.3, 0.08);
        from.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 1.3F);

        player.stopRiding();
        player.teleportTo(target, x, y, z, pos.getFloat("Yaw"), pos.getFloat("Pitch"));
        if (player.level() != target)
        {
            // Another mod cancelled the trip to that dimension. Keep the shard.
            return stack;
        }
        player.resetFallDistance();

        target.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + 1.0, z, 40, 0.4, 0.6, 0.4, 0.05);
        target.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 0.8F);

        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild)
        {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack)
    {
        return CRUSH_TICKS;
    }

    // The arm pose while holding right-click.
    @Override
    public UseAnim getUseAnimation(ItemStack stack)
    {
        return UseAnim.BOW;
    }

    // A shard that remembers a place shimmers like an enchanted item.
    @Override
    public boolean isFoil(ItemStack stack)
    {
        return remembers(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        CompoundTag pos = stack.getTagElement(TAG);
        if (pos == null)
        {
            tooltip.add(Component.translatable("item.phiarcmai.recall_shard.tooltip.blank").withStyle(ChatFormatting.GRAY));
        }
        else
        {
            // Vanilla dimensions get a translated name; any other dimension shows its ID.
            String dim = pos.getString("Dim");
            Component dimName = Component.translatableWithFallback("phiarcmai.dimension." + dim.replace(':', '.'), dim);
            tooltip.add(Component.translatable("item.phiarcmai.recall_shard.tooltip.place", dimName,
                    Mth.floor(pos.getDouble("X")), Mth.floor(pos.getDouble("Y")), Mth.floor(pos.getDouble("Z")))
                    .withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("item.phiarcmai.recall_shard.tooltip.use").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("item.phiarcmai.recall_shard.tooltip.rebind").withStyle(ChatFormatting.DARK_GRAY));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
