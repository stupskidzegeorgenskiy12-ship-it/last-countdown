package com.lastshelter;

import java.util.*;

public class QuestManager {
    public enum QuestType {
        AUTO, KILL_ANY, KILL_ZOMBIE, KILL_ALL_TYPES, HIT_MOB,
        CRAFT_ITEM, HAVE_ITEM, FIND_ITEM, WATCH_ZOMBIE,
        GET_INFECTED, DIE_AND_RESPAWN, FIND_VILLAGE, FIND_LOST_CITY,
        ANY_EXPLOSION, WALK_DISTANCE, NOTE_DROP, ARM_BOMB
    }

    public record Quest(String id, String group, String title, String hint, String shortHint,
                        QuestType type, int target, String itemId) {}

    public static final List<Quest> QUESTS = List.of(
        new Quest("q1", "Последний отсчёт: Начало", "НЕИЗВЕСТЕН №23",
            "Вы — тайный агент организации SURICAT. Ваша миссия: провести последнее уничтожение ЗОМБИ ЛИХОРАДКИ в секторе №23 западной Европы. Желаем удачи...",
            "Миссия агента SURICAT",
            QuestType.AUTO, 0, null),
        new Quest("q2", "Последний отсчёт: Начало", "Шо ты, голова?",
            "Собери 8 цветов по кругу и сплети венок. Он поможет тебе не сойти с ума.",
            "Сплети венок из цветов",
            QuestType.HAVE_ITEM, 1, "sanity_renewed:garland"),
        new Quest("q3", "Последний отсчёт: Начало", "Это кровь?",
            "Ударь любого моба.",
            "Ударь любого моба",
            QuestType.HIT_MOB, 1, null),
        new Quest("q4", "Последний отсчёт: Начало", "Да, это кровь",
            "Убей любого моба.",
            "Убей любого моба",
            QuestType.KILL_ANY, 1, null),
        new Quest("q5", "Последний отсчёт: Начало", "Готов ко всему!",
            "Скрафти железный меч.",
            "Скрафти железный меч",
            QuestType.HAVE_ITEM, 1, "minecraft:iron_sword"),

        new Quest("q6", "Последний отсчёт: Контакт", "Пыль в глаза",
            "Добудь порох.",
            "Добудь порох",
            QuestType.HAVE_ITEM, 1, "minecraft:gunpowder"),
        new Quest("q7", "Последний отсчёт: Контакт", "Оружейный барон",
            "Найди любое оружие из TaCZ.",
            "Найди оружие TaCZ",
            QuestType.FIND_ITEM, 1, "tacz:"),
        new Quest("q8", "Последний отсчёт: Контакт", "Первый контакт",
            "Посмотри на любого зомби.",
            "Взгляни на зомби",
            QuestType.WATCH_ZOMBIE, 1, null),
        new Quest("q9", "Последний отсчёт: Контакт", "Больна, больна!",
            "Получи урон от зомби.",
            "Получи урон от зомби",
            QuestType.GET_INFECTED, 1, null),
        new Quest("q10", "Последний отсчёт: Контакт", "Воскресенье",
            "Умри и возродись.",
            "Умри и возродись",
            QuestType.DIE_AND_RESPAWN, 1, null),

        new Quest("q11", "Последний отсчёт: Исследование", "Выжившие",
            "Найди деревню.",
            "Найди деревню",
            QuestType.FIND_VILLAGE, 1, null),
        new Quest("q12", "Последний отсчёт: Исследование", "Невыжившие",
            "Найди заброшенную деревню или город из The Lost Cities.",
            "Руины Lost Cities",
            QuestType.FIND_LOST_CITY, 1, null),
        new Quest("q13", "Последний отсчёт: Исследование", "Это что такое?",
            "Получи любой предмет Superb Warfare.",
            "Предмет Superb Warfare",
            QuestType.FIND_ITEM, 1, "superbwarfare:"),
        new Quest("q14", "Последний отсчёт: Исследование", "БАБАХ!",
            "Пусть в мире произойдёт любой взрыв.",
            "Устрой любой взрыв",
            QuestType.ANY_EXPLOSION, 1, null),
        new Quest("q15", "Последний отсчёт: Исследование", "Бегун на унитазе",
            "Преодолей 10000 блоков любым способом.",
            "Пройди 10 000 блоков",
            QuestType.WALK_DISTANCE, 10000, null),

        new Quest("q16", "Последний отсчёт: Оборона", "Десятка",
            "Убей 10 любых зомби.",
            "Убей 10 зомби",
            QuestType.KILL_ZOMBIE, 10, null),
        new Quest("q17", "Последний отсчёт: Оборона", "Махму.. нет, не надо",
            "Убей 25 зомби.",
            "Убей 25 зомби",
            QuestType.KILL_ZOMBIE, 25, null),
        new Quest("q18", "Последний отсчёт: Оборона", "Я зол и разгневан",
            "Убей 50 зомби.",
            "Убей 50 зомби",
            QuestType.KILL_ZOMBIE, 50, null),
        new Quest("q19", "Последний отсчёт: Оборона", "Тед Банди",
            "Убей 6 разных видов зомби.",
            "Убей 6 видов зомби",
            QuestType.KILL_ALL_TYPES, 6, null),
        new Quest("q20", "Последний отсчёт: Оборона", "Предсмертная записка",
            "Убей зомби. С шансом 1 к 100 выпадет записка.",
            "Найди записку (1/100)",
            QuestType.NOTE_DROP, 1, null),

        new Quest("q21", "Последний отсчёт: Уничтожение", "Начало или конец?",
            "Получи урановую руду из Kiloton.",
            "Найди урановую руду",
            QuestType.HAVE_ITEM, 1, "kiloton:"),
        new Quest("q22", "Последний отсчёт: Уничтожение", "Из грязи в князи",
            "Получи обогащённый уран.",
            "Получи обогащ. уран",
            QuestType.HAVE_ITEM, 1, "kiloton:"),
        new Quest("q23", "Последний отсчёт: Уничтожение", "Так всё таки, начало или конец?",
            "Получи плутоний.",
            "Получи плутоний",
            QuestType.HAVE_ITEM, 1, "kiloton:"),
        new Quest("q24", "Последний отсчёт: Уничтожение",
            "код исполнения 11010000 10111111 11010000 10111000 11010000 10110100 11010000 10111110 11010001 10000000",
            "Получи ядерную или термоядерную бомбу.",
            "Собери ядерную бомбу",
            QuestType.HAVE_ITEM, 1, "kiloton:"),
        new Quest("q25", "Последний отсчёт: Уничтожение", "Надеюсь спасёт",
            "Получи Гермодверь.",
            "Найди Гермодверь",
            QuestType.HAVE_ITEM, 1, "kiloton:"),

        new Quest("q26", "ИЗВЕСТЕН №23", "ИЗВЕСТЕН №23",
            "Запусти таймер на ядерной или термоядерной бомбе.",
            "Запусти таймер бомбы",
            QuestType.ARM_BOMB, 1, null)
    );

    public static final List<String> GROUPS = List.of(
        "Последний отсчёт: Начало",
        "Последний отсчёт: Контакт",
        "Последний отсчёт: Исследование",
        "Последний отсчёт: Оборона",
        "Последний отсчёт: Уничтожение",
        "ИЗВЕСТЕН №23"
    );

    public static final Map<String, Integer> GROUP_COLORS = Map.of(
        "Последний отсчёт: Начало", 0x3FBF6F,
        "Последний отсчёт: Контакт", 0xE08A2E,
        "Последний отсчёт: Исследование", 0x3FA9BF,
        "Последний отсчёт: Оборона", 0xBF3F3F,
        "Последний отсчёт: Уничтожение", 0xD9C22E,
        "ИЗВЕСТЕН №23", 0xFFFFFF
    );

    public static final Map<String, String> GROUP_SOUNDS = Map.of(
        "Последний отсчёт: Начало", "minecraft:entity.villager.ambient",
        "Последний отсчёт: Контакт", "minecraft:entity.zombie.ambient",
        "Последний отсчёт: Исследование", "minecraft:entity.villager.yes",
        "Последний отсчёт: Оборона", "minecraft:entity.zombie.hurt",
        "Последний отсчёт: Уничтожение", "minecraft:item.goat_horn.sound.0",
        "ИЗВЕСТЕН №23", "minecraft:entity.zombie.death"
    );

    public static int getGroupColor(String group) {
        return GROUP_COLORS.getOrDefault(group, 0xFFFFFF);
    }

    public static String getGroupSound(String group) {
        return GROUP_SOUNDS.getOrDefault(group, "minecraft:ui.toast.in");
    }

    public static final Map<UUID, Set<String>> COMPLETED = new HashMap<>();
    public static final Map<UUID, Integer> KILLS = new HashMap<>();
    public static final Map<UUID, Double> WALKED = new HashMap<>();
    public static final Set<UUID> NOTE_DROPPED = new HashSet<>();
    public static final Map<UUID, Set<String>> ZOMBIE_TYPES_KILLED = new HashMap<>();

    public static QuestSavedData ACTIVE_DATA = null;

    public static void bindSavedData(QuestSavedData data) {
        COMPLETED.clear();
        KILLS.clear();
        WALKED.clear();
        NOTE_DROPPED.clear();
        ZOMBIE_TYPES_KILLED.clear();

        ACTIVE_DATA = data;
        COMPLETED.putAll(data.completed);
        KILLS.putAll(data.kills);
        WALKED.putAll(data.walked);
        NOTE_DROPPED.addAll(data.noteDropped);
        ZOMBIE_TYPES_KILLED.putAll(data.zombieTypes);
    }

    public static void clearAll() {
        COMPLETED.clear();
        KILLS.clear();
        WALKED.clear();
        NOTE_DROPPED.clear();
        ZOMBIE_TYPES_KILLED.clear();
        ACTIVE_DATA = null;
    }

    private static void syncToData() {
        if (ACTIVE_DATA != null) {
            ACTIVE_DATA.completed.clear();
            ACTIVE_DATA.completed.putAll(COMPLETED);
            ACTIVE_DATA.kills.clear();
            ACTIVE_DATA.kills.putAll(KILLS);
            ACTIVE_DATA.walked.clear();
            ACTIVE_DATA.walked.putAll(WALKED);
            ACTIVE_DATA.noteDropped.clear();
            ACTIVE_DATA.noteDropped.addAll(NOTE_DROPPED);
            ACTIVE_DATA.zombieTypes.clear();
            ACTIVE_DATA.zombieTypes.putAll(ZOMBIE_TYPES_KILLED);
            ACTIVE_DATA.setDirty();
        }
    }

    public static int getKills(UUID player) { return KILLS.getOrDefault(player, 0); }
    public static void addKill(UUID player) {
        KILLS.merge(player, 1, Integer::sum);
        syncToData();
    }

    public static double getWalked(UUID player) { return WALKED.getOrDefault(player, 0.0); }
    public static void addWalked(UUID player, double dist) {
        WALKED.merge(player, dist, Double::sum);
        syncToData();
    }

    public static void addZombieType(UUID player, String type) {
        ZOMBIE_TYPES_KILLED.computeIfAbsent(player, k -> new HashSet<>()).add(type);
        syncToData();
    }

    public static int getZombieTypesCount(UUID player) {
        return ZOMBIE_TYPES_KILLED.getOrDefault(player, Set.of()).size();
    }

    public static boolean isCompleted(UUID player, String questId) {
        return COMPLETED.getOrDefault(player, Set.of()).contains(questId);
    }

    public static void markCompleted(UUID player, String questId) {
        COMPLETED.computeIfAbsent(player, k -> new HashSet<>()).add(questId);
        syncToData();
    }

    public static boolean hasNoteDropped(UUID player) {
        return NOTE_DROPPED.contains(player);
    }

    public static void setNoteDropped(UUID player) {
        NOTE_DROPPED.add(player);
        syncToData();
    }

    public static Quest getQuest(String id) {
        for (Quest q : QUESTS) if (q.id().equals(id)) return q;
        return null;
    }

    public static int getProgress(UUID player, Quest q) {
        if (isCompleted(player, q.id())) return Math.max(1, q.target());
        return switch (q.type()) {
            case KILL_ZOMBIE -> Math.min(getKills(player), q.target());
            case WALK_DISTANCE -> Math.min((int) getWalked(player), q.target());
            case KILL_ALL_TYPES -> Math.min(getZombieTypesCount(player), q.target());
            case NOTE_DROP -> hasNoteDropped(player) ? 1 : 0;
            default -> 0;
        };
    }

    public static boolean matchesItem(Quest q, String id) {
        if (q.itemId() == null) return false;
        return switch (q.id()) {
            case "q2" -> id.contains("garland");
            case "q6" -> id.equals("minecraft:gunpowder");
            case "q7" -> id.startsWith("tacz:");
            case "q13" -> id.startsWith("superbwarfare:");
            case "q21" -> id.contains("uranium") && id.contains("ore");
            case "q22" -> id.contains("enriched") && id.contains("uranium");
            case "q23" -> id.contains("plutonium");
            case "q24" -> id.contains("nuclear") || id.contains("thermonuclear");
            case "q25" -> id.contains("hermetic") || id.contains("vault");
            default -> id.startsWith(q.itemId());
        };
    }
}
