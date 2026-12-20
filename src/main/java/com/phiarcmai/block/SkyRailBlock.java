package com.phiarcmai.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Sky Rail Block: a see-through crystal brick that can be placed in midair (see item/SkyRailBlockItem.java).
 * Walking on it gives a short burst of speed. Extending GlassBlock gives it glass-like rendering
 * (inner faces between two of them are hidden, light passes through).
 */
public class SkyRailBlock extends GlassBlock
{
    public SkyRailBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity)
    {
        if (!level.isClientSide() && entity instanceof LivingEntity living)
        {
            MobEffectInstance current = living.getEffect(MobEffects.MOVEMENT_SPEED);
            if (current == null || current.getDuration() < 10)
            {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, false, true));
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("block.phiarcmai.sky_rail_block.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
