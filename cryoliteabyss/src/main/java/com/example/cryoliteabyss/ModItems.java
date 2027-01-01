package com.example.cryoliteabyss;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CryoliteAbyssMod.MODID);

    public static final DeferredItem<Item> AURORA_SHARD = ITEMS.register("aurora_shard",
            () -> new AuroraShardItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES ||
            event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(AURORA_SHARD.get());
        }
    }
}