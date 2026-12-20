package com.phiarcmai.block.entity;

import com.phiarcmai.block.Washing;
import com.phiarcmai.block.WashingMachineBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * The Washing Machine's state: what it is washing (an item stack or an entity standing on top)
 * and how long is left. Washing takes WASH_TICKS; the result comes out of the front.
 */
public class WashingMachineBlockEntity extends BlockEntity
{
    private static final int WASH_TICKS = 60;

    private ItemStack washing = ItemStack.EMPTY;
    @Nullable
    private UUID washingEntity;
    private int timer;

    public WashingMachineBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.WASHING_MACHINE.get(), pos, state);
    }

    private boolean busy()
    {
        return timer > 0;
    }

    public void tryWashItem(Player player, InteractionHand hand)
    {
        ItemStack held = player.getItemInHand(hand);
        if (busy())
        {
            message(player, "message.phiarcmai.washing_machine.busy", ChatFormatting.YELLOW);
            return;
        }
        if (held.isEmpty())
        {
            message(player, "message.phiarcmai.washing_machine.hint", ChatFormatting.GRAY);
            return;
        }
        ItemStack result = Washing.wash(held);
        if (result.isEmpty())
        {
            message(player, "message.phiarcmai.washing_machine.cannot", ChatFormatting.RED);
            return;
        }
        washing = result;
        player.setItemInHand(hand, ItemStack.EMPTY);
        start(SoundEvents.BUCKET_EMPTY);
    }

    // Twice a second while idle: a sheep, or a crouching player, standing on top gets washed.
    private void lookForSomethingOnTop(ServerLevel level, BlockPos pos)
    {
        for (Entity entity : level.getEntities((Entity) null, new AABB(pos.above()),
                e -> e instanceof Sheep || e instanceof Player player && player.isCrouching() && !player.isSpectator()))
        {
            if (isOnTop(entity))
            {
                washingEntity = entity.getUUID();
                start(SoundEvents.BUCKET_EMPTY);
                return;
            }
        }
    }

    private void start(net.minecraft.sounds.SoundEvent sound)
    {
        timer = WASH_TICKS;
        setChanged();
        if (level != null)
        {
            level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            setWashingState(true);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WashingMachineBlockEntity machine)
    {
        ServerLevel server = (ServerLevel) level;
        if (machine.timer <= 0)
        {
            if (level.getGameTime() % 10 == 0)
            {
                machine.lookForSomethingOnTop(server, pos);
            }
            return;
        }
        machine.timer--;
        machine.setChanged();

        Direction front = state.getValue(WashingMachineBlock.FACING);
        double fx = pos.getX() + 0.5 + front.getStepX() * 0.55;
        double fz = pos.getZ() + 0.5 + front.getStepZ() * 0.55;
        if (machine.timer % 10 == 0)
        {
            server.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS, 0.8F, 1.2F);
            server.sendParticles(ParticleTypes.SPLASH, fx, pos.getY() + 0.5, fz, 6, 0.2, 0.2, 0.2, 0.0);
            server.sendParticles(ParticleTypes.BUBBLE_POP, fx, pos.getY() + 0.5, fz, 3, 0.2, 0.2, 0.2, 0.0);
        }

        Entity entity = machine.washingEntity == null ? null : server.getEntity(machine.washingEntity);
        if (machine.washingEntity != null)
        {
            if (entity == null || !machine.isOnTop(entity))
            {
                machine.finish(); // it walked off: stop without a result
                return;
            }
            if (entity instanceof Sheep sheep)
            {
                // Spin it around.
                float yaw = sheep.getYRot() + 36.0F;
                sheep.setYRot(yaw);
                sheep.setYBodyRot(yaw);
                sheep.setYHeadRot(yaw);
            }
        }

        if (machine.timer > 0)
        {
            return;
        }

        if (!machine.washing.isEmpty())
        {
            ItemEntity out = new ItemEntity(server, fx, pos.getY() + 0.4, fz, machine.washing);
            out.setDeltaMovement(front.getStepX() * 0.15, 0.1, front.getStepZ() * 0.15);
            server.addFreshEntity(out);
        }
        if (entity instanceof Sheep sheep)
        {
            sheep.setColor(DyeColor.byId(server.random.nextInt(16)));
            server.playSound(null, pos, SoundEvents.SHEEP_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.4F);
        }
        else if (entity instanceof Player player)
        {
            List<MobEffectInstance> bad = player.getActiveEffects().stream()
                    .filter(e -> e.getEffect().getCategory() == MobEffectCategory.HARMFUL).toList();
            for (MobEffectInstance effect : bad)
            {
                player.removeEffect(effect.getEffect());
            }
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0)); // the free gift
            message(player, "message.phiarcmai.washing_machine.player", ChatFormatting.AQUA);
        }
        server.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        machine.finish();
    }

    private void finish()
    {
        washing = ItemStack.EMPTY;
        washingEntity = null;
        timer = 0;
        setChanged();
        setWashingState(false);
    }

    private boolean isOnTop(Entity entity)
    {
        return entity.isAlive() && new AABB(worldPosition.above()).inflate(0.3, 0.2, 0.3).intersects(entity.getBoundingBox());
    }

    private void setWashingState(boolean on)
    {
        if (level != null)
        {
            BlockState state = level.getBlockState(worldPosition);
            if (state.hasProperty(WashingMachineBlock.WASHING) && state.getValue(WashingMachineBlock.WASHING) != on)
            {
                level.setBlock(worldPosition, state.setValue(WashingMachineBlock.WASHING, on), Block.UPDATE_ALL);
            }
        }
    }

    public void dropContents(Level level, BlockPos pos)
    {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), washing);
        washing = ItemStack.EMPTY;
    }

    private static void message(Player player, String key, ChatFormatting color)
    {
        player.displayClientMessage(Component.translatable(key).withStyle(color), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.put("Washing", washing.save(new CompoundTag()));
        tag.putInt("Timer", timer);
        if (washingEntity != null)
        {
            tag.putUUID("Entity", washingEntity);
        }
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        washing = ItemStack.of(tag.getCompound("Washing"));
        timer = tag.getInt("Timer");
        washingEntity = tag.hasUUID("Entity") ? tag.getUUID("Entity") : null;
    }
}
