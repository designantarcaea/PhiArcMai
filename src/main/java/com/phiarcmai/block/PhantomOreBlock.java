package com.phiarcmai.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phantom Diamond Ore: looks exactly like diamond ore (its model uses the vanilla texture) but holds nothing.
 * Breaking it sets off a little party of mockery. Silk Touch picks it up quietly, ready for pranks.
 * What it drops is decided by its loot table, which gives nothing without Silk Touch.
 */
public class PhantomOreBlock extends Block
{
    public PhantomOreBlock(Properties properties)
    {
        super(properties);
    }

    // Runs just before a player breaks the block.
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player)
    {
        if (level instanceof ServerLevel server && !EnchantmentHelper.hasSilkTouch(player.getMainHandItem()))
        {
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.5;
            double z = pos.getZ() + 0.5;
            server.sendParticles(ParticleTypes.FIREWORK, x, y, z, 30, 0.3, 0.3, 0.3, 0.15);
            server.sendParticles(ParticleTypes.NOTE, x, y + 0.6, z, 6, 0.4, 0.2, 0.4, 1.0);
            server.playSound(null, pos, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.BLOCKS, 1.0F, 0.5F);
            server.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 1.0F, 1.0F);
            player.displayClientMessage(Component.translatable("message.phiarcmai.phantom_diamond_ore")
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        }
        super.playerWillDestroy(level, pos, state, player);
    }
}
