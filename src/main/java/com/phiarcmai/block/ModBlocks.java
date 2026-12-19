package com.phiarcmai.block;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.ModItems;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Every block in the mod. A block needs a blockstate, a block model, an item model, a texture,
 * a name, and a loot table (data/phiarcmai/loot_tables/blocks/<name>.json) or it drops nothing.
 * Which tools can mine it is set by tags in data/minecraft/tags/blocks/.
 */
public final class ModBlocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, PhiArcMai.MODID);

    // A storage block. copy() takes the hardness, sound and "needs the right tool" setting from the iron block.
    public static final RegistryObject<Block> RUBY_BLOCK = registerWithItem("ruby_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_RED)));

    // An ore that drops 3-7 experience when mined without Silk Touch, like diamond ore.
    public static final RegistryObject<Block> RUBY_ORE = registerWithItem("ruby_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_ORE), UniformInt.of(3, 7)));

    // Launches entities upward; redstone turns it off.
    public static final RegistryObject<Block> BOUNCE_PAD = registerWithItem("bounce_pad",
            () -> new BouncePadBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED).strength(1.5F).sound(SoundType.SLIME_BLOCK)));

    // Speeds up crops nearby, using a block entity. Gives off light level 7.
    public static final RegistryObject<Block> GROWTH_TOTEM = registerWithItem("growth_totem",
            () -> new GrowthTotemBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN).strength(2.0F).sound(SoundType.WOOD).lightLevel(state -> 7)));

    private ModBlocks()
    {
    }

    // Registers the block and an item with the same name, so it can be held and placed.
    private static <T extends Block> RegistryObject<T> registerWithItem(String name, Supplier<T> block)
    {
        RegistryObject<T> registered = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new BlockItem(registered.get(), new Item.Properties()));
        return registered;
    }

    public static void register(IEventBus modEventBus)
    {
        BLOCKS.register(modEventBus);
    }
}
