package com.phiarcmai.block;

import com.phiarcmai.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/**
 * Decoy Mine: a flat plate. Step on it and it beeps three times, faster and higher, then...
 * usually bursts into harmless confetti. Sometimes (10% by default, see Config) it is a real bomb.
 * The countdown uses the STAGE property and scheduled ticks: 0 = waiting, 1-3 = counting down.
 */
public class DecoyMineBlock extends Block
{
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 2, 14);
    private static final int BEEP_TICKS = 20;
    private static final Vector3f[] CONFETTI = {
            new Vector3f(1.0F, 0.35F, 0.45F), new Vector3f(1.0F, 0.8F, 0.25F), new Vector3f(0.4F, 0.9F, 0.5F),
            new Vector3f(0.35F, 0.7F, 1.0F), new Vector3f(0.8F, 0.5F, 1.0F), new Vector3f(1.0F, 1.0F, 1.0F)
    };

    public DecoyMineBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(STAGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    // Like a pressure plate, it needs something solid underneath.
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos)
    {
        return direction == Direction.DOWN && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    // Called every tick an entity is inside the block's space (the plate has no collision).
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity)
    {
        if (!level.isClientSide() && state.getValue(STAGE) == 0 && entity instanceof LivingEntity && !entity.isSpectator())
        {
            level.setBlock(pos, state.setValue(STAGE, 1), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, SoundSource.BLOCKS, 1.0F, 0.6F);
            beep((ServerLevel) level, pos, 1);
            level.scheduleTick(pos, this, BEEP_TICKS);
        }
    }

    // Scheduled ticks drive the countdown.
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        int stage = state.getValue(STAGE);
        if (stage == 0)
        {
            return;
        }
        if (stage < 3)
        {
            level.setBlock(pos, state.setValue(STAGE, stage + 1), Block.UPDATE_ALL);
            beep(level, pos, stage + 1);
            level.scheduleTick(pos, this, BEEP_TICKS);
            return;
        }

        level.removeBlock(pos, false);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.2;
        double z = pos.getZ() + 0.5;
        if (random.nextDouble() < Config.DECOY_MINE_REAL_CHANCE.get())
        {
            level.explode(null, x, y, z, 2.5F,
                    Config.DECOY_MINE_BREAKS_BLOCKS.get() ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        }
        else
        {
            for (Vector3f color : CONFETTI)
            {
                level.sendParticles(new DustParticleOptions(color, 1.3F), x, y + 0.6, z, 12, 0.8, 0.7, 0.8, 0.0);
            }
            level.sendParticles(ParticleTypes.FIREWORK, x, y + 0.5, z, 25, 0.2, 0.2, 0.2, 0.25);
            level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 1.0F, 1.2F);
            level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    private static void beep(ServerLevel level, BlockPos pos, int stage)
    {
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1.5F, 0.7F + 0.4F * stage);
        level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.1F), 1.0F),
                pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 4, 0.15, 0.05, 0.15, 0.0);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("block.phiarcmai.decoy_mine.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
