package com.phiarcmai.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ruby armor. It works like any armor; this class only adds tooltips and the full-set check.
 * The full-set bonus itself is applied in event/ModEvents.java, and the boots' dash in ability/DashAbility.java.
 */
public class RubyArmorItem extends ArmorItem
{
    public RubyArmorItem(ArmorMaterial material, Type type, Properties properties)
    {
        super(material, type, properties);
    }

    // True when the player wears ruby armor in all four armor slots.
    public static boolean isWearingFullSet(Player player)
    {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
        {
            if (!(player.getItemBySlot(slot).getItem() instanceof RubyArmorItem))
            {
                return false;
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.phiarcmai.ruby_armor.tooltip").withStyle(ChatFormatting.GRAY));
        if (getType() == Type.BOOTS)
        {
            tooltip.add(Component.translatable("item.phiarcmai.ruby_boots.tooltip").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
