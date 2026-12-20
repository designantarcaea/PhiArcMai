package com.phiarcmai.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * One of the Cross Blades: the azure one goes in the main hand, the crimson one in the off hand.
 * Alternate left and right clicks on enemies to build a combo. The combo logic is in event/CrossBladeEvents.java.
 */
public class CrossBladeItem extends SwordItem
{
    private final boolean crimson;

    public CrossBladeItem(Tier tier, int attackDamage, float attackSpeed, boolean crimson, Properties properties)
    {
        super(tier, attackDamage, attackSpeed, properties);
        this.crimson = crimson;
    }

    public boolean isCrimson()
    {
        return crimson;
    }

    // True when the player holds the azure blade in the main hand and the crimson blade in the off hand.
    public static boolean holdsPair(Player player)
    {
        return player.getMainHandItem().getItem() instanceof CrossBladeItem main && !main.isCrimson()
                && player.getOffhandItem().getItem() instanceof CrossBladeItem off && off.isCrimson();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable(crimson ? "item.phiarcmai.crimson_blade.tooltip" : "item.phiarcmai.azure_blade.tooltip")
                .withStyle(crimson ? ChatFormatting.RED : ChatFormatting.BLUE));
        tooltip.add(Component.translatable("item.phiarcmai.cross_blades.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
