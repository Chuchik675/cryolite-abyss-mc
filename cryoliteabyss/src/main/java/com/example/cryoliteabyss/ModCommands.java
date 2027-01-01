package com.example.cryoliteabyss;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class ModCommands {
    private static final ResourceKey<Level> CRYOLITE_ABYSS = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(CryoliteAbyssMod.MODID, "cryolite_abyss"));

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("testmod")
                        .then(Commands.literal("leave")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    if (player.level().dimension().equals(CRYOLITE_ABYSS)) {
                                        ServerLevel overworld = player.server.overworld();
                                        BlockPos base = overworld.getSharedSpawnPos();
                                        BlockPos pos = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
                                        player.teleportTo(overworld, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), player.getXRot());
                                        ctx.getSource().sendSuccess(() -> Component.literal("Returned to Overworld."), false);
                                    } else {
                                        ctx.getSource().sendFailure(Component.literal("You are not in Cryolite Abyss."));
                                    }
                                    return 1;
                                })
                        )
        );
    }
}