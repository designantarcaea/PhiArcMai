package com.phiarcmai.event;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.block.TouchGlassBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Finds the Touch Glass each player is touching: the block under their crosshair (up to 5 blocks away)
 * and any right next to them. Runs on the server, which knows where every player looks.
 */
@Mod.EventBusSubscriber(modid = PhiArcMai.MODID)
public final class TouchGlassEvents
{
    private static final double REACH = 5.0;

    private TouchGlassEvents()
    {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        Player player = event.player;
        Level level = player.level();
        if (event.phase != TickEvent.Phase.END || level.isClientSide() || player.isSpectator() || player.tickCount % 2 != 0)
        {
            return;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(REACH));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.BLOCK)
        {
            touchIfGlass(level, hit.getBlockPos());
        }

        if (player.tickCount % 4 == 0)
        {
            BlockPos feet = player.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-1, 0, -1), feet.offset(1, 1, 1)))
            {
                touchIfGlass(level, pos);
            }
        }
    }

    private static void touchIfGlass(Level level, BlockPos pos)
    {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof TouchGlassBlock glass)
        {
            glass.touch(level, pos.immutable(), state);
        }
    }
}
