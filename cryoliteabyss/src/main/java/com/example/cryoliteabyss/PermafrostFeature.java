package com.example.cryoliteabyss;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class PermafrostFeature extends Feature<NoneFeatureConfiguration> {
    public PermafrostFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int minX = origin.getX() & ~15;
        int minZ = origin.getZ() & ~15;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minBuild = level.getMinBuildHeight();

        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                if (topY < minBuild) continue;

                int bottomY = Math.max(minBuild, topY - 24);
                for (int y = topY; y >= bottomY; y--) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);

                    if (state.isAir()) continue;
                    if (!state.getFluidState().isEmpty()) continue;
                    if (state.is(Blocks.BEDROCK)) continue;

                    BlockState replacement = (y >= topY - 4)
                            ? Blocks.PACKED_ICE.defaultBlockState()
                            : Blocks.BLUE_ICE.defaultBlockState();

                    level.setBlock(pos, replacement, 2);
                }
            }
        }
        return true;
    }
}