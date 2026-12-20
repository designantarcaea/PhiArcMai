package com.phiarcmai.block;

import com.phiarcmai.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Stamina Gate: an unbreakable glowing barrier on the Endless Stair. "Not enough stamina!"
 * <ul>
 *   <li>Eat something at it (right-click holding food) and it opens for 5 seconds.</li>
 *   <li>A Stamina Bento opens every gate in the tower for a minute.</li>
 *   <li>Or just stand next to it: its random tick (about once a minute) opens it if a player is close.</li>
 * </ul>
 * An open gate has no collision and closes again by a scheduled tick.
 */
public class StaminaGateBlock extends Block
{
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final int OPEN_TICKS = 100;
    private static final int BENTO_OPEN_TICKS = 1200;

    public StaminaGateBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(OPEN);
    }

    // Open gates can be walked through; the outline stays so you can still see and click them.
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
    }

    // Glass-like: light passes through and faces between two gates are not drawn.
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos)
    {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos)
    {
        return 1.0F;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction direction)
    {
        return adjacent.is(this) || super.skipRendering(state, adjacent, direction);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (state.getValue(OPEN))
        {
            return InteractionResult.PASS;
        }
        if (level.isClientSide())
        {
            return InteractionResult.SUCCESS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.STAMINA_BENTO.get()))
        {
            player.eat(level, held);
            openAllNearby(level, pos, BENTO_OPEN_TICKS);
            message(player, "message.phiarcmai.stamina_gate.bento", ChatFormatting.GOLD);
        }
        else if (held.isEdible())
        {
            player.eat(level, held);
            openColumn(level, pos, OPEN_TICKS);
            level.playSound(null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.0F, 1.0F);
            message(player, "message.phiarcmai.stamina_gate.fed", ChatFormatting.GREEN);
        }
        else
        {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 1.0F, 0.5F);
            message(player, "message.phiarcmai.stamina_gate.tired", ChatFormatting.RED);
        }
        return InteractionResult.CONSUME;
    }

    // Standing by the gate long enough also works: a random tick opens it if someone is close.
    @Override
    public boolean isRandomlyTicking(BlockState state)
    {
        return !state.getValue(OPEN);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        Player player = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3.0, false);
        if (player != null)
        {
            openColumn(level, pos, OPEN_TICKS);
            message(player, "message.phiarcmai.stamina_gate.rested", ChatFormatting.GREEN);
        }
    }

    // Close again.
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        if (state.getValue(OPEN))
        {
            level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_ALL);
        }
    }

    // Opens this gate and the gates stacked directly above and below it.
    private void openColumn(Level level, BlockPos pos, int ticks)
    {
        BlockPos bottom = pos;
        while (level.getBlockState(bottom.below()).is(this))
        {
            bottom = bottom.below();
        }
        for (BlockPos p = bottom; level.getBlockState(p).is(this); p = p.above())
        {
            open(level, p, ticks);
        }
    }

    private void openAllNearby(Level level, BlockPos center, int ticks)
    {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-6, -40, -6), center.offset(6, 40, 6)))
        {
            if (level.getBlockState(p).is(this))
            {
                open(level, p.immutable(), ticks);
            }
        }
    }

    private void open(Level level, BlockPos pos, int ticks)
    {
        BlockState state = level.getBlockState(pos);
        if (!state.getValue(OPEN))
        {
            level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_ALL);
        }
        level.scheduleTick(pos, this, ticks);
    }

    private static void message(Player player, String key, ChatFormatting color)
    {
        player.displayClientMessage(Component.translatable(key).withStyle(color), true);
    }
}
