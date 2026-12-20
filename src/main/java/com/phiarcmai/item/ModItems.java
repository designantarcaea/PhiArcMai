package com.phiarcmai.item;

import com.phiarcmai.PhiArcMai;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Every item in the mod. Each register() call creates an item ID "phiarcmai:<name>".
 * An item also needs a model (assets/phiarcmai/models/item/<name>.json),
 * a texture, and a name in assets/phiarcmai/lang/*.json.
 */
public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PhiArcMai.MODID);

    // ---- Materials ----

    // A plain item with no special behavior: a crafting material.
    public static final RegistryObject<Item> RUBY = ITEMS.register("ruby",
            () -> new Item(new Item.Properties()));

    // ---- Special items ----

    // An item with its own class for custom behavior. durability() also limits the stack size to 1.
    public static final RegistryObject<Item> RUBY_WAND = ITEMS.register("ruby_wand",
            () -> new RubyWandItem(new Item.Properties().durability(64)));

    // A throwable item that explodes without breaking blocks.
    public static final RegistryObject<Item> BLAST_RUBY = ITEMS.register("blast_ruby",
            () -> new BlastRubyItem(new Item.Properties().stacksTo(16)));

    // A food with effects. alwaysEat() lets you eat it even when not hungry, like a golden apple.
    public static final RegistryObject<Item> RUBY_APPLE = ITEMS.register("ruby_apple",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).food(new FoodProperties.Builder()
                    .nutrition(4).saturationMod(1.2F).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 1), 1.0F) // 10 s of Regeneration II
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 0), 1.0F) // 30 s of Resistance
                    .build())));

    // ---- Shard world ----

    // Remembers a place, then teleports you back there when crushed. Used up on use.
    public static final RegistryObject<Item> RECALL_SHARD = ITEMS.register("recall_shard",
            () -> new RecallShardItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    // Bats projectiles back; washed clean in the Washing Machine. Durability limits the stack to 1.
    public static final RegistryObject<Item> WHITE_GLOVE = ITEMS.register("white_glove",
            () -> new WhiteGloveItem(new Item.Properties().durability(128)));

    // Switches between a safe mode and a risky, rewarding mode.
    public static final RegistryObject<Item> DUALITY_CORE = ITEMS.register("duality_core",
            () -> new DualityCoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    // Thrown; opens a field that slows things down, then flings them.
    public static final RegistryObject<Item> TEMPO_PRISM = ITEMS.register("tempo_prism",
            () -> new TempoPrismItem(new Item.Properties().stacksTo(16)));

    // A slow, heavy weapon with a timing bonus. The numbers: +6 damage and -3.2 speed on top of iron.
    public static final RegistryObject<Item> RESONANCE_HAMMER = ITEMS.register("resonance_hammer",
            () -> new ResonanceHammerItem(Tiers.IRON, 6, -3.2F, new Item.Properties().rarity(Rarity.UNCOMMON)));

    // Two quick blades meant to be held together, one per hand.
    public static final RegistryObject<Item> AZURE_BLADE = ITEMS.register("azure_blade",
            () -> new CrossBladeItem(Tiers.IRON, 1, -1.8F, false, new Item.Properties()));
    public static final RegistryObject<Item> CRIMSON_BLADE = ITEMS.register("crimson_blade",
            () -> new CrossBladeItem(Tiers.IRON, 1, -1.8F, true, new Item.Properties()));

    // A hearty meal. Fed to a Stamina Gate, it opens every gate nearby for a minute.
    public static final RegistryObject<Item> STAMINA_BENTO = ITEMS.register("stamina_bento",
            () -> new TooltipItem(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(8).saturationMod(0.8F).build())));

    // ---- Tools: the numbers are extra attack damage and attack speed on top of the tier ----

    public static final RegistryObject<Item> RUBY_SWORD = ITEMS.register("ruby_sword",
            () -> new SwordItem(ModTiers.RUBY, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> RUBY_PICKAXE = ITEMS.register("ruby_pickaxe",
            () -> new PickaxeItem(ModTiers.RUBY, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> RUBY_AXE = ITEMS.register("ruby_axe",
            () -> new AxeItem(ModTiers.RUBY, 5.5F, -3.05F, new Item.Properties()));
    public static final RegistryObject<Item> RUBY_SHOVEL = ITEMS.register("ruby_shovel",
            () -> new ShovelItem(ModTiers.RUBY, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> RUBY_HOE = ITEMS.register("ruby_hoe",
            () -> new HoeItem(ModTiers.RUBY, -2, -1.0F, new Item.Properties()));

    // ---- Armor ----

    public static final RegistryObject<Item> RUBY_HELMET = ITEMS.register("ruby_helmet",
            () -> new RubyArmorItem(ModArmorMaterials.RUBY, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> RUBY_CHESTPLATE = ITEMS.register("ruby_chestplate",
            () -> new RubyArmorItem(ModArmorMaterials.RUBY, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> RUBY_LEGGINGS = ITEMS.register("ruby_leggings",
            () -> new RubyArmorItem(ModArmorMaterials.RUBY, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> RUBY_BOOTS = ITEMS.register("ruby_boots",
            () -> new RubyArmorItem(ModArmorMaterials.RUBY, ArmorItem.Type.BOOTS, new Item.Properties()));

    private ModItems()
    {
    }

    public static void register(IEventBus modEventBus)
    {
        ITEMS.register(modEventBus);
    }
}
