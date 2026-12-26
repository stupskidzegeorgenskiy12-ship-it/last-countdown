package com.lastshelter;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHurtEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.world.entity.Entity;

import java.util.*;

public class QuestEvents {
    private static final Map<UUID, UUID> LAST_ZOMBIE = new HashMap<>();
    private static final Map<UUID, Set<String>> KILLED_ZOMBIE_TYPES = new HashMap<>();
    private static final Set<UUID> HAS_DIED = new HashSet<>();

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        // Задание 3: ударить любого моба
        if (event.getEntity() instanceof LivingEntity && event.getSource().getEntity() instanceof ServerPlayer player) {
            complete(player, "q3");
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        // Задание 4: убить любого моба
        if (event.getEntity() instanceof LivingEntity && event.getSource().getEntity() instanceof ServerPlayer player) {
            complete(player, "q4");
        }

        if (!(event.getEntity() instanceof Zombie zombie)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        QuestManager.addKill(player.getUUID());
        int kills = QuestManager.getKills(player.getUUID());

        if (kills >= 10) complete(player, "q16");
        if (kills >= 25) complete(player, "q17");
        if (kills >= 50) complete(player, "q18");

        // Задание 19: все виды зомби
        String type = zombie.getType().getDescriptionId();
        KILLED_ZOMBIE_TYPES.computeIfAbsent(player.getUUID(), k -> new HashSet<>()).add(type);
        if (KILLED_ZOMBIE_TYPES.get(player.getUUID()).size() >= 6) {
            complete(player, "q19");
        }

        // Задание 20: предсмертная записка (шанс 1/100, один раз)
        if (!QuestManager.isCompleted(player.getUUID(), "q20")
                && !QuestManager.hasNoteDropped(player.getUUID())
                && player.getRandom().nextInt(100) == 0) {
            QuestManager.setNoteDropped(player.getUUID());
            ItemStack book = new ItemStack(net.minecraft.world.item.Items.WRITTEN_BOOK);
            // Текст книги
            var tag = book.getOrCreateTagElement("display");
            tag.putString("Title", "Предсмертная записка");
            tag.putString("Author", "Неизвестный №22");
            // Текст страниц
            var pages = new net.minecraft.nbt.ListTag();
            pages.add(net.minecraft.nbt.StringTag.valueOf(
                "{\"text\":\"День 1. Я слышал, что в секторе №23 что-то происходит. Не поверил.\"}"));
            pages.add(net.minecraft.nbt.StringTag.valueOf(
                "{\"text\":\"День 3. Сосед перестал выходить из дома. Я слышал, как он ходит по комнате. Всю ночь.\"}"));
            pages.add(net.minecraft.nbt.StringTag.valueOf(
                "{\"text\":\"День 5. Он вышел. Его глаза были... пустыми. Я запер дверь.\"}"));
            pages.add(net.minecraft.nbt.StringTag.valueOf(
                "{\"text\":\"День 7. Воды нет. Электричества нет. Я слышу их на улице. Они не говорят. Они просто идут.\"}"));
            pages.add(net.minecraft.nbt.StringTag.valueOf(
                "{\"text\":\"День 9. Я укушен. Не сильно. Но я знаю, что это значит. Я уже чувствую, как холодеют пальцы.\"}"));
            pages.add(net.minecraft.nbt.StringTag.valueOf(
                "{\"text\":\"День 10. Если ты читаешь это — ты ещё жив. Значит, у тебя есть шанс. Не трать его.\\n\\nПрости, что не смог. — Неизвестный №22\"}"));
            book.getOrCreateTag().put("pages", pages);
            player.spawnAtLocation(book);
            complete(player, "q20");
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().isClientSide()) return;

        // Задание 8: посмотреть на зомби
        var look = player.getLookAngle();
        var eye = player.getEyePosition();
        var end = eye.add(look.scale(32));
        var hit = player.level().clip(new net.minecraft.world.level.ClipContext(
            eye, end, net.minecraft.world.level.ClipContext.Block.OUTLINE,
            net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        // Упрощённо: проверяем ближайших зомби в поле зрения
        for (Zombie z : player.level().getEntitiesOfClass(Zombie.class, player.getBoundingBox().inflate(32))) {
            if (player.hasLineOfSight(z)) {
                complete(player, "q8");
                break;
            }
        }

        // Задание 15: пройденное расстояние
        double dist = player.getDeltaMovement().horizontalDistance();
        if (dist > 0.01) {
            QuestManager.addWalked(player.getUUID(), dist);
            if (QuestManager.getWalked(player.getUUID()) >= 10000) {
                complete(player, "q15");
            }
        }

        // Задания на предметы в инвентаре
        checkInventory(player);
    }

    private static void checkInventory(ServerPlayer player) {
        var inv = player.getInventory();
        for (Quest q : QuestManager.QUESTS) {
            if (QuestManager.isCompleted(player.getUUID(), q.id())) continue;
            if (q.type() == QuestManager.QuestType.HAVE_ITEM || q.type() == QuestManager.QuestType.FIND_ITEM) {
                for (ItemStack stack : inv.items) {
                    String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                    if (q.itemId() != null && id.startsWith(q.itemId())) {
                        complete(player, q.id());
                        break;
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        // Задание 14: любой взрыв
        for (Entity e : event.getAffectedEntities()) {
            if (e instanceof ServerPlayer player) {
                complete(player, "q14");
            }
        }
        // Задание 26: ядерный взрыв
        for (ServerPlayer player : event.getLevel().players()) {
            complete(player, "q26");
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HAS_DIED.add(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onRespawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && HAS_DIED.contains(player.getUUID())) {
            complete(player, "q10");
        }
    }

    private static void complete(ServerPlayer player, String questId) {
        if (QuestManager.isCompleted(player.getUUID(), questId)) return;
        QuestManager.markCompleted(player.getUUID(), questId);
        for (Quest q : QuestManager.QUESTS) {
            if (q.id().equals(questId)) {
                player.sendSystemMessage(Component.literal("§a[Задание выполнено] " + q.title()));
                break;
            }
        }

        // Если все 26 выполнены — финальное сообщение
        boolean allDone = QuestManager.QUESTS.stream()
            .allMatch(q -> QuestManager.isCompleted(player.getUUID(), q.id()));
        if (allDone) {
            player.sendSystemMessage(Component.literal(
                "§c§lМИССИЯ ВЫПОЛНЕНА. СЕКТОР №23 УНИЧТОЖЕН."));
        }
    }
}
