package com.phiarcmai.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * A global loot modifier: adds an item to the loot of any loot table, such as a mob's drops
 * or a chest's contents, without replacing the vanilla loot table file.
 * Which tables and how likely is set in JSON: data/phiarcmai/loot_modifiers/*.json, listed in
 * data/forge/loot_modifiers/global_loot_modifiers.json.
 */
public class AddItemModifier extends LootModifier
{
    // How the JSON is read: the standard "conditions" list, plus "item" and an optional "count".
    public static final Supplier<Codec<AddItemModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(instance -> codecStart(instance)
                    .and(ForgeRegistries.ITEMS.getCodec().fieldOf("item").forGetter(modifier -> modifier.item))
                    .and(Codec.INT.optionalFieldOf("count", 1).forGetter(modifier -> modifier.count))
                    .apply(instance, AddItemModifier::new)));

    private final Item item;
    private final int count;

    public AddItemModifier(LootItemCondition[] conditions, Item item, int count)
    {
        super(conditions);
        this.item = item;
        this.count = count;
    }

    // Only called when all the JSON conditions pass.
    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context)
    {
        generatedLoot.add(new ItemStack(item, count));
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec()
    {
        return CODEC.get();
    }
}
