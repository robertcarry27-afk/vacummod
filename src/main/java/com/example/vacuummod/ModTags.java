package com.example.vacuummod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class ModTags {
    public static final TagKey<EntityType<?>> NOT_CAPTURABLE = TagKey.create(
        Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(VacuumMod.MOD_ID, "not_capturable"));
}
