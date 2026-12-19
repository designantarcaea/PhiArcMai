package com.phiarcmai.block;

import com.phiarcmai.block.entity.GrowthTotemBlockEntity;
import com.phiarcmai.block.entity.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A block that owns a block entity (GrowthTotemBlockEntity), which does the actual work.
 */
public class GrowthTotemBlock extends BaseEntityBlock
{
    public GrowthTotemBlock(Properties properties)
    {
        super(properties);
    }

    // BaseEntityBlock is invisible by default (for blocks drawn by custom renderers); we want the normal model.
    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new GrowthTotemBlockEntity(pos, state);
    }

    // Tells the game to tick our block entity, on the server only.
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (level.isClientSide())
        {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.GROWTH_TOTEM.get(),
                (tickLevel, pos, tickState, totem) -> GrowthTotemBlockEntity.serverTick((ServerLevel) tickLevel, pos, tickState, totem));
    }

    // Right-click: show how many times this totem has helped crops grow.
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof GrowthTotemBlockEntity totem)
        {
            player.displayClientMessage(
                    Component.translatable("message.phiarcmai.growth_totem.boosts", totem.getBoosts()).withStyle(ChatFormatting.GREEN),
                    true); // true = show above the hotbar instead of in chat
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("block.phiarcmai.growth_totem.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
