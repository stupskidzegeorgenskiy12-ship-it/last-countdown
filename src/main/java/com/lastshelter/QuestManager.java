package com.lastshelter;

import net.minecraft.network.chat.Component;
import java.util.*;

public class QuestManager {
    public record Quest(String id, String title, String hint, int targetKills) {}

    public static final List<Quest> QUESTS = List.of(
        new Quest("q1", "Первая ночь", "Убей 10 зомби, чтобы доказать, что ты выжил.", 10),
        new Quest("q2", "Гроза орды", "Убей 50 зомби. Орда растёт.", 50),
        new Quest("q3", "Последний рубеж", "Убей 100 зомби. После этого упадёт бомба.", 100)
    );

    public static final Map<UUID, Integer> KILLS = new HashMap<>();
    public static final Map<UUID, Integer> COMPLETED = new HashMap<>();

    public static int getKills(UUID player) {
        return KILLS.getOrDefault(player, 0);
    }

    public static void addKill(UUID player) {
        KILLS.merge(player, 1, Integer::sum);
    }

    public static boolean isCompleted(UUID player, String questId) {
        return COMPLETED.getOrDefault(player, 0) >= indexOf(questId) + 1;
    }

    public static void markCompleted(UUID player, String questId) {
        COMPLETED.merge(player, 1, Integer::sum);
    }

    private static int indexOf(String id) {
        for (int i = 0; i < QUESTS.size(); i++) {
            if (QUESTS.get(i).id().equals(id)) return i;
        }
        return -1;
    }
}
