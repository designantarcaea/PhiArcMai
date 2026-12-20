package com.phiarcmai.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Sky Rail Block's item. Aimed at a block, it places normally. Aimed at nothing,
 * it places the block in midair a fixed distance in front of the crosshair, so you can build
 * a bridge over the void without sneaking backwards along the edge.
 */
public class SkyRailBlockItem extends BlockItem
{
    private static final double PLACE_DISTANCE = 2.5;

    public SkyRailBlockItem(Block block, Properties properties)
    {
        super(block, properties);
    }

    // use() runs when right-clicking without targeting a block.
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult aimed = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (aimed.getType() != HitResult.Type.MISS)
        {
            return InteractionResultHolder.pass(stack);
        }

        Vec3 spot = player.getEyePosition().add(player.getLookAngle().scale(PLACE_DISTANCE));
        BlockPos pos = BlockPos.containing(spot);
        // Pretend the player clicked that empty spot; BlockItem.place() then does the usual checks, sound and item use.
        BlockPlaceContext context = new BlockPlaceContext(player, hand, stack,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        InteractionResult result = place(context);
        return new InteractionResultHolder<>(result, stack);
    }
}
