package com.phiarcmai.menu;

import com.phiarcmai.block.ModBlocks;
import com.phiarcmai.block.entity.LoveFurnaceBlockEntity;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The Love-Powered Furnace's menu: the slots and numbers behind its screen.
 * The server builds it with the real furnace; the client builds a stand-in, and Minecraft
 * keeps the client's slots and numbers in sync with the server's.
 *
 * Slot order: 0 input, 1 output, 2-28 player inventory, 29-37 hotbar.
 */
public class LoveFurnaceMenu extends AbstractContainerMenu
{
    private static final int INVENTORY_START = 2;
    private static final int HOTBAR_START = 29;
    private static final int SLOT_END = 38;

    private final ContainerData data;
    private final ContainerLevelAccess access;

    // Client side: called through ModMenus when the server opens the screen.
    public LoveFurnaceMenu(int id, Inventory inventory)
    {
        this(id, inventory, new ItemStackHandler(2), new SimpleContainerData(3), ContainerLevelAccess.NULL, null);
    }

    // Server side: called by LoveFurnaceBlockEntity.createMenu().
    public LoveFurnaceMenu(int id, Inventory inventory, IItemHandler items, ContainerData data,
                           ContainerLevelAccess access, @Nullable LoveFurnaceBlockEntity furnace)
    {
        super(ModMenus.LOVE_FURNACE.get(), id);
        this.data = data;
        this.access = access;

        addSlot(new SlotItemHandler(items, LoveFurnaceBlockEntity.SLOT_INPUT, 56, 35));
        addSlot(new OutputSlot(items, LoveFurnaceBlockEntity.SLOT_OUTPUT, 116, 35, furnace));

        for (int row = 0; row < 3; row++)
        {
            for (int col = 0; col < 9; col++)
            {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++)
        {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public int getLove()
    {
        return data.get(0);
    }

    // How many pixels of the heart meter to fill.
    public int getLoveScaled(int height)
    {
        return getLove() * height / LoveFurnaceBlockEntity.MAX_LOVE;
    }

    // How many pixels of the arrow to fill.
    public int getProgressScaled(int width)
    {
        int progress = data.get(1);
        int total = data.get(2);
        return total <= 0 || progress <= 0 ? 0 : progress * width / total;
    }

    @Override
    public boolean stillValid(Player player)
    {
        return stillValid(access, player, ModBlocks.LOVE_FURNACE.get());
    }

    // Shift-click: move a stack between the furnace and the player's inventory.
    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
        {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index == LoveFurnaceBlockEntity.SLOT_OUTPUT)
        {
            if (!moveItemStackTo(stack, INVENTORY_START, SLOT_END, true))
            {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
        }
        else if (index == LoveFurnaceBlockEntity.SLOT_INPUT)
        {
            if (!moveItemStackTo(stack, INVENTORY_START, SLOT_END, false))
            {
                return ItemStack.EMPTY;
            }
        }
        else if (canSmelt(player, stack))
        {
            if (!moveItemStackTo(stack, LoveFurnaceBlockEntity.SLOT_INPUT, LoveFurnaceBlockEntity.SLOT_INPUT + 1, false))
            {
                return ItemStack.EMPTY;
            }
        }
        else if (index < HOTBAR_START)
        {
            if (!moveItemStackTo(stack, HOTBAR_START, SLOT_END, false))
            {
                return ItemStack.EMPTY;
            }
        }
        else if (!moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false))
        {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty())
        {
            slot.setByPlayer(ItemStack.EMPTY);
        }
        else
        {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount())
        {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    private static boolean canSmelt(Player player, ItemStack stack)
    {
        return player.level().getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SimpleContainer(stack), player.level()).isPresent();
    }

    // The output slot: players can only take from it, and taking hands over the smelting experience.
    private static class OutputSlot extends SlotItemHandler
    {
        @Nullable
        private final LoveFurnaceBlockEntity furnace;

        OutputSlot(IItemHandler items, int index, int x, int y, @Nullable LoveFurnaceBlockEntity furnace)
        {
            super(items, index, x, y);
            this.furnace = furnace;
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack)
        {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack)
        {
            if (furnace != null)
            {
                furnace.awardExperience(player);
            }
            super.onTake(player, stack);
        }
    }
}
