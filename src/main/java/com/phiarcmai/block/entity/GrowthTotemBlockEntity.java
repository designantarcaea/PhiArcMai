package com.phiarcmai.block.entity;

import com.phiarcmai.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Growth Totem's logic. Every few seconds it picks 4 random spots around it and gives any
 * crop or sapling there an extra growth tick. It counts how many times it helped, and that
 * count is saved with the world (saveAdditional / load).
 */
public class GrowthTotemBlockEntity extends BlockEntity
{
    private static final String BOOSTS_KEY = "Boosts";

    private int timer;
    private int boosts;

    public GrowthTotemBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.GROWTH_TOTEM.get(), pos, state);
    }

    public int getBoosts()
    {
        return boosts;
    }

    // Called every tick on the server (see GrowthTotemBlock.getTicker).
    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, GrowthTotemBlockEntity totem)
    {
        if (++totem.timer < Config.GROWTH_TOTEM_INTERVAL.get())
        {
            return;
        }
        totem.timer = 0;

        int radius = Config.GROWTH_TOTEM_RADIUS.get();
        RandomSource random = level.getRandom();
        for (int i = 0; i < 4; i++)
        {
            BlockPos target = pos.offset(
                    random.nextInt(radius * 2 + 1) - radius,
                    random.nextInt(3) - 1,
                    random.nextInt(radius * 2 + 1) - radius);
            BlockState targetState = level.getBlockState(target);

            // Only crops and saplings: random-ticking other blocks could melt ice, spread grass, and so on.
            if ((targetState.is(BlockTags.CROPS) || targetState.is(BlockTags.SAPLINGS)) && targetState.isRandomlyTicking())
            {
                targetState.randomTick(level, target, random);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.0);
                totem.boosts++;
                totem.setChanged(); // tells the game this block entity needs saving
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.putInt(BOOSTS_KEY, boosts);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        boosts = tag.getInt(BOOSTS_KEY);
    }
}
