package com.example.vacuummod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModItems {
    public static final ResourceKey<Item> VACUUM_KEY = ResourceKey.create(
        Registries.ITEM, Identifier.fromNamespaceAndPath(VacuumMod.MOD_ID, "vacuum"));

    public static final Item VACUUM = Registry.register(BuiltInRegistries.ITEM, VACUUM_KEY,
        new VacuumItem(new Item.Properties().setId(VACUUM_KEY).stacksTo(1)));

    public static void init() {}
}
