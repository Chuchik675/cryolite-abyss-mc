package com.example.cryoliteabyss;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ColdSystem {
    private static final ResourceKey<Level> CRYOLITE_ABYSS = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(CryoliteAbyssMod.MODID, "cryolite_abyss"));

    private static final Map<UUID, Float> COLD_MAP = new HashMap<>();
    private static final Map<UUID, Boolean> HEAT_MAP = new HashMap<>();
    private static final Map<UUID, Integer> HEAT_CHECK_TICK = new HashMap<>();

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        UUID uuid = player.getUUID();

        if (!player.level().dimension().equals(CRYOLITE_ABYSS)) {
            COLD_MAP.remove(uuid);
            HEAT_MAP.remove(uuid);
            HEAT_CHECK_TICK.remove(uuid);
            return;
        }

        if (player.isDeadOrDying() || player.tickCount < 20) {
            COLD_MAP.put(uuid, 0.0F);
            return;
        }

        int leatherCount = countLeatherPieces(player);

        int lastCheck = HEAT_CHECK_TICK.getOrDefault(uuid, -100);
        if (player.tickCount - lastCheck >= 10 || !HEAT_MAP.containsKey(uuid)) {
            HEAT_MAP.put(uuid, isNearHeat(player));
            HEAT_CHECK_TICK.put(uuid, player.tickCount);
        }
        boolean nearHeat = HEAT_MAP.getOrDefault(uuid, false);

        float cold = COLD_MAP.getOrDefault(uuid, 0.0F);

        if (nearHeat) {
            cold = Math.max(0.0F, cold - 15.0F);
        } else {
            float rate = Math.max(0.2F, 1.0F - leatherCount * 0.2F);
            cold = Math.min(900.0F, cold + 0.5F * rate);
        }

        COLD_MAP.put(uuid, cold);

        if (cold >= 600.0F) {
            int amp = cold >= 750.0F ? 1 : 0;
            int interval = cold >= 750.0F ? 20 : 40;
            if (player.tickCount % interval == 0) {
                player.hurt(player.damageSources().freeze(), amp == 1 ? 1.5F : 1.0F);
            }
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, amp, false, false));
        }

        if (player.tickCount % 10 == 0) {
            int pct = Math.round((cold / 900.0F) * 100.0F);
            Component msg;
            if (nearHeat) {
                msg = Component.literal("🔥 Согревание...  ").withStyle(ChatFormatting.GOLD)
                        .append(Component.literal("❄ " + pct + "%").withStyle(ChatFormatting.AQUA));
            } else {
                ChatFormatting color = cold >= 600.0F ? ChatFormatting.RED
                        : (cold >= 350.0F ? ChatFormatting.YELLOW : ChatFormatting.AQUA);
                String leatherInfo = leatherCount > 0 ? " (кожа x" + leatherCount + ")" : "";
                msg = Component.literal("❄ Холод: " + pct + "%" + leatherInfo).withStyle(color);
            }
            player.displayClientMessage(msg, true);
        }
    }

    private static int countLeatherPieces(ServerPlayer player) {
        int count = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.isArmor()) {
                ItemStack stack = player.getItemBySlot(slot);
                if (stack.is(Items.LEATHER_HELMET) ||
                    stack.is(Items.LEATHER_CHESTPLATE) ||
                    stack.is(Items.LEATHER_LEGGINGS) ||
                    stack.is(Items.LEATHER_BOOTS)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static boolean isNearHeat(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        for (BlockPos checkPos : BlockPos.betweenClosed(pos.offset(-5, -3, -5), pos.offset(5, 3, 5))) {
            var blockState = player.level().getBlockState(checkPos);
            if (blockState.is(Blocks.CAMPFIRE) ||
                blockState.is(Blocks.SOUL_CAMPFIRE) ||
                blockState.is(Blocks.FIRE) ||
                blockState.is(Blocks.SOUL_FIRE) ||
                blockState.is(Blocks.LAVA) ||
                blockState.is(Blocks.MAGMA_BLOCK)) {
                return true;
            }
        }
        return false;
    }
}