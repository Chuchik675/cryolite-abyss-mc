package com.example.cryoliteabyss;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, CryoliteAbyssMod.MODID);

    static {
        FEATURES.register("permafrost", () -> new PermafrostFeature(NoneFeatureConfiguration.CODEC));
        FEATURES.register("snow_patches", () -> new SnowPatchesFeature(NoneFeatureConfiguration.CODEC));
        FEATURES.register("freeze_water", () -> new FreezeWaterFeature(NoneFeatureConfiguration.CODEC));
    }

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}