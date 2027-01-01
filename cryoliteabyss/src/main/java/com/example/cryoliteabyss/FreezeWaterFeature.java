package com.example.cryoliteabyss;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class FreezeWaterFeature extends Feature<NoneFeatureConfiguration> {
    public FreezeWaterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int minX = origin.getX() & ~15;
        int minZ = origin.getZ() & ~15;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;

        int minY = Math.max(level.getMinBuildHeight(), 29);
        int maxY = 64;

        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                for (int y = minY; y <= maxY; y++) {
                    pos.set(x, y, z);
                    if (!level.getBlockState(pos).is(Blocks.WATER)) continue;

                    pos.set(x, y + 1, z);
                    if (!level.getBlockState(pos).isAir()) continue;

                    pos.set(x, y, z);
                    level.setBlock(pos, Blocks.PACKED_ICE.defaultBlockState(), 2);
                    changed = true;
                }
            }
        }
        return changed;
    }
}