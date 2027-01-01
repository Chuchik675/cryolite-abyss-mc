package com.example.cryoliteabyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

public class AuroraShardItem extends Item {
    public static final ResourceKey<Level> CRYOLITE_ABYSS = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(CryoliteAbyssMod.MODID, "cryolite_abyss"));

    public AuroraShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }

            ServerLevel targetLevel;
            int targetX;
            int targetZ;
            if (serverPlayer.level().dimension().equals(CRYOLITE_ABYSS)) {
                targetLevel = serverPlayer.server.overworld();
                BlockPos spawn = targetLevel.getSharedSpawnPos();
                targetX = spawn.getX();
                targetZ = spawn.getZ();
            } else {
                targetLevel = serverPlayer.server.getLevel(CRYOLITE_ABYSS);
                if (targetLevel == null) {
                    return InteractionResultHolder.fail(stack);
                }
                targetX = 0;
                targetZ = 0;
            }

            BlockPos targetPos = findSafePos(targetLevel, targetX, targetZ);
            serverPlayer.teleportTo(targetLevel,
                    targetPos.getX() + 0.5,
                    targetPos.getY(),
                    targetPos.getZ() + 0.5,
                    serverPlayer.getYRot(),
                    serverPlayer.getXRot());
            serverPlayer.getCooldowns().addCooldown(this, 60);
            targetLevel.playSound(null, targetPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static BlockPos findSafePos(ServerLevel level, int x, int z) {
        level.getChunkSource().getChunk(x >> 4, z >> 4, ChunkStatus.FULL, true);

        int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        int startY = Math.min(level.getMaxBuildHeight() - 2, topY + 8);
        for (int y = startY; y > level.getMinBuildHeight() + 1; y--) {
            BlockPos p = new BlockPos(x, y, z);
            BlockState below = level.getBlockState(p.below());
            if (below.canOcclude() && level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                return p;
            }
        }

        for (int y = 128; y > level.getMinBuildHeight() + 1; y--) {
            BlockPos p = new BlockPos(x, y, z);
            BlockState below = level.getBlockState(p.below());
            if (below.canOcclude() && level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                return p;
            }
        }

        return new BlockPos(x, 64, z);
    }
}