package com.phiarcmai.worldgen;

import com.mojang.serialization.Codec;
import com.phiarcmai.PhiArcMai;
import com.phiarcmai.block.ModBlocks;
import com.phiarcmai.block.StairCrystalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Builds an Endless Stair tower: a 5x5 crystal tower with a spiral staircase inside.
 * Every 5 steps a two-block Stamina Gate blocks the way; a loot chest waits at the top.
 *
 * Seen from above, the inside is a 3x3 ring around a central pillar. The steps climb one block per
 * ring cell, so one full turn (8 cells) rises 8 blocks and leaves 7 blocks of headroom.
 * The door is on the west side, next to the first step.
 */
public class EndlessStairFeature extends Feature<NoneFeatureConfiguration>
{
    private static final ResourceLocation LOOT = ResourceLocation.fromNamespaceAndPath(PhiArcMai.MODID, "chests/endless_stair");
    private static final int STEPS = 32;
    private static final int GATE_EVERY = 5;
    private static final int WALL_TOP = STEPS + 4;   // walls end here; the roof is one above
    private static final int FOUNDATION_DEPTH = 6;

    // The ring of cells around the pillar, in climbing order (x, z offsets from the center).
    private static final int[][] RING = {{0, 1}, {1, 1}, {1, 0}, {1, -1}, {0, -1}, {-1, -1}, {-1, 0}, {-1, 1}};

    public EndlessStairFeature(Codec<NoneFeatureConfiguration> codec)
    {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context)
    {
        WorldGenLevel level = context.level();
        BlockPos center = context.origin(); // the air block just above the ground
        RandomSource random = context.random();

        // Only on dry, solid ground, and only if the tower fits under the build limit.
        if (!level.getFluidState(center).isEmpty() || !level.getBlockState(center.below()).isSolid()
                || center.getY() + WALL_TOP + 2 >= level.getMaxBuildHeight())
        {
            return false;
        }

        BlockState brick = ModBlocks.STAIR_CRYSTAL.get().defaultBlockState().setValue(StairCrystalBlock.GUARDED, true);
        BlockState window = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -2; dx <= 2; dx++)
        {
            for (int dz = -2; dz <= 2; dz++)
            {
                boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                boolean pillar = dx == 0 && dz == 0;

                // Foundation: fill down to the ground so the tower doesn't float on slopes.
                for (int dy = -1; dy >= -FOUNDATION_DEPTH; dy--)
                {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (dy < -1 && level.getBlockState(p).isSolid())
                    {
                        break;
                    }
                    level.setBlock(p, brick, 2);
                }
                // Walls, the central pillar and empty space inside.
                for (int dy = 0; dy <= WALL_TOP; dy++)
                {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (wall)
                    {
                        boolean windowSpot = (dx == 0 || dz == 0) && dy % 6 == 3;
                        level.setBlock(p, windowSpot ? window : brick, 2);
                    }
                    else if (pillar && dy < STEPS)
                    {
                        level.setBlock(p, brick, 2);
                    }
                    else
                    {
                        level.setBlock(p, air, 2);
                    }
                }
                // Roof.
                level.setBlock(center.offset(dx, WALL_TOP + 1, dz), brick, 2);
            }
        }

        // The door: two blocks of air in the west wall, beside the last ring cell, which leads onto step 0.
        level.setBlock(center.offset(-2, 0, 1), air, 2);
        level.setBlock(center.offset(-2, 1, 1), air, 2);

        // The steps, each one block higher than the last, facing the way you walk onto them.
        for (int i = 0; i < STEPS; i++)
        {
            int[] cell = RING[i % RING.length];
            int[] previous = RING[(i + RING.length - 1) % RING.length];
            Direction facing = Direction.fromDelta(cell[0] - previous[0], 0, cell[1] - previous[1]);
            if (facing == null)
            {
                facing = Direction.NORTH;
            }
            BlockState step = ModBlocks.STAIR_CRYSTAL_STAIRS.get().defaultBlockState()
                    .setValue(StairBlock.FACING, facing)
                    .setValue(StairCrystalBlock.GUARDED, true);
            level.setBlock(center.offset(cell[0], i, cell[1]), step, 2);

            if (i > 0 && i % GATE_EVERY == 0)
            {
                BlockState gate = ModBlocks.STAMINA_GATE.get().defaultBlockState();
                level.setBlock(center.offset(cell[0], i + 1, cell[1]), gate, 2);
                level.setBlock(center.offset(cell[0], i + 2, cell[1]), gate, 2);
            }
        }

        // The prize: a chest on top of the pillar, next to the last step.
        BlockPos chestPos = center.offset(0, STEPS, 0);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
        RandomizableContainerBlockEntity.setLootTable(level, random, chestPos, LOOT);
        return true;
    }
}
