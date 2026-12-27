package com.lastshelter;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;

public class QuestEvents {
    private static final Set<UUID> HAS_DIED = new HashSet<>();
    private static final Map<UUID, Vec3> LAST_POS = new HashMap<>();
    public static final Map<UUID, QuestManager.Quest> LAST_COMPLETED = new HashMap<>();
    public static final Map<UUID, Long> LAST_COMPLETED_TIME = new HashMap<>();

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        ServerLevel overworld = event.getServer().overworld();
        QuestSavedData data = overworld.getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(QuestSavedData::new, QuestSavedData::load, null),
            "lastshelter_quests"
        );
        QuestManager.bindSavedData(data);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        QuestManager.clearAll();
        LAST_POS.clear();
        HAS_DIED.clear();
        LAST_COMPLETED.clear();
        LAST_COMPLETED_TIME.clear();
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.sendSystemMessage(Component.literal(
                "§eВы — тайный агент организации SURICAT. Ваша миссия: провести последнее уничтожение ЗОМБИ ЛИХОРАДКИ в секторе №23 западной Европы. Желаем вам удачи в исполнении вашей миссии..."));
            complete(player, "q1");
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity
                && event.getSource().getEntity() instanceof ServerPlayer player) {
            complete(player, "q3");
        }
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().getEntity() instanceof Zombie) {
            complete(player, "q9");
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof LivingEntity
                && event.getSource().getEntity() instanceof ServerPlayer player) {
            complete(player, "q4");
        }

        // Проверяем, является ли убитая сущность зомби или мобом из Mutants and Zombies
        if (!(event.getEntity() instanceof Zombie) && !isMutantsZombiesEntity(event.getEntity())) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        QuestManager.addKill(player.getUUID());
        int kills = QuestManager.getKills(player.getUUID());

        if (kills >= 10) complete(player, "q16");
        if (kills >= 25) complete(player, "q17");
        if (kills >= 50) complete(player, "q18");

        // Учитываем тип зомби (ванильный или из Mutants and Zombies)
        QuestManager.addZombieType(player.getUUID(), event.getEntity().getType().getDescriptionId());
        if (QuestManager.getZombieTypesCount(player.getUUID()) >= 6) {
            complete(player, "q19");
        }

        if (!QuestManager.isCompleted(player.getUUID(), "q20")
                && !QuestManager.hasNoteDropped(player.getUUID())
                && player.getRandom().nextInt(100) == 0) {
            ItemStack note = createNote();
            if (!note.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(
                    event.getEntity().level(),
                    event.getEntity().getX(),
                    event.getEntity().getY() + 0.5D,
                    event.getEntity().getZ(),
                    note
                );
                itemEntity.setDefaultPickUpDelay();
                boolean added = event.getEntity().level().addFreshEntity(itemEntity);
                if (added) {
                    QuestManager.setNoteDropped(player.getUUID());
                    complete(player, "q20");
                }
            }
        }
    }

    private static boolean isMutantsZombiesEntity(Entity entity) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id != null && id.getNamespace().equals("mutantszombies");
    }

    private static ItemStack createNote() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);

        List<String> pageTexts = List.of(
            "День 1. Я слышал, что в секторе №23 что-то происходит. Не поверил.",
            "День 3. Сосед перестал выходить из дома. Я слышал, как он ходит по комнате. Всю ночь.",
            "День 5. Он вышел. Его глаза были... пустыми. Я запер дверь.",
            "День 7. Воды нет. Электричества нет. Я слышу их на улице. Они не говорят. Они просто идут.",
            "День 9. Я укушен. Не сильно. Но я знаю, что это значит. Я уже чувствую, как холодеют пальцы.",
            "День 10. Если ты читаешь это — ты ещё жив. Значит, у тебя есть шанс. Не трать его.\n\nПрости, что не смог. — Неизвестный №22"
        );

        List<Filterable<Component>> pages = new ArrayList<>();
        for (String t : pageTexts) {
            pages.add(new Filterable<>(Component.literal(t), null));
        }

        WrittenBookContent content = new WrittenBookContent(
            new Filterable<>("Предсмертная записка", null),
            "Неизвестный №22",
            0,
            pages,
            true
        );
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, content);
        book.set(DataComponents.CUSTOM_NAME, Component.literal("§6Предсмертная записка"));

        List<Component> lore = new ArrayList<>();
        for (String t : pageTexts) {
            lore.add(Component.literal("§7" + t));
        }
        book.set(DataComponents.LORE, new ItemLore(lore));

        return book;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().isClientSide()) return;

        for (Zombie z : player.level().getEntitiesOfClass(Zombie.class, player.getBoundingBox().inflate(32))) {
            if (player.hasLineOfSight(z)) {
                complete(player, "q8");
                break;
            }
        }

        Vec3 current = player.position();
        Vec3 prev = LAST_POS.put(player.getUUID(), current);
        if (prev != null) {
            double dist = prev.distanceTo(current);
            if (dist > 0.0 && dist < 100.0) {
                QuestManager.addWalked(player.getUUID(), dist);
                if (QuestManager.getWalked(player.getUUID()) >= 10000) {
                    complete(player, "q15");
                }
            }
        }

        if (player.tickCount % 20 == 0) {
            try {
                var sm = player.serverLevel().structureManager();
                var structures = sm.getAllStructuresAt(player.blockPosition());
                if (structures != null && !structures.isEmpty()) {
                    var registry = player.serverLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
                    for (Structure structure : structures.keySet()) {
                        ResourceLocation key = registry.getKey(structure);
                        if (key != null) {
                            String path = key.getPath();
                            if (path.contains("lostcity") || path.contains("lost_cities")
                                    || path.contains("lost_city") || path.contains("abandoned")
                                    || path.contains("ruin") || path.contains("deserted")
                                    || path.contains("decayed")) {
                                complete(player, "q12");
                            } else if (path.contains("village")) {
                                complete(player, "q11");
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        checkInventory(player);
    }

    private static void checkInventory(ServerPlayer player) {
        var inv = player.getInventory();
        for (QuestManager.Quest q : QuestManager.QUESTS) {
            if (QuestManager.isCompleted(player.getUUID(), q.id())) continue;
            if (q.type() == QuestManager.QuestType.HAVE_ITEM
                    || q.type() == QuestManager.QuestType.FIND_ITEM) {
                for (ItemStack stack : inv.items) {
                    if (stack.isEmpty()) continue;
                    String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                    if (QuestManager.matchesItem(q, id)) {
                        complete(player, q.id());
                        break;
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                complete(player, "q14");
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HAS_DIED.add(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && HAS_DIED.contains(player.getUUID())) {
            complete(player, "q10");
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (id.contains("kiloton") && (id.contains("nuclear") || id.contains("thermonuclear"))) {
            complete(player, "q26");
        }
    }

    private static void complete(ServerPlayer player, String questId) {
        if (QuestManager.isCompleted(player.getUUID(), questId)) return;
        QuestManager.markCompleted(player.getUUID(), questId);
        QuestManager.Quest q = QuestManager.getQuest(questId);
        if (q != null) {
            LAST_COMPLETED.put(player.getUUID(), q);
            LAST_COMPLETED_TIME.put(player.getUUID(), System.currentTimeMillis());

            if (questId.equals("q26")) {
                playSound(player, "minecraft:entity.zombie.death", 1.5f, 0.5f);
                playSound(player, "minecraft:entity.zombie.ambient", 1.5f, 0.5f);
            } else {
                playSound(player, QuestManager.getGroupSound(q.group()), 1.0f, 1.0f);
            }
        }

        boolean allDone = QuestManager.QUESTS.stream()
                .allMatch(qq -> QuestManager.isCompleted(player.getUUID(), qq.id()));
        if (allDone) {
            playSound(player, "minecraft:entity.ender_dragon.growl", 1.0f, 1.0f);
        }
    }

    private static void playSound(ServerPlayer player, String id, float volume, float pitch) {
        try {
            ResourceLocation rl = ResourceLocation.parse(id);
            var holder = BuiltInRegistries.SOUND_EVENT.getHolder(rl);
            holder.ifPresent(h -> player.level().playSound(null, player.blockPosition(),
                h.value(), SoundSource.PLAYERS, volume, pitch));
        } catch (Exception ignored) {}
    }
}
