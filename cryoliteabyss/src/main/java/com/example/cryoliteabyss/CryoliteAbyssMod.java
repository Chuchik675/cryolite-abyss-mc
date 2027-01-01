package com.example.cryoliteabyss;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

@Mod(CryoliteAbyssMod.MODID)
public class CryoliteAbyssMod {
    public static final String MODID = "cryoliteabyss";
    private static final Logger LOGGER = LogUtils.getLogger();

    public CryoliteAbyssMod(IEventBus modEventBus) {
        ModItems.register(modEventBus);
        modEventBus.addListener(ModItems::addCreative);
        ModFeatures.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(ColdSystem::onPlayerTick);
        LOGGER.info("Cryolite Abyss loaded!");
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        ModCommands.register(event);
    }
}