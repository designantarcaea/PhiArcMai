package com.phiarcmai.item;

import com.phiarcmai.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Right-click to get Speed II for a few seconds. Each use costs 1 durability and starts a cooldown.
 * The effect length and cooldown come from Config.
 */
public class RubyWandItem extends Item
{
    public RubyWandItem(Properties properties)
    {
        super(properties);
    }

    // Called when the player right-clicks with this item in hand (not aimed at a block).
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        // use() runs on both the client and the server. Change the game only on the server;
        // the server sends the results (effect, sound, durability, cooldown) to the client.
        if (!level.isClientSide())
        {
            int ticks = Config.WAND_SPEED_SECONDS.get() * 20;
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1)); // amplifier 1 = level II

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);

            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.getCooldowns().addCooldown(this, Config.WAND_COOLDOWN_TICKS.get());
        }

        // sidedSuccess swings the arm on the client and reports success on the server.
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    // Adds a line under the item's name when you hover over it in an inventory.
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.phiarcmai.ruby_wand.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
