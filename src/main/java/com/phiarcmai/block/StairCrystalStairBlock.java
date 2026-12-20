package com.phiarcmai.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.function.Supplier;

/**
 * Stair Crystal Stairs: the steps of the Endless Stair. Like the bricks, steps placed by the
 * tower's generation are guarded (see StairCrystalBlock).
 */
public class StairCrystalStairBlock extends StairBlock
{
    public StairCrystalStairBlock(Supplier<BlockState> baseState, Properties properties)
    {
        super(baseState, properties);
        registerDefaultState(defaultBlockState().setValue(StairCrystalBlock.GUARDED, false));
    }

    // Add GUARDED on top of the stair properties (facing, half, shape, waterlogged).
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(StairCrystalBlock.GUARDED);
    }

    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience)
    {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (state.getValue(StairCrystalBlock.GUARDED))
        {
            StairCrystalBlock.summonGuards(level, pos);
        }
    }
}
