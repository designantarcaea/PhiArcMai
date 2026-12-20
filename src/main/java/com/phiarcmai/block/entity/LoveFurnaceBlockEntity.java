package com.phiarcmai.block.entity;

import com.phiarcmai.block.LoveFurnaceBlock;
import com.phiarcmai.menu.LoveFurnaceMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * The Love-Powered Furnace's contents and logic: an input slot, an output slot, stored love,
 * and smelting progress. Each smelted item costs LOVE_PER_ITEM love and takes half a furnace's time.
 */
public class LoveFurnaceBlockEntity extends BlockEntity implements MenuProvider
{
    public static final int MAX_LOVE = 100;
    public static final int LOVE_PER_ITEM = 2;
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;

    private static final int LOVE_PER_CROUCH = 2;
    private static final int LOVE_PER_FLOWER = 5;

    private final ItemStackHandler items = new ItemStackHandler(2)
    {
        @Override
        protected void onContentsChanged(int slot)
        {
            setChanged();
        }
    };
    // What hoppers and pipes see: they may only insert into the input and take from the output.
    private final LazyOptional<IItemHandler> automation = LazyOptional.of(AutomationHandler::new);
    // Finds the smelting recipe for the input, remembering the last one to stay fast.
    private final RecipeManager.CachedCheck<net.minecraft.world.Container, SmeltingRecipe> recipeCheck =
            RecipeManager.createCheck(RecipeType.SMELTING);
    // Whether each nearby player was crouching last check, to count each new crouch once.
    private final Map<UUID, Boolean> crouching = new HashMap<>();

    private int love;
    private int progress;
    private int totalTime;
    private float storedExperience;
    private int lastComparatorLevel = -1;

    // Copies the numbers to the open screen. Index 0 love, 1 progress, 2 total time.
    private final ContainerData data = new ContainerData()
    {
        @Override
        public int get(int index)
        {
            return switch (index)
            {
                case 0 -> love;
                case 1 -> progress;
                case 2 -> totalTime;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value)
        {
            switch (index)
            {
                case 0 -> love = value;
                case 1 -> progress = value;
                case 2 -> totalTime = value;
                default ->
                {
                }
            }
        }

        @Override
        public int getCount()
        {
            return 3;
        }
    };

    public LoveFurnaceBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.LOVE_FURNACE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LoveFurnaceBlockEntity furnace)
    {
        furnace.collectLove((ServerLevel) level, pos);
        furnace.smelt(level);
        furnace.updateBlock(level, pos, state);
    }

    // ---- Love ----

    public void addLove(Level level, BlockPos pos, int amount)
    {
        if (love >= MAX_LOVE || amount <= 0)
        {
            return;
        }
        love = Math.min(MAX_LOVE, love + amount);
        setChanged();
        if (level instanceof ServerLevel server)
        {
            server.sendParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0.0);
        }
    }

    /** Gives love to every Love-Powered Furnace within 8 blocks of a spot. Used by event/LoveEvents.java. */
    public static void giveLoveNear(Level level, BlockPos center, int amount)
    {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -8, -8), center.offset(8, 8, 8)))
        {
            if (level.getBlockEntity(pos) instanceof LoveFurnaceBlockEntity furnace)
            {
                furnace.addLove(level, pos.immutable(), amount);
            }
        }
    }

    // Crouching players nearby ("sending hearts") and flowers thrown onto it.
    private void collectLove(ServerLevel level, BlockPos pos)
    {
        long time = level.getGameTime();
        if (time % 2 == 0)
        {
            Set<UUID> seen = new HashSet<>();
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(4.0), p -> !p.isSpectator()))
            {
                seen.add(player.getUUID());
                boolean now = player.isCrouching();
                Boolean before = crouching.put(player.getUUID(), now);
                if (now && Boolean.FALSE.equals(before))
                {
                    addLove(level, pos, LOVE_PER_CROUCH);
                    level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 2.1, player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            crouching.keySet().retainAll(seen);
        }
        if (time % 10 == 0)
        {
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.0),
                    e -> e.getItem().is(ItemTags.FLOWERS)))
            {
                if (love >= MAX_LOVE)
                {
                    break;
                }
                addLove(level, pos, LOVE_PER_FLOWER * item.getItem().getCount());
                item.discard();
            }
        }
    }

    // ---- Smelting ----

    private void smelt(Level level)
    {
        ItemStack input = items.getStackInSlot(SLOT_INPUT);
        if (input.isEmpty())
        {
            progress = 0;
            return;
        }
        Optional<SmeltingRecipe> recipe = recipeCheck.getRecipeFor(new SimpleContainer(input), level);
        if (recipe.isEmpty())
        {
            progress = 0;
            return;
        }
        ItemStack result = recipe.get().getResultItem(level.registryAccess());
        totalTime = Math.max(1, recipe.get().getCookingTime() / 2); // twice as fast as a furnace
        if (love < LOVE_PER_ITEM || !canOutput(result))
        {
            return; // paused; progress is kept
        }
        progress++;
        if (progress >= totalTime)
        {
            progress = 0;
            items.extractItem(SLOT_INPUT, 1, false);
            items.insertItem(SLOT_OUTPUT, result.copy(), false);
            love -= LOVE_PER_ITEM;
            storedExperience += recipe.get().getExperience();
        }
        setChanged();
    }

    private boolean canOutput(ItemStack result)
    {
        ItemStack output = items.getStackInSlot(SLOT_OUTPUT);
        return output.isEmpty() || ItemStack.isSameItemSameTags(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    /** Called when a player takes smelted items out: hands over the experience the smelting earned. */
    public void awardExperience(Player player)
    {
        if (player.level() instanceof ServerLevel server)
        {
            int whole = (int) storedExperience;
            storedExperience -= whole;
            if (whole > 0)
            {
                ExperienceOrb.award(server, Vec3.atCenterOf(worldPosition), whole);
            }
            setChanged();
        }
    }

    // Keep the block's LIT state and the comparator in step with the stored love.
    private void updateBlock(Level level, BlockPos pos, BlockState state)
    {
        boolean lit = love > 0;
        if (state.getValue(LoveFurnaceBlock.LIT) != lit)
        {
            level.setBlock(pos, state.setValue(LoveFurnaceBlock.LIT, lit), Block.UPDATE_ALL);
            // A strong signal also powers blocks touching the furnace, so tell their neighbors too.
            for (Direction direction : Direction.values())
            {
                level.updateNeighborsAt(pos.relative(direction), state.getBlock());
            }
        }
        int comparator = getComparatorLevel();
        if (comparator != lastComparatorLevel)
        {
            lastComparatorLevel = comparator;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }

    public int getComparatorLevel()
    {
        return love <= 0 ? 0 : Math.max(1, love * 15 / MAX_LOVE);
    }

    public void dropContents(Level level, BlockPos pos)
    {
        for (int i = 0; i < items.getSlots(); i++)
        {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), items.getStackInSlot(i));
        }
    }

    // ---- Screen ----

    @Override
    public Component getDisplayName()
    {
        return Component.translatable("block.phiarcmai.love_furnace");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player)
    {
        return new LoveFurnaceMenu(id, inventory, items, data, ContainerLevelAccess.create(player.level(), worldPosition), this);
    }

    // ---- Saving ----

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.put("Items", items.serializeNBT());
        tag.putInt("Love", love);
        tag.putInt("Progress", progress);
        tag.putInt("TotalTime", totalTime);
        tag.putFloat("Experience", storedExperience);
    }

    @Override
    public void load(CompoundTag tag)
    {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("Items"));
        love = tag.getInt("Love");
        progress = tag.getInt("Progress");
        totalTime = tag.getInt("TotalTime");
        storedExperience = tag.getFloat("Experience");
    }

    // ---- Hoppers ----

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side)
    {
        if (capability == ForgeCapabilities.ITEM_HANDLER)
        {
            return automation.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps()
    {
        super.invalidateCaps();
        automation.invalidate();
    }

    private class AutomationHandler implements IItemHandler
    {
        @Override
        public int getSlots()
        {
            return 2;
        }

        @NotNull
        @Override
        public ItemStack getStackInSlot(int slot)
        {
            return items.getStackInSlot(slot);
        }

        @NotNull
        @Override
        public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate)
        {
            return slot == SLOT_INPUT ? items.insertItem(slot, stack, simulate) : stack;
        }

        @NotNull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate)
        {
            return slot == SLOT_OUTPUT ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot)
        {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack)
        {
            return slot == SLOT_INPUT;
        }
    }
}
