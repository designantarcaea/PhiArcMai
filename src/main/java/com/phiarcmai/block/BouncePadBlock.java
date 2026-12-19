package com.phiarcmai.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Bounce Pad: launches anything that walks onto it about 5 blocks up, and cancels fall damage
 * when landing on it. Sneak to stand on it without bouncing.
 * A redstone signal turns it off. That on/off state is a block state property (POWERED),
 * which the blockstate file uses to pick the model: assets/phiarcmai/blockstates/bounce_pad.json.
 */
public class BouncePadBlock extends Block
{
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public BouncePadBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    // Declares which properties this block's states have.
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(POWERED);
    }

    // Placed next to an active redstone source: start out powered.
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    // Called when a neighboring block changes, including redstone turning on or off.
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston)
    {
        if (!level.isClientSide())
        {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(POWERED))
            {
                level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            }
        }
    }

    // Called every tick an entity stands on top of this block.
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity)
    {
        if (!state.getValue(POWERED) && !entity.isSteppingCarefully())
        {
            // This runs on the client for your own player and on the server for everything else,
            // so the bounce feels instant for you and still works for mobs and items.
            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(motion.x, 1.0, motion.z);
            if (!level.isClientSide())
            {
                level.playSound(null, pos, SoundEvents.SLIME_BLOCK_FALL, SoundSource.BLOCKS, 0.8F, 1.4F);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    // Landing on an active pad causes no fall damage. Powered pads behave like normal blocks.
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance)
    {
        if (state.getValue(POWERED))
        {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("block.phiarcmai.bounce_pad.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
