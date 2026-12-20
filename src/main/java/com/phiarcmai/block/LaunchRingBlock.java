package com.phiarcmai.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Eight-Way Launch Ring: a low round pad split into 8 wedges around a center.
 * Step on a wedge and you are thrown outward in that wedge's direction; the center throws you straight up.
 * Sneak to stand on it safely. Like the Bounce Pad, this runs on the client for your own player
 * (so it feels instant) and on the server for mobs and items.
 */
public class LaunchRingBlock extends Block
{
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);
    private static final double CENTER_RADIUS = 0.15;
    private static final double SIDE_SPEED = 1.6;
    private static final double SIDE_LIFT = 0.7;
    private static final double UP_SPEED = 1.2;

    public LaunchRingBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity)
    {
        if (!entity.isSteppingCarefully())
        {
            double dx = entity.getX() - (pos.getX() + 0.5);
            double dz = entity.getZ() - (pos.getZ() + 0.5);
            Vec3 launch;
            if (dx * dx + dz * dz < CENTER_RADIUS * CENTER_RADIUS)
            {
                launch = new Vec3(0.0, UP_SPEED, 0.0);
            }
            else
            {
                // Which of the 8 wedges: angle 0 is east (+x), counting toward south (+z).
                int wedge = Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4)), 8);
                double angle = wedge * Math.PI / 4;
                launch = new Vec3(Math.cos(angle) * SIDE_SPEED, SIDE_LIFT, Math.sin(angle) * SIDE_SPEED);
            }
            entity.setDeltaMovement(launch);
            entity.resetFallDistance();
            if (level instanceof ServerLevel server)
            {
                server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.8F, 1.6F);
                server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        6, 0.3, 0.05, 0.3, 0.05);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("block.phiarcmai.launch_ring.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
