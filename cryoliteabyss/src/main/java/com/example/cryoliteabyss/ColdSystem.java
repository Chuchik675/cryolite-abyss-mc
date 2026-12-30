package com.example.cryoliteabyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class ColdSystem {
    private static final ResourceKey<Level> CRYOLITE_ABYSS = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(CryoliteAbyssMod.MODID, "cryolite_abyss"));

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.level().dimension().equals(CRYOLITE_ABYSS)) return;

        boolean hasLeatherArmor = isWearingLeatherArmor(player);
        boolean nearHeat = isNearHeat(player);

        if (!hasLeatherArmor && !nearHeat) {
            if (player.tickCount % 20 == 0) {
                player.hurt(player.damageSources().freeze(), 1.0F);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
            }
        }
    }

    private static boolean isWearingLeatherArmor(ServerPlayer player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                ItemStack stack = player.getItemBySlot(slot);
                if (!stack.is(Items.LEATHER_HELMET) &&
                    !stack.is(Items.LEATHER_CHESTPLATE) &&
                    !stack.is(Items.LEATHER_LEGGINGS) &&
                    !stack.is(Items.LEATHER_BOOTS)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isNearHeat(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        for (BlockPos checkPos : BlockPos.betweenClosed(pos.offset(-5, -5, -5), pos.offset(5, 5, 5))) {
            var blockState = player.level().getBlockState(checkPos);
            if (blockState.is(Blocks.CAMPFIRE) || blockState.is(Blocks.FIRE) || blockState.is(Blocks.LAVA)) {
                return true;
            }
        }
        return false;
    }
}