package com.phiarcmai.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Stair Crystal: the brick the Endless Stair tower is built from. Bricks placed by the tower's
 * world generation are GUARDED: breaking one wakes the tower's guards (silverfish for now, until the
 * Shard Shade mob exists). Bricks that players craft and place are not guarded.
 */
public class StairCrystalBlock extends Block
{
    public static final BooleanProperty GUARDED = BooleanProperty.create("guarded");

    public StairCrystalBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(GUARDED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(GUARDED);
    }

    // Called after the block is broken in a way that drops items (not in creative mode).
    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience)
    {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (state.getValue(GUARDED))
        {
            summonGuards(level, pos);
        }
    }

    /** Spawns two angry guards where a guarded brick or step was broken. Shared with the stairs. */
    public static void summonGuards(ServerLevel level, BlockPos pos)
    {
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))
        {
            return;
        }
        Player nearest = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16.0, false);
        for (int i = 0; i < 2; i++)
        {
            Silverfish guard = EntityType.SILVERFISH.create(level);
            if (guard == null)
            {
                continue;
            }
            guard.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
            if (nearest != null)
            {
                guard.setTarget(nearest);
            }
            level.addFreshEntity(guard);
            guard.spawnAnim();
        }
        if (nearest != null)
        {
            nearest.displayClientMessage(Component.translatable("message.phiarcmai.stair_crystal.guards")
                    .withStyle(ChatFormatting.RED), true);
        }
    }
}
