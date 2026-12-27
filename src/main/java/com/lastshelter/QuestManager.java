package com.lastshelter;

import java.util.*;

public class QuestManager {
    public enum QuestType {
        AUTO, KILL_ANY, KILL_ZOMBIE, KILL_ALL_TYPES, HIT_MOB,
        CRAFT_ITEM, HAVE_ITEM, FIND_ITEM, WATCH_ZOMBIE,
        GET_INFECTED, DIE_AND_RESPAWN, FIND_VILLAGE, FIND_LOST_CITY,
        ANY_EXPLOSION, WALK_DISTANCE, NOTE_DROP, ARM_BOMB
    }

    public record Quest(String id, String group, String shortTitle, String title,
                        String hint, QuestType type, int target, String itemId) {}

    public static final List<Quest> QUESTS = List.of(
        // Группа 1
        new Quest("q1", "Начало", "Приказ", "НЕИЗВЕСТЕН №23",
            "Вы — тайный агент организации SURICAT. Ваша миссия: провести последнее уничтожение ЗОМБИ ЛИХОРАДКИ в секторе №23 западной Европы.",
            QuestType.AUTO, 1, null),
        new Quest("q2", "Начало", "Венок", "Шо ты, голова?",
            "Скрафти цветочный венок (Sanity: Renewed). Он замедляет потерю рассудка.",
            QuestType.HAVE_ITEM, 1, "sanity_renewed:flower_garland"),
        new Quest("q3", "Начало", "Кровь?", "Это кровь?",
            "Ударь любого моба.",
            QuestType.HIT_MOB, 1, null),
        new Quest("q4", "Начало", "Кровь", "Да, это кровь",
            "Убей любого моба.",
            QuestType.KILL_ANY, 1, null),
        new Quest("q5", "Начало", "Меч", "Готов ко всему!",
            "Скрафти железный меч.",
            QuestType.HAVE_ITEM, 1, "minecraft:iron_sword"),

        // Группа 2
        new Quest("q6", "Контакт", "Пистолет", "Пистолетов",
            "Найди любой пистолет из TaCZ.",
            QuestType.FIND_ITEM, 1, "tacz:pistol"),
        new Quest("q7", "Контакт", "Автомат", "Большая штука",
            "Найди любое оружие TaCZ, кроме пистолетов.",
            QuestType.FIND_ITEM, 1, "tacz:gun"),
        new Quest("q8", "Контакт", "Взгляд", "Первый контакт",
            "Посмотри на любого зомби.",
            QuestType.WATCH_ZOMBIE, 1, null),
        new Quest("q9", "Контакт", "Укус", "Больна, больна!",
            "Получи урон или заражение от зомби.",
            QuestType.GET_INFECTED, 1, null),
        new Quest("q10", "Контакт", "Смерть", "Воскресенье",
            "Умри и возродись.",
            QuestType.DIE_AND_RESPAWN, 1, null),

        // Группа 3
        new Quest("q11", "Разведка", "Деревня", "Выжившие",
            "Найди деревню.",
            QuestType.FIND_VILLAGE, 1, null),
        new Quest("q12", "Разведка", "Руины", "Невыжившие",
            "Найди заброшенную деревню или город из The Lost Cities.",
            QuestType.FIND_LOST_CITY, 1, null),
        new Quest("q13", "Разведка", "Трофей", "Это что такое?",
            "Получи любой предмет Superb Warfare.",
            QuestType.FIND_ITEM, 1, "superbwarfare:"),
        new Quest("q14", "Разведка", "Взрыв", "БАБАХ!",
            "Пусть в мире произойдёт любой взрыв.",
            QuestType.ANY_EXPLOSION, 1, null),
        new Quest("q15", "Разведка", "10000", "Бегун на унитазе",
            "Пройди 10000 блоков пешком.",
            QuestType.WALK_DISTANCE, 10000, null),

        // Группа 4
        new Quest("q16", "Оборона", "10 зомби", "Десятка",
            "Убей 10 любых зомби.",
            QuestType.KILL_ZOMBIE, 10, null),
        new Quest("q17", "Оборона", "25 зомби", "Махму.. нет, не надо",
            "Убей 25 зомби.",
            QuestType.KILL_ZOMBIE, 25, null),
        new Quest("q18", "Оборона", "50 зомби", "Я зол и разгневан",
            "Убей 50 зомби.",
            QuestType.KILL_ZOMBIE, 50, null),
        new Quest("q19", "Оборона", "6 видов", "Тед Банди",
            "Убей 6 разных видов зомби.",
            QuestType.KILL_ALL_TYPES, 6, null),
        new Quest("q20", "Оборона", "Записка", "Предсмертная записка",
            "Убей зомби. С шансом 1 к 100 выпадет записка.",
            QuestType.NOTE_DROP, 1, null),

        // Группа 5
        new Quest("q21", "Уничтожение", "Уран", "Начало или конец?",
            "Получи урановую руду из Kiloton.",
            QuestType.HAVE_ITEM, 1, "kiloton:uranium_ore"),
        new Quest("q22", "Уничтожение", "Обогащение", "Из грязи в князи",
            "Получи обогащённый уран.",
            QuestType.HAVE_ITEM, 1, "kiloton:enriched_uranium"),
        new Quest("q23", "Уничтожение", "Плутоний", "Так всё таки, начало или конец?",
            "Получи плутоний.",
            QuestType.HAVE_ITEM, 1, "kiloton:plutonium"),
        new Quest("q24", "Уничтожение", "Бомба",
            "код исполнения 11010000 10111111 11010000 10111000 11010000 10110100 11010000 10111110 11010001 10000000",
            "Получи ядерную или термоядерную бомбу.",
            QuestType.HAVE_ITEM, 1, "kiloton:nuclear_bomb"),
        new Quest("q25", "Уничтожение", "Дверь", "Надеюсь спасёт",
            "Получи Гермодверь.",
            QuestType.HAVE_ITEM, 1, "kiloton:hermetic_door"),

        // Финал
        new Quest("q26", "Финал", "Таймер", "ИЗВЕСТЕН №23",
            "Запусти таймер на ядерной или термоядерной бомбе.",
            QuestType.ARM_BOMB, 1, null)
    );

    public static final List<String> GROUPS = List.of("Начало", "Контакт", "Разведка", "Оборона", "Уничтожение", "Финал");

    public static final Map<UUID, Set<String>> COMPLETED = new HashMap<>();
    public static final Map<UUID, Integer> KILLS = new HashMap<>();
    public static final Map<UUID, Double> WALKED = new HashMap<>();
    public static final Map<UUID, Set<String>> KILLED_TYPES = new HashMap<>();
    public static final Set<UUID> NOTE_DROPPED = new HashSet<>();

    public static int getKills(UUID player) { return KILLS.getOrDefault(player, 0); }
    public static void addKill(UUID player) { KILLS.merge(player, 1, Integer::sum); }

    public static double getWalked(UUID player) { return WALKED.getOrDefault(player, 0.0); }
    public static void addWalked(UUID player, double dist) { WALKED.merge(player, dist, Double::sum); }

    public static int getKilledTypes(UUID player) { return KILLED_TYPES.getOrDefault(player, Set.of()).size(); }
    public static void addKilledType(UUID player, String type) {
        KILLED_TYPES.computeIfAbsent(player, k -> new HashSet<>()).add(type);
    }

    public static boolean isCompleted(UUID player, String questId) {
        return COMPLETED.getOrDefault(player, Set.of()).contains(questId);
    }

    public static void markCompleted(UUID player, String questId) {
        COMPLETED.computeIfAbsent(player, k -> new HashSet<>()).add(questId);
    }

    public static boolean hasNoteDropped(UUID player) { return NOTE_DROPPED.contains(player); }
    public static void setNoteDropped(UUID player) { NOTE_DROPPED.add(player); }

    // Текущий прогресс для отображения (0..target)
    public static int getProgress(UUID player, Quest q) {
        if (isCompleted(player, q.id())) return q.target();
        return switch (q.type()) {
            case KILL_ZOMBIE -> Math.min(getKills(player), q.target());
            case WALK_DISTANCE -> (int) Math.min(getWalked(player), q.target());
            case KILL_ALL_TYPES -> Math.min(getKilledTypes(player), q.target());
            default -> 0;
        };
    }

    // Ближайшее незавершённое задание (для HUD-баннера)
    public static Quest getActiveQuest(UUID player) {
        for (Quest q : QUESTS) {
            if (!isCompleted(player, q.id())) return q;
        }
        return null;
    }

    public static List<Quest> getGroupQuests(String group) {
        List<Quest> list = new ArrayList<>();
        for (Quest q : QUESTS) if (q.group().equals(group)) list.add(q);
        return list;
    }
}
