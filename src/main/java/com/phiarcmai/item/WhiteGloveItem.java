package com.phiarcmai.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Anti-slip White Glove. Hold it in either hand to bat projectiles back and to break glass faster.
 * Once three quarters of its durability is gone it is "worn": the weapon in your other hand may slip out.
 * A Washing Machine washes it back to full durability.
 * The behavior lives in event/GloveEvents.java; this class only answers questions about the item.
 */
public class WhiteGloveItem extends Item
{
    public WhiteGloveItem(Properties properties)
    {
        super(properties);
    }

    public static boolean isWorn(ItemStack stack)
    {
        return stack.getDamageValue() >= stack.getMaxDamage() * 3 / 4;
    }

    // Which hand holds a glove, checking the off hand first. Null if neither does.
    @Nullable
    public static InteractionHand gloveHand(Player player)
    {
        if (player.getOffhandItem().getItem() instanceof WhiteGloveItem)
        {
            return InteractionHand.OFF_HAND;
        }
        if (player.getMainHandItem().getItem() instanceof WhiteGloveItem)
        {
            return InteractionHand.MAIN_HAND;
        }
        return null;
    }

    // Wool repairs it in an anvil, as well as the Washing Machine.
    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairItem)
    {
        return repairItem.is(ItemTags.WOOL);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.phiarcmai.white_glove.tooltip").withStyle(ChatFormatting.GRAY));
        if (isWorn(stack))
        {
            tooltip.add(Component.translatable("item.phiarcmai.white_glove.tooltip.worn").withStyle(ChatFormatting.RED));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
