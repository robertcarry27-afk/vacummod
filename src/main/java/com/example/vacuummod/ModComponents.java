package com.example.vacuummod;

import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

public class ModComponents {
    public static final DataComponentType<List<CompoundTag>> STORED_MOBS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(VacuumMod.MOD_ID, "stored_mobs"),
        DataComponentType.<List<CompoundTag>>builder()
            .persistent(CompoundTag.CODEC.listOf())
            .build());

    public static void init() {}
}
