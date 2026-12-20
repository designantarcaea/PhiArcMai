package com.phiarcmai.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Resonance Hammer: a slow, heavy weapon. After a hit, a gold ring shrinks around the target while the
 * hammer recharges. Strike again right as the ring closes for a "Perfect Strike". The timing logic is in
 * event/HammerEvents.java; this class is a normal sword-like weapon with a tooltip.
 */
public class ResonanceHammerItem extends SwordItem
{
    public ResonanceHammerItem(Tier tier, int attackDamage, float attackSpeed, Properties properties)
    {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.phiarcmai.resonance_hammer.tooltip").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.phiarcmai.resonance_hammer.tooltip.2").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
