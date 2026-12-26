package com.lastshelter;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.minecraft.world.entity.monster.Zombie;

public class QuestEvents {
    @SubscribeEvent
    public static void onZombieKill(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Zombie)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        QuestManager.addKill(player.getUUID());
        int kills = QuestManager.getKills(player.getUUID());

        for (var q : QuestManager.QUESTS) {
            if (!QuestManager.isCompleted(player.getUUID(), q.id()) && kills >= q.targetKills()) {
                QuestManager.markCompleted(player.getUUID(), q.id());
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "§a[Задание выполнено] " + q.title()));
            }
        }

        if (QuestManager.isCompleted(player.getUUID(), "q3")) {
            triggerNuke(player);
        }
    }

    private static void triggerNuke(ServerPlayer player) {
        var server = player.server;
        var pos = player.blockPosition();
        String cmd = String.format("nuke 100 %d %d %d air", pos.getX(), pos.getY() + 80, pos.getZ());
        server.getCommands().performPrefixedCommand(
            server.createCommandSourceStack().withPermission(4),
            cmd
        );
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
            "§c§lБОМБА УПАЛА. ПОСЛЕДНЕЕ УБЕЖИЩЕ ПАЛО."));
    }
}
