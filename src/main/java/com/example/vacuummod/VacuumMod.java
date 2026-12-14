package com.example.vacuummod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

public class VacuumMod implements ModInitializer {
    public static final String MOD_ID = "vacuummod";

    private static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath("minecraft", "tools_and_utilities"));

    @Override
    public void onInitialize() {
        ModComponents.init();
        ModItems.init();
        CreativeModeTabEvents.modifyOutputEvent(TOOLS_AND_UTILITIES)
            .register(output -> output.accept(ModItems.VACUUM));
    }
}
