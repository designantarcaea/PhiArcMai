package com.phiarcmai.item;

import com.phiarcmai.PhiArcMai;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;

/**
 * Tool tiers: how strong, fast and long-lasting a set of tools is.
 * Vanilla tiers are wood, stone, iron, diamond, gold and netherite (see net.minecraft.world.item.Tiers).
 */
public final class ModTiers
{
    // Blocks that need at least a ruby tool to drop anything. Empty for now: data/phiarcmai/tags/blocks/needs_ruby_tool.json
    public static final TagKey<Block> NEEDS_RUBY_TOOL =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(PhiArcMai.MODID, "needs_ruby_tool"));

    // Between iron and diamond: mines everything iron can, lasts 800 uses (iron 250, diamond 1561),
    // digs at speed 7 (iron 6, diamond 8) and adds 2.5 damage (iron 2, diamond 3).
    // TierSortingRegistry places it after iron and before diamond for "can this tool mine that block" checks.
    public static final Tier RUBY = TierSortingRegistry.registerTier(
            new ForgeTier(2, 800, 7.0F, 2.5F, 18, NEEDS_RUBY_TOOL, () -> Ingredient.of(ModItems.RUBY.get())),
            ResourceLocation.fromNamespaceAndPath(PhiArcMai.MODID, "ruby"),
            List.of(Tiers.IRON), List.of(Tiers.DIAMOND));

    private ModTiers()
    {
    }
}
