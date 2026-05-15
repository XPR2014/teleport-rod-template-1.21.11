package com.monkey.teleport.rod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import java.util.Random;
import java.util.UUID;

public class TeleportHandler {
    private static final Random RANDOM = new Random();

    public static void handleTeleport(Player player, Level world) {
        if (world.isClientSide()) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        var stack = player.getMainHandItem();
        if (!stack.isEnchanted()) return;
        ItemEnchantments enchants = stack.getEnchantments();

        // 在 hasEnchant 判断中
        if (hasEnchant(enchants, "vengeance_teleport")) {
            UUID attackerId = AttackTracker.getLastAttacker(serverPlayer.getUUID());
            if (attackerId != null) {
                var server = player.level().getServer();
                if (server != null) {
                    var attacker = server.getPlayerList().getPlayer(attackerId);
                    if (attacker != null && attacker.isAlive()) {
                        serverPlayer.teleportTo(attacker.getX(), attacker.getY(), attacker.getZ());
                        serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("⚡ 宿怨追踪！瞬移至攻击者身边！"), false);
                    } else {
                        serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("⚡ 宿怨追踪失败：攻击者已离线或死亡"), false);
                    }
                }
            } else {
                serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("⚡ 宿怨追踪失败：没有找到攻击记录"), false);
            }
        } else if (hasEnchant(enchants, "player_teleport")) {
            var server = player.level().getServer();
            if (server == null) return;
            var target = server.getPlayerList().getPlayers().stream()
                    .filter(p -> p != player && p.distanceTo(player) <= 50)
                    .findFirst();
            if (target.isPresent()) {
                var tp = target.get();
                serverPlayer.teleportTo(tp.getX(), tp.getY(), tp.getZ());
                serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal(" 星缘同赴！"), false);
            } else {
                serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("附近没有可传送的玩家"), false);
            }
        } else if (hasEnchant(enchants, "random_teleport")) {
            randomTeleport(serverPlayer);
        }
    }

    private static boolean hasEnchant(ItemEnchantments enchants, String id) {
        for (var entry : enchants.entrySet()) {
            String name = entry.getKey().getRegisteredName();
            if (name != null && name.contains(id)) return true;
        }
        return false;
    }

    private static void randomTeleport(ServerPlayer player) {
        int range = 16;
        int x = (int) player.getX() + (RANDOM.nextInt(range * 2) - range);
        int z = (int) player.getZ() + (RANDOM.nextInt(range * 2) - range);
        int y = player.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        player.teleportTo(x + 0.5, y + 1, z + 0.5);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(" 随机传送！"), false);
    }
}