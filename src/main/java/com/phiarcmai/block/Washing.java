package com.phiarcmai.block;

import com.phiarcmai.item.WhiteGloveItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraftforge.common.Tags;

/**
 * What the Washing Machine does to items: removes dye and stains. Returns the washed stack,
 * or an empty stack if there is nothing to wash out.
 */
public final class Washing
{
    private Washing()
    {
    }

    public static ItemStack wash(ItemStack stack)
    {
        int count = stack.getCount();

        // A dirty glove comes out like new.
        if (stack.getItem() instanceof WhiteGloveItem)
        {
            if (!stack.isDamaged())
            {
                return ItemStack.EMPTY;
            }
            ItemStack clean = stack.copy();
            clean.setDamageValue(0);
            return clean;
        }
        // Colored blocks lose their color.
        if (stack.is(ItemTags.WOOL) && !stack.is(Items.WHITE_WOOL))
        {
            return new ItemStack(Items.WHITE_WOOL, count);
        }
        if (stack.is(ItemTags.WOOL_CARPETS) && !stack.is(Items.WHITE_CARPET))
        {
            return new ItemStack(Items.WHITE_CARPET, count);
        }
        if (stack.is(ItemTags.BEDS) && !stack.is(Items.WHITE_BED))
        {
            return new ItemStack(Items.WHITE_BED, count);
        }
        if (stack.is(Tags.Items.STAINED_GLASS))
        {
            return new ItemStack(Items.GLASS, count);
        }
        if (stack.is(Tags.Items.STAINED_GLASS_PANES))
        {
            return new ItemStack(Items.GLASS_PANE, count);
        }
        if (stack.is(ItemTags.TERRACOTTA) && !stack.is(Items.TERRACOTTA))
        {
            return new ItemStack(Items.TERRACOTTA, count);
        }
        if (stack.is(ItemTags.CANDLES) && !stack.is(Items.CANDLE))
        {
            return new ItemStack(Items.CANDLE, count);
        }
        // A dyed shulker box keeps its contents (stored in the item's NBT).
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock
                && ShulkerBoxBlock.getColorFromItem(stack.getItem()) != null)
        {
            ItemStack plain = new ItemStack(Items.SHULKER_BOX, count);
            if (stack.getTag() != null)
            {
                plain.setTag(stack.getTag().copy());
            }
            return plain;
        }
        // Dyed leather armor goes back to plain leather.
        if (stack.getItem() instanceof DyeableLeatherItem dyeable && dyeable.hasCustomColor(stack))
        {
            ItemStack clean = stack.copy();
            dyeable.clearColor(clean);
            return clean;
        }
        // Banners lose all their patterns (the base color stays).
        if (stack.getItem() instanceof BannerItem && BannerBlockEntity.getPatternCount(stack) > 0)
        {
            ItemStack clean = stack.copy();
            CompoundTag blockTag = clean.getTagElement("BlockEntityTag");
            if (blockTag != null)
            {
                blockTag.remove("Patterns");
            }
            return clean;
        }
        return ItemStack.EMPTY;
    }
}
