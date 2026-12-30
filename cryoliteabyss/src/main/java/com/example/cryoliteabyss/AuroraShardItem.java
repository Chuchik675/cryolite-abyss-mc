package com.example.cryoliteabyss;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AuroraShardItem extends Item {
    private static final ResourceKey<Level> CRYOLITE_ABYSS = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(CryoliteAbyssMod.MODID, "cryolite_abyss"));

    public AuroraShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ServerLevel targetLevel;
            if (serverPlayer.level().dimension().equals(CRYOLITE_ABYSS)) {
                targetLevel = serverPlayer.server.overworld();
            } else {
                targetLevel = serverPlayer.server.getLevel(CRYOLITE_ABYSS);
            }
            if (targetLevel != null) {
                serverPlayer.teleportTo(targetLevel, 0, 100, 0, serverPlayer.getYRot(), serverPlayer.getXRot());
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}