package com.phiarcmai.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Duality Core: works from anywhere in your inventory. Right-click to switch between two modes.
 * <ul>
 *   <li>Soft Light: take less damage, fall slowly, but mob drops are halved.</li>
 *   <li>Lingering Dark: deal and take more damage, heal half as much, but mob drops and experience are doubled.</li>
 * </ul>
 * The mode is a boolean in the item's NBT. The effects are in event/DualityCoreEvents.java.
 */
public class DualityCoreItem extends Item
{
    private static final String TAG_DARK = "Dark";

    public DualityCoreItem(Properties properties)
    {
        super(properties);
    }

    public static boolean isDark(ItemStack stack)
    {
        return stack.getTag() != null && stack.getTag().getBoolean(TAG_DARK);
    }

    /**
     * The mode of the first Duality Core the player carries: TRUE for dark, FALSE for light,
     * null when they carry none.
     */
    @Nullable
    public static Boolean activeMode(Player player)
    {
        if (player.getOffhandItem().getItem() instanceof DualityCoreItem)
        {
            return isDark(player.getOffhandItem());
        }
        for (ItemStack stack : player.getInventory().items)
        {
            if (stack.getItem() instanceof DualityCoreItem)
            {
                return isDark(stack);
            }
        }
        return null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide())
        {
            boolean dark = !isDark(stack);
            stack.getOrCreateTag().putBoolean(TAG_DARK, dark);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    dark ? SoundEvents.RESPAWN_ANCHOR_DEPLETE.value() : SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 1.0F, dark ? 0.8F : 1.6F);
            player.displayClientMessage(Component.translatable(dark
                    ? "message.phiarcmai.duality_core.dark" : "message.phiarcmai.duality_core.light")
                    .withStyle(dark ? ChatFormatting.DARK_PURPLE : ChatFormatting.AQUA), true);
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        if (isDark(stack))
        {
            tooltip.add(Component.translatable("item.phiarcmai.duality_core.mode.dark").withStyle(ChatFormatting.DARK_PURPLE));
            tooltip.add(Component.translatable("item.phiarcmai.duality_core.tooltip.dark").withStyle(ChatFormatting.GRAY));
        }
        else
        {
            tooltip.add(Component.translatable("item.phiarcmai.duality_core.mode.light").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("item.phiarcmai.duality_core.tooltip.light").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("item.phiarcmai.duality_core.tooltip.switch").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
