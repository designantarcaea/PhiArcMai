package com.phiarcmai.block;

import com.phiarcmai.PhiArcMai;
import com.phiarcmai.item.ModItems;
import com.phiarcmai.item.SkyRailBlockItem;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Function;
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

    // ---- Shard world ----

    // Looks exactly like diamond ore, holds nothing, and laughs at you.
    public static final RegistryObject<Block> PHANTOM_DIAMOND_ORE = registerWithItem("phantom_diamond_ore",
            () -> new PhantomOreBlock(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE)));

    // A plate that counts down when stepped on. noCollission(): you walk into it, like a pressure plate.
    public static final RegistryObject<Block> DECOY_MINE = registerWithItem("decoy_mine",
            () -> new DecoyMineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F)
                    .noCollission().sound(SoundType.METAL).pushReaction(PushReaction.DESTROY)));

    // A glass-like brick that can be placed in midair (by its special item) and speeds you up.
    public static final RegistryObject<Block> SKY_RAIL_BLOCK = registerWithItem("sky_rail_block",
            () -> new SkyRailBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).mapColor(MapColor.COLOR_LIGHT_BLUE).lightLevel(s -> 5)),
            block -> new SkyRailBlockItem(block, new Item.Properties()));

    // Glass that sends a redstone pulse when looked at or walked up to. It glows while powered.
    public static final RegistryObject<Block> TOUCH_GLASS = registerWithItem("touch_glass",
            () -> new TouchGlassBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).mapColor(MapColor.COLOR_PINK)
                    .lightLevel(s -> s.getValue(TouchGlassBlock.POWERED) ? 9 : 0)));

    // A furnace powered by love, with its own screen.
    public static final RegistryObject<Block> LOVE_FURNACE = registerWithItem("love_furnace",
            () -> new LoveFurnaceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(3.5F)
                    .requiresCorrectToolForDrops().sound(SoundType.AMETHYST)
                    .lightLevel(s -> s.getValue(LoveFurnaceBlock.LIT) ? 12 : 0)));

    // The Endless Stair tower's bricks and steps. They glow a little, so no monsters spawn inside the tower.
    public static final RegistryObject<Block> STAIR_CRYSTAL = registerWithItem("stair_crystal",
            () -> new StairCrystalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.5F, 6.0F).sound(SoundType.AMETHYST).lightLevel(s -> 6)));
    public static final RegistryObject<Block> STAIR_CRYSTAL_STAIRS = registerWithItem("stair_crystal_stairs",
            () -> new StairCrystalStairBlock(() -> STAIR_CRYSTAL.get().defaultBlockState(),
                    BlockBehaviour.Properties.copy(STAIR_CRYSTAL.get())));

    // The tower's unbreakable "not enough stamina" barrier. strength(-1) means unbreakable, like bedrock.
    public static final RegistryObject<Block> STAMINA_GATE = registerWithItem("stamina_gate",
            () -> new StaminaGateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
                    .strength(-1.0F, 3600000.0F).noOcclusion().sound(SoundType.GLASS).lightLevel(s -> 7)
                    .isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));

    // A pad that throws you in one of 8 directions, depending on where you step.
    public static final RegistryObject<Block> LAUNCH_RING = registerWithItem("launch_ring",
            () -> new LaunchRingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.5F)
                    .sound(SoundType.AMETHYST).lightLevel(s -> 4)));

    // Washes dye off items, spins sheep into new colors, and cleans players (with a side effect).
    public static final RegistryObject<Block> WASHING_MACHINE = registerWithItem("washing_machine",
            () -> new WashingMachineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.5F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));

    private ModBlocks()
    {
    }

    // Registers the block and an item with the same name, so it can be held and placed.
    private static <T extends Block> RegistryObject<T> registerWithItem(String name, Supplier<T> block)
    {
        return registerWithItem(name, block, registered -> new BlockItem(registered, new Item.Properties()));
    }

    // The same, with a custom item class for blocks whose item does something special.
    private static <T extends Block> RegistryObject<T> registerWithItem(String name, Supplier<T> block, Function<T, Item> item)
    {
        RegistryObject<T> registered = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> item.apply(registered.get()));
        return registered;
    }

    public static void register(IEventBus modEventBus)
    {
        BLOCKS.register(modEventBus);
    }
}
