package com.lastshelter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class QuestScreen extends Screen {
    private int mainTab = 0;
    private int activeTab = 0;
    private String selectedQuestId = null;
    private double detailScroll = 0;
    private double lastMaxScroll = 0;
    private double guideScroll = 0;
    private double lastGuideMaxScroll = 0;

    private static final String[] MAIN_NAMES = {"ЗАДАНИЯ", "ОРУЖЕЙНОЕ", "ВОЕННОЕ", "ЯДЕРНОЕ"};
    private static final int[] MAIN_COLORS = {0xE0A030, 0xE08A2E, 0xBF3F3F, 0xD9C22E};

    @FunctionalInterface
    private interface ElementRenderer {
        int render(GuiGraphics g, int x, int y, int width, long now);
    }

    private record SizedEntry(int height, ElementRenderer renderer) {}

    public QuestScreen() {
        super(Component.literal("LAST SHELTER"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {}

    private boolean inTab(QuestManager.Quest q, int tab) {
        return q.group().equals(QuestManager.GROUPS.get(tab));
    }

    private void ensureSelection(UUID uuid) {
        if (selectedQuestId != null) {
            QuestManager.Quest q = QuestManager.getQuest(selectedQuestId);
            if (q != null && inTab(q, activeTab)) return;
        }
        selectedQuestId = null;
        for (var q : QuestManager.QUESTS) {
            if (!inTab(q, activeTab)) continue;
            if (!QuestManager.isCompleted(uuid, q.id())) {
                selectedQuestId = q.id();
                return;
            }
        }
        for (var q : QuestManager.QUESTS) {
            if (inTab(q, activeTab)) {
                selectedQuestId = q.id();
                return;
            }
        }
    }

    private String itemName(QuestManager.Quest q) {
        ItemStack s = QuestVisuals.getPrimaryItem(q);
        return s.isEmpty() ? "неизвестный предмет" : s.getHoverName().getString();
    }

    private String buildDetails(UUID uuid, QuestManager.Quest q) {
        int prog = QuestManager.getProgress(uuid, q);
        StringBuilder sb = new StringBuilder();
        sb.append(q.hint()).append("\n\n");
        sb.append("§eЦЕЛЬ: §f");
        switch (q.type()) {
            case AUTO -> sb.append("Принять приказ штаба SURICAT и приступить к операции в секторе №23.");
            case HIT_MOB -> sb.append("Нанести удар любому мобу.");
            case KILL_ANY -> sb.append("Убить любого моба.");
            case KILL_ZOMBIE -> sb.append("Убить ").append(q.target()).append(" зомби. Прогресс: ")
                .append(prog).append("/").append(q.target()).append(".");
            case KILL_ALL_TYPES -> sb.append("Убить ").append(q.target()).append(" разных видов зомби. Убито видов: ")
                .append(prog).append("/").append(q.target()).append(".");
            case HAVE_ITEM -> sb.append("Добыть и держать в инвентаре: ").append(itemName(q)).append(".");
            case FIND_ITEM -> sb.append("Найти: ").append(itemName(q)).append(".");
            case WATCH_ZOMBIE -> sb.append("Взглянуть на любого зомби.");
            case GET_INFECTED -> sb.append("Получить урон или заражение от зомби.");
            case DIE_AND_RESPAWN -> sb.append("Погибнуть и возродиться.");
            case FIND_VILLAGE -> sb.append("Обнаружить деревню.");
            case FIND_LOST_CITY -> sb.append("Обнаружить заброшенную деревню или город из The Lost Cities.");
            case ANY_EXPLOSION -> sb.append("Стать свидетелем любого взрыва в мире.");
            case WALK_DISTANCE -> sb.append("Преодолеть ").append(q.target()).append(" блоков любым способом. Пройдено: ")
                .append(prog).append("/").append(q.target()).append(".");
            case NOTE_DROP -> sb.append("Убить зомби и получить предсмертную записку (шанс 1 к 100).");
            case ARM_BOMB -> sb.append("Активировать таймер на ядерной или термоядерной бомбе.");
        }
        sb.append("\n\n§7Группа: §f").append(q.group().isEmpty() ? "Финал" : q.group());
        if (QuestManager.isCompleted(uuid, q.id())) {
            sb.append("\n§aСтатус: ВЫПОЛНЕНО");
        } else {
            sb.append("\n§eСтатус: АКТИВНО");
        }
        return sb.toString();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        int w = Math.min(620, this.width - 20);
        int h = Math.min(360, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        g.fill(x0 - 2, y0 - 2, x0 + w + 2, y0 + h + 2, 0xFF0A0D10);
        g.fill(x0, y0, x0 + w, y0 + h, 0xFF12171C);
        g.fill(x0, y0, x0 + w, y0 + 22, 0xFF181F26);
        g.fill(x0, y0, x0 + w, y0 + 2, 0xFFE0A030);

        QuestVisuals.drawHazardStripes(g, x0 + w - 76, y0 + 4, 68, 14, 0xFFE0A030, 0xFF101418, (int)(now / 120));

        g.drawString(this.font, "§6SURICAT // LAST SHELTER TERMINAL", x0 + 8, y0 + 6, 0xFFFFFF);
        if ((now / 1100) % 2 == 0) {
            g.drawString(this.font, "§c● LIVE", x0 + w - 128, y0 + 6, 0xFFFF4040);
        }

        int mainTabY = y0 + 26;
        int mainTabH = 22;
        int mainTabW = (w - 12) / 4;
        for (int i = 0; i < 4; i++) {
            int tx = x0 + 6 + i * mainTabW;
            boolean active = i == mainTab;
            boolean hover = mouseX >= tx && mouseX <= tx + mainTabW - 2 && mouseY >= mainTabY && mouseY <= mainTabY + mainTabH;
            int color = MAIN_COLORS[i];
            g.fill(tx, mainTabY, tx + mainTabW - 2, mainTabY + mainTabH,
                active ? 0xFF232B32 : (hover ? 0xFF1D242B : 0xFF151A20));
            if (active) {
                g.fill(tx, mainTabY + mainTabH - 2, tx + mainTabW - 2, mainTabY + mainTabH, color | 0xFF000000);
                g.fill(tx, mainTabY, tx + 3, mainTabY + mainTabH, color | 0xFF000000);
            }
            g.drawString(this.font, "§l" + MAIN_NAMES[i], tx + 8, mainTabY + 6,
                active ? color : (hover ? 0xFFFFFF : 0xAAAAAA));
        }

        if (mainTab == 0) {
            renderQuestsView(g, x0, y0, w, h, mouseX, mouseY, now);
        } else if (mainTab == 1) {
            renderGuideList(g, x0 + 6, y0 + 50, w - 12, h - 68, "ОРУЖЕЙНОЕ ДЕЛО // TIMELESS & CLASSICS GUNS", MAIN_COLORS[1], buildTaczEntries(), now);
        } else if (mainTab == 2) {
            renderGuideList(g, x0 + 6, y0 + 50, w - 12, h - 68, "ВОЕННОЕ ДЕЛО // SUPERB WARFARE", MAIN_COLORS[2], buildSuperbEntries(), now);
        } else {
            renderGuideList(g, x0 + 6, y0 + 50, w - 12, h - 68, "ЯДЕРНОЕ ДЕЛО // KILOTON", MAIN_COLORS[3], buildKilotonEntries(), now);
        }

        g.fill(x0, y0 + h - 18, x0 + w, y0 + h, 0xFF181F26);
        g.fill(x0, y0 + h - 18, x0 + w, y0 + h - 17, 0x40FFFFFF);
        String hint;
        if (mainTab == 0) {
            hint = "§7[ЛКМ] выбор / вкладка   [1-6 / Tab] группы   [Q / E] разделы   [J / ESC] закрыть";
        } else {
            hint = "§7[ЛКМ] вкладка   [колесо] прокрутка   [Q / E] разделы   [J / ESC] закрыть";
        }
        g.drawString(this.font, hint, x0 + 8, y0 + h - 12, 0xAAAAAA);
        if ((now / 900) % 2 == 0) {
            g.drawString(this.font, "§6█", x0 + w - 16, y0 + h - 12, 0xFFE0A030);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderGuideList(GuiGraphics g, int contentX, int contentY, int contentW, int contentH,
                                 String title, int accentColor, List<SizedEntry> entries, long now) {
        g.fill(contentX, contentY, contentX + contentW, contentY + 20, 0xFF161D23);
        g.fill(contentX, contentY, contentX + 3, contentY + 20, accentColor | 0xFF000000);
        g.drawString(this.font, "§6" + title, contentX + 8, contentY + 6, 0xFFFFFF);

        int textX = contentX + 6;
        int textY = contentY + 28;
        int textW = contentW - 18;
        int textBottom = contentY + contentH - 4;
        int viewH = textBottom - textY;

        g.fill(contentX, contentY + 22, contentX + contentW, contentY + contentH, 0xFF10151A);

        int totalH = 4;
        for (SizedEntry e : entries) totalH += e.height() + 4;

        double maxScroll = Math.max(0, totalH - viewH);
        lastGuideMaxScroll = maxScroll;
        if (guideScroll > maxScroll) guideScroll = maxScroll;
        if (guideScroll < 0) guideScroll = 0;

        g.enableScissor(textX, textY, textX + textW, textBottom);
        int y = textY - (int) guideScroll + 2;
        for (SizedEntry e : entries) {
            if (y + e.height() >= textY && y <= textBottom) {
                e.renderer().render(g, textX, y, textW, now);
            }
            y += e.height() + 4;
        }
        g.disableScissor();

        if (maxScroll > 0) {
            int trackX = contentX + contentW - 5;
            g.fill(trackX, textY, trackX + 3, textBottom, 0xFF0A0D10);
            int thumbH = Math.max(12, (int)(viewH * ((float)viewH / totalH)));
            int thumbY = textY + (int)((viewH - thumbH) * (guideScroll / maxScroll));
            g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, accentColor | 0xFF000000);
        }
    }

    private int drawBanner(GuiGraphics g, int x, int y, int width, String title, int color, String iconKey, long now) {
        QuestVisuals.drawBanner(g, x, y, width, 20, color, iconKey, now);
        g.drawString(this.font, "§l" + title, x + 8, y + 6, 0xFFFFFF, false);
        return 22;
    }

    private int drawText(GuiGraphics g, int x, int y, int width, String text) {
        List<FormattedCharSequence> lines = this.font.split(Component.literal(text), width);
        int ly = y;
        for (var line : lines) {
            g.drawString(this.font, line, x, ly, 0xCCCCCC, false);
            ly += 10;
        }
        return lines.size() * 10 + 2;
    }

    private int drawItemRow(GuiGraphics g, int x, int y, ItemStack icon, String line1, String line2) {
        g.fill(x, y, x + 16, y + 16, 0xFF1A2229);
        g.fill(x, y, x + 16, y + 1, 0xFF2E3A44);
        if (icon != null && !icon.isEmpty()) g.renderItem(icon, x, y);
        g.drawString(this.font, line1, x + 22, y + 1, 0xFFFFFF, false);
        if (line2 != null && !line2.isEmpty()) {
            g.drawString(this.font, line2, x + 22, y + 10, 0xAAAAAA, false);
            return 22;
        }
        return 18;
    }

    private int drawRecipe(GuiGraphics g, int x, int y, String title, ItemStack[] grid, ItemStack out, int color) {
        g.drawString(this.font, "§f" + title, x, y, 0xFFFFFF);
        int gy = y + 12;
        int cell = 16;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int sx = x + c * cell;
                int sy = gy + r * cell;
                g.fill(sx, sy, sx + cell - 1, sy + cell - 1, 0xFF1A2229);
                g.fill(sx, sy, sx + cell - 1, sy + 1, 0xFF2E3A44);
                ItemStack ing = grid[r * 3 + c];
                if (ing != null && !ing.isEmpty()) g.renderItem(ing, sx + 1, sy + 1);
            }
        }
        int arrowX = x + 3 * cell + 6;
        g.drawString(this.font, "§7>>", arrowX, gy + 20, 0xAAAAAA);
        int outX = arrowX + 18;
        int outY = gy + 16;
        g.fill(outX, outY, outX + 20, outY + 20, 0xFF1A2229);
        g.fill(outX, outY, outX + 20, outY + 1, color | 0xFF000000);
        if (out != null && !out.isEmpty()) g.renderItem(out, outX + 2, outY + 2);
        return 62;
    }

    private List<SizedEntry> buildTaczEntries() {
        int color = MAIN_COLORS[1];
        List<SizedEntry> list = new ArrayList<>();

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ВЕРСТАКИ ОРУЖЕЙНИКА", color, "gunsmith", t)));
        list.add(new SizedEntry(64, (g, x, y, w, t) -> drawRecipe(g, x, y, "Оружейный верстак (Gun Smith Table)",
            new ItemStack[]{
                QuestVisuals.getMaterial("logs"), QuestVisuals.getMaterial("logs"), QuestVisuals.getMaterial("logs"),
                QuestVisuals.getMaterial("iron"), QuestVisuals.getMaterial("iron_block"), QuestVisuals.getMaterial("iron"),
                QuestVisuals.getMaterial("iron"), ItemStack.EMPTY, QuestVisuals.getMaterial("iron")
            }, QuestVisuals.getTable("gun_smith", Items.CRAFTING_TABLE), color)));
        list.add(new SizedEntry(64, (g, x, y, w, t) -> drawRecipe(g, x, y, "Стол сборки боеприпасов (Ammo Assembly Table)",
            new ItemStack[]{
                QuestVisuals.getMaterial("copper"), QuestVisuals.getMaterial("copper"), ItemStack.EMPTY,
                QuestVisuals.getMaterial("iron"), QuestVisuals.getMaterial("ammo_box"), ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY
            }, QuestVisuals.getTable("ammo_assembly", Items.CRAFTING_TABLE), color)));
        list.add(new SizedEntry(64, (g, x, y, w, t) -> drawRecipe(g, x, y, "Верстак снаряжения (Attachment Table)",
            new ItemStack[]{
                QuestVisuals.getMaterial("glass"), QuestVisuals.getMaterial("redstone_torch"), QuestVisuals.getMaterial("glass"),
                QuestVisuals.getMaterial("glass"), ItemStack.EMPTY, QuestVisuals.getMaterial("glass"),
                QuestVisuals.getMaterial("iron"), QuestVisuals.getMaterial("chest"), QuestVisuals.getMaterial("iron")
            }, QuestVisuals.getTable("attachment", Items.CRAFTING_TABLE), color)));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ПИСТОЛЕТЫ И ПП", color, "gun", t)));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczGun("tacz:glock_17", Items.CROSSBOW), "§fGlock 17", "§716 железа • 9mm • магазин 17 патронов")));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczGun("tacz:ak47", Items.BOW), "§fAKM", "§738 железа, 6 лазурита, 10 брёвен • 7.62x39")));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczGun("tacz:m4a1", Items.BOW), "§fM4A1", "§764 железа, 16 золота, 8 кварца • 5.56x45")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "СНАЙПЕРСКИЕ ВИНТОВКИ", color, "gun", t)));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczGun("tacz:m700", Items.SPECTRAL_ARROW), "§fM700", "§745 железа, 4 золота, 1 алмаз • урон 24 (x2 в голову)")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ДРОБОВИКИ", color, "shotgun", t)));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczGun("tacz:spas12", Items.BOW), "§fSPAS-12", "§764 железа, 12 золота, 1 алмаз, 8 лазурита • 12 Gauge")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ПУЛЕМЁТЫ И ТЯЖЁЛОЕ", color, "gun", t)));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczGun("tacz:rpk", Items.CROSSBOW), "§fRPK", "§756 железа, 12 брёвен, 8 золота, 8 кварца • 7.62")));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczGun("tacz:rpg7", Items.FIRE_CHARGE), "§fRPG-7", "§770 железа, 8 золота, 4 лазурита, 10 брёвен")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ПАТРОНЫ И ЯЩИКИ", color, "ammo", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczAmmo("9mm", Items.GUNPOWDER), "§f9mm", "§71 крафт = 50 патронов (10 меди + 2 пороха)")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczAmmo("556", Items.GUNPOWDER), "§f5.56x45mm", "§7Аналогично, больше ресурсов")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczAmmo("762", Items.GUNPOWDER), "§f7.62x39mm", "§7Аналогично, больше ресурсов")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczAmmo("12g", Items.GUNPOWDER), "§f12 Gauge", "§71 крафт = 18 патронов (15 меди + порох)")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.getTaczAmmo("rpg", Items.FIRE_CHARGE), "§fРакета RPG-7", "§71 крафт = 3 ракеты (30 меди + 12 пороха)")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "МОДУЛИ (ATTACHMENT TABLE)", color, "attachment", t)));
        list.add(new SizedEntry(44, (g, x, y, w, t) -> drawText(g, x, y, w,
            "§f95 модулей в 6 вкладках: Прицелы, Дульные устройства, Приклады, Рукоятки, Магазины, Лазеры.\n§fУстановка модулей — клавиша Z. Пример: DZJ-08 — 6 железа, 4 стекла, 2 редстоуна, 8 самородков.")));

        return list;
    }

    private List<SizedEntry> buildSuperbEntries() {
        int color = MAIN_COLORS[2];
        List<SizedEntry> list = new ArrayList<>();

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "РУДА, МОЛОТ И СТАЛЬ", color, "ore", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbGalena(), "§fГалена (Galena) §7— Y=36..бедрок", "§7Плавка → Свинцовый слиток (патроны для дробовика)")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbScheelite(), "§fШеелит (Scheelite) §7— ниже Y=48", "§7Плавка в плавильной печи → Вольфрамовый слиток")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbSilver(), "§fСеребряная руда §7— самая редкая", "§7Используется для модулей (Perks)")));
        list.add(new SizedEntry(64, (g, x, y, w, t) -> drawRecipe(g, x, y, "Молот (Hammer) — инструмент для крафта",
            new ItemStack[]{
                QuestVisuals.getMaterial("iron"), QuestVisuals.getMaterial("iron_block"), QuestVisuals.getMaterial("iron"),
                new ItemStack(Items.STICK), ItemStack.EMPTY, new ItemStack(Items.STICK),
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY
            }, QuestVisuals.superbHammer(), color)));
        list.add(new SizedEntry(18, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbCopperPlate(), "§fМедь + Молот = Медная пластина", null)));
        list.add(new SizedEntry(18, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbIronPowder(), "§fЖелезо + Молот = Железный порошок", null)));
        list.add(new SizedEntry(18, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbCoalPowder(), "§fУголь + Молот = Угольный порошок", null)));
        list.add(new SizedEntry(18, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbSteel(), "§fЖелезо-угольный порошок → Плавильная печь → Сталь", null)));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ЧЕРТЕЖИ И МАТЕРИАЛЫ", color, "blueprint", t)));
        String[] bpNames = {"Обычный (Белый)", "Редкий (Синий)", "Эпический (Фиолетовый)", "Легендарный (Оранжевый)"};
        String[] bpWeapons = {
            "GLOCK-17, MP-443, M1911A1, Marlin-1894",
            "AK-47, M4A1, M870, KAR-98K, RPG-7",
            "Vector, MK-14EBR, M60, AWM, IGLA-9K38",
            "AA-12, NTW-20, M134 Minigun, Javelin"
        };
        for (int i = 0; i < 4; i++) {
            final int tier = i;
            list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbBlueprint(tier), "§fЧертёж: " + bpNames[tier], "§7Оружие: " + bpWeapons[tier])));
        }
        list.add(new SizedEntry(64, (g, x, y, w, t) -> drawRecipe(g, x, y, "Цементированный карбид (Cemented Carbide)",
            new ItemStack[]{
                QuestVisuals.superbTungstenPowder(), QuestVisuals.superbTungstenPowder(), QuestVisuals.superbTungstenPowder(),
                QuestVisuals.superbTungstenPowder(), QuestVisuals.superbIronPowder(), QuestVisuals.superbTungstenPowder(),
                QuestVisuals.superbTungstenPowder(), QuestVisuals.superbTungstenPowder(), QuestVisuals.superbCoalPowder()
            }, QuestVisuals.superbCarbide(), color)));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ПЕРВОЕ ОРУЖИЕ И ПАТРОНЫ", color, "shotgun", t)));
        list.add(new SizedEntry(64, (g, x, y, w, t) -> drawRecipe(g, x, y, "Дробовик (Homemade Shotgun) — без чертежа",
            new ItemStack[]{
                QuestVisuals.superbIronBarrel(), new ItemStack(Items.FLINT_AND_STEEL), QuestVisuals.superbIronBarrel(),
                new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.REDSTONE), new ItemStack(Items.OAK_PLANKS),
                new ItemStack(Items.OAK_PLANKS), ItemStack.EMPTY, new ItemStack(Items.OAK_PLANKS)
            }, QuestVisuals.superbHomemadeShotgun(), color)));
        list.add(new SizedEntry(18, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbIronBarrel(), "§fЖелезный ствол = 3 железных слитка в ряд", null)));
        String[] ammoNames = {"Пистолетные", "Винтовочные", "Дробовые", "Снайперские", "Тяжёлые"};
        String[] ammoDesc = {
            "Медный слиток → 64 шт.",
            "Стальной слиток → 48 шт.",
            "Свинцовый слиток → 24 шт.",
            "Вольфрамовый слиток → зависит от версии",
            "Смесь металлов → зависит от версии"
        };
        String[] ammoKey = {"pistol", "rifle", "shotgun", "sniper", "heavy"};
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbAmmo(ammoKey[idx]), "§fПатроны: " + ammoNames[idx], "§7" + ammoDesc[idx])));
        }
        list.add(new SizedEntry(18, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbPrimer(), "§fКапсюль (Primer) = Кремень + Медная пластина", null)));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ПРОКАЧКА И МОДУЛИ", color, "attachment", t)));
        list.add(new SizedEntry(36, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbReforgeTable(), "§fВерстак перековки (Gun Reforge Table)", "§7Нужен Древний процессор (сундуки Древнего города, 40%)")));
        list.add(new SizedEntry(30, (g, x, y, w, t) -> drawText(g, x, y, w, "§fМодули: Боеприпас, Функциональный, Урон. Макс. уровень 50. Некоторые покупаются у Оружейного жителя.")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ТЕХНИКА И АРТИЛЛЕРИЯ", color, "vehicle", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbVehicleTable(), "§fВерстак сборки техники (Vehicle Assembling Table)", "§7Танки, вертолёты и БТР. Развёртывание через Лом (Crowbar)")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbChargingStation(), "§fЗарядная станция (Charging Station)", "§7Питает технику через FE или топливо")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.superbCrowbar(), "§fЛом (Crowbar)", "§7Установка и упаковка техники в контейнеры")));
        list.add(new SizedEntry(30, (g, x, y, w, t) -> drawText(g, x, y, w, "§fТяжёлая артиллерия (пушки, миномёты, 5\"/54 Mk42) — чертежи в лесных особняках и городах Энда.")));

        return list;
    }

    private List<SizedEntry> buildKilotonEntries() {
        List<SizedEntry> list = new ArrayList<>();

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "POWER // ЭНЕРГОСЕТЬ", 0x1E4A7A, "power", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonSolar(), "§fСолнечные панели (Power)", "§7Работают на Forge Energy (FE). Можно использовать любые энергомоды.")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonCable(), "§fКабели мода", "§7Передают до 1 000 000 FE/t между станками.")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "FISSION // УРАН И ОБОГАЩЕНИЕ", 0x1A4A8A, "fission", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonUraniumOre(), "§fУрановая руда", "§7Основной ресурс ядерной программы. Ищи глубоко под землёй")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonMill(), "§fУрановая мельница (Uranium Mill)", "§7Первый этап переработки руды")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonCentrifuge(), "§fКаскады газовых центрифуг", "§7Обогащение урана до оружейного")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonBreeder(), "§fРеактор-размножитель (Breeder Reactor)", "§7Наработка плутония из урана")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonFoundry(), "§fЛитейная сердечников (Core Foundry)", "§7Отливка ядерных сердечников для бомб")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "BOMBS // БОЕГОЛОВКИ", 0x6A2010, "bomb", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonNuclearBomb(), "§fЯдерная бомба (Nuclear Bomb)", "§7До 6 уран/плутониевых сердечников: от 50 т до 115 кт")));
        list.add(new SizedEntry(30, (g, x, y, w, t) -> drawText(g, x, y, w, "§fАктивация: обратный отсчёт, красная кнопка под крышкой, дистанционный детонатор с 6-значным кодом.")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonCore(), "§fЯдро бомбы (Core)", "§7Урановый или плутониевый сердечник из Литейной")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "FUSION // ТЕРМОЯД", 0x3A1A5A, "fusion", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonThermoBomb(), "§fТермоядерная бомба (Thermonuclear Bomb)", "§7Двухступенчатая, дейтерид лития-6. До 15 мегатонн")));
        list.add(new SizedEntry(30, (g, x, y, w, t) -> drawText(g, x, y, w, "§fРеальная двухступенчатая конструкция: плутониевый запал + термоядерное топливо.")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "MISSILES // РАКЕТЫ И ПУСК", 0x1A3A6A, "missile", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonTacticalMissile(), "§fТактическая ракета", "§7Дальность 20 км")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonIcbm(), "§fМБР / Тяжёлая МБР (Heavy ICBM)", "§7Дальность x3 / платформа 3×3 с башней, мощность 15 Мт")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonLaunchPad(), "§fПусковая платформа / шахта", "§7Позволяет производить залповые пуски через пульты управления")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonConsole(), "§fПульт управления (Launch Console)", "§7Правило двух человек: двум игрокам нужно повернуть ключи")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonDesignator(), "§fЛазерный целеуказатель (Laser Designator)", "§7Наводит связанные пусковые установки на цель")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "AIR DEFENSE // ПРО", 0x0E3A1A, "radar", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonRadar(), "§fРадар ПРО", "§7Отображает приближающиеся ракеты (зелёное свечение)")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonInterceptor(), "§fБатарея перехватчиков (Interceptor)", "§7Сбивает вражеские ракеты — без ядерного взрыва")));
        list.add(new SizedEntry(24, (g, x, y, w, t) -> drawText(g, x, y, w, "§fТакже: датчики взрыва и сирены воздушной тревоги для предупреждения об угрозе.")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "PROTECTION // ЗАЩИТА", 0xC8A010, "radiation", t)));
        list.add(new SizedEntry(40, (g, x, y, w, t) -> drawText(g, x, y, w,
            "§fПоследствия: радиоактивные осадки (дрейфуют по ветру и распадаются), радиационная болезнь, «чёрные дожди» и «Красный лес». Незагруженные чанки получат урон при следующей загрузке.")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonHazmat(), "§fКостюм химзащиты (Hazmat Suit)", "§7Базовая защита от радиации в зоне заражения")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonExosuit(), "§fЭкзокостюм (Exosuit)", "§7Усиленная защита от радиации и урона")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonShower(), "§fДезактивационный душ (Decontamination Shower)", "§7Очищает от накопленной радиации")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonIodide(), "§fЙодид калия (Potassium Iodide)", "§7Снижает эффект радиационного поражения")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonGeiger(), "§fСчётчик Гейгера (Geiger Counter)", "§7Мониторинг уровня радиации вокруг")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "BUNKER // УБЕЖИЩЕ", 0x4A5560, "bunker", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonSurveyMeter(), "§fИзмеритель убежища (Shelter Survey Meter)", "§7Показывает слабые места бункера")));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonVaultDoor(), "§fВзрывозащитная дверь 3×3 / 5×5", "§7Выдерживает давление до 2 000 psi")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "AFTERMATH // ПОСЛЕДСТВИЯ", 0x3A2A1A, "aftermath", t)));
        list.add(new SizedEntry(40, (g, x, y, w, t) -> drawText(g, x, y, w,
            "§fРадиоактивные осадки дрейфуют по ветру и со временем распадаются. «Красный лес» и «чёрные дожди» меняют мир после удара.")));
        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "ESCALATION // ВОЙНА С ИИ-ФРАКЦИЕЙ", 0x4A3A2A, "hq", t)));
        list.add(new SizedEntry(20, (g, x, y, w, t) -> drawItemRow(g, x, y, QuestVisuals.kilotonCommandCenter(), "§fВойна с ИИ-фракцией", "§7Фракция «живёт» в сохранении мира и ведёт свою ядерную программу")));
        list.add(new SizedEntry(40, (g, x, y, w, t) -> drawText(g, x, y, w,
            "§fКаждый ваш взрыв, пуск ракеты или убитый солдат приближает обнаружение базы. При обнаружении фракция наносит удар 10 кт — у вас 5 минут на эвакуацию или перехват. Цель: найти и уничтожить Штаб-квартиру (Command Center).")));

        list.add(new SizedEntry(22, (g, x, y, w, t) -> drawBanner(g, x, y, w, "КРАТКИЙ ИТОГ", 0x3A2A1A, "aftermath", t)));
        list.add(new SizedEntry(50, (g, x, y, w, t) -> drawText(g, x, y, w,
            "1. Постройте энергосеть, мельницу и центрифуги.\n2. Наладьте цикл: уран → обогащение → плутоний → сердечники.\n3. Соберите бомбу, проверьте мощность.\n4. Освойте ракеты и ПРО.\n5. Постройте бункер с гермодверями и защитой.")));

        return list;
    }

    private void renderQuestsView(GuiGraphics g, int x0, int y0, int w, int h, int mouseX, int mouseY, long now) {
        int tabCount = QuestManager.GROUPS.size();
        int tabY = y0 + 50;
        int tabH = 20;
        int tabW = (w - 12) / tabCount;
        for (int i = 0; i < tabCount; i++) {
            int tx = x0 + 6 + i * tabW;
            boolean active = i == activeTab;
            boolean hover = mouseX >= tx && mouseX <= tx + tabW - 2 && mouseY >= tabY && mouseY <= tabY + tabH;
            String group = QuestManager.GROUPS.get(i);
            int color = QuestManager.getGroupColor(group);
            g.fill(tx, tabY, tx + tabW - 2, tabY + tabH, active ? 0xFF232B32 : (hover ? 0xFF1D242B : 0xFF151A20));
            if (active) {
                g.fill(tx, tabY + tabH - 2, tx + tabW - 2, tabY + tabH, color | 0xFF000000);
                g.fill(tx, tabY, tx + 3, tabY + tabH, color | 0xFF000000);
            }
            g.drawString(this.font, shortName(i), tx + 6, tabY + 5, active ? color : (hover ? 0xFFFFFF : 0xAAAAAA));
        }

        int scanY = y0 + 74 + (int)((now / 80) % Math.max(1, h - 100));
        g.fill(x0 + 4, scanY, x0 + w - 4, scanY + 1, 0x14FFFFFF);

        var player = this.minecraft != null ? this.minecraft.player : null;
        if (player == null) return;
        UUID uuid = player.getUUID();
        String oldSel = selectedQuestId;
        ensureSelection(uuid);
        if (!Objects.equals(oldSel, selectedQuestId)) detailScroll = 0;

        int listX = x0 + 6;
        int listY = y0 + 74;
        int listW = 230;
        int listH = h - 96;

        g.fill(listX - 2, listY - 2, listX + listW + 2, listY + listH + 2, 0xFF0C1014);

        g.enableScissor(listX, listY, listX + listW, listY + listH);
        int rowH = 46;
        int gap = 4;
        int idx = 0;
        for (var q : QuestManager.QUESTS) {
            if (!inTab(q, activeTab)) continue;
            int ry = listY + idx * (rowH + gap);
            if (ry > listY + listH) break;
            boolean done = QuestManager.isCompleted(uuid, q.id());
            boolean selected = q.id().equals(selectedQuestId);
            boolean hover = mouseX >= listX && mouseX <= listX + listW && mouseY >= ry && mouseY <= ry + rowH;
            int color = QuestManager.getGroupColor(q.group());

            int rowBg = done ? 0xFF172E1E : (selected ? 0xFF222B32 : (hover ? 0xFF1B2228 : 0xFF14191E));
            g.fill(listX, ry, listX + listW, ry + rowH, rowBg);
            g.fill(listX, ry, listX + 3, ry + rowH, done ? 0xFF4FCF6F : color);

            Entity ent = QuestVisuals.getEntity(q);
            if (ent != null) {
                QuestVisuals.renderEntity(g, ent, listX + 21, ry + 43, 16.0f, now);
            } else {
                ItemStack icon = QuestVisuals.getPrimaryItem(q);
                if (!icon.isEmpty()) {
                    g.pose().pushPose();
                    g.pose().translate(listX + 6, ry + 10, 0);
                    g.pose().scale(1.75F, 1.75F, 1.0F);
                    g.renderItem(icon, 0, 0);
                    g.pose().popPose();
                }
            }

            String title = (done ? "§a✔ " : "§e▸ ") + q.title();
            g.drawString(this.font, this.font.plainSubstrByWidth(title, listW - 46), listX + 37, ry + 6,
                selected ? 0xFFFFFF : 0xDDDDDD);
            g.drawString(this.font, "§7" + this.font.plainSubstrByWidth(q.shortHint(), listW - 46), listX + 37, ry + 18, 0xAAAAAA);

            int prog = QuestManager.getProgress(uuid, q);
            int target = q.target();
            if (target > 0) {
                int barX = listX + 37;
                int barY = ry + 37;
                int barW = listW - 45;
                g.fill(barX, barY, barX + barW, barY + 3, 0xFF0C1014);
                int fillW = (int)(barW * Math.min(1f, (float)prog / target));
                g.fill(barX, barY, barX + fillW, barY + 3, done ? 0xFF4FCF6F : color);
            }
            idx++;
        }
        g.disableScissor();

        int detX = listX + listW + 8;
        int detW = x0 + w - detX - 6;
        int detY = listY;
        int detH = listH;

        g.fill(detX - 2, detY - 2, detX + detW + 2, detY + detH + 2, 0xFF0C1014);

        QuestManager.Quest sel = QuestManager.getQuest(selectedQuestId);
        if (sel != null) {
            g.enableScissor(detX, detY, detX + detW, detY + detH);
            int color = QuestManager.getGroupColor(sel.group());
            boolean done = QuestManager.isCompleted(uuid, sel.id());

            g.fill(detX, detY, detX + detW, detY + 20, 0xFF161D23);
            g.fill(detX, detY, detX + 3, detY + 20, done ? 0xFF4FCF6F : color);
            String qNum = String.format("§7#%s ", sel.id().replace("q", "0"));
            g.drawString(this.font, qNum + "§f" + sel.title(), detX + 8, detY + 6, 0xFFFFFF);
            String badge = done ? "§a[✔ ВЫПОЛНЕНО]" : "§e[АКТИВНО]";
            g.drawString(this.font, badge, detX + detW - this.font.width(badge) - 6, detY + 6, 0xFFFFFF);

            int lineY = detY + 26;
            List<FormattedCharSequence> lines = this.font.split(Component.literal(sel.hint()), detW - 12);
            for (int i = 0; i < Math.min(lines.size(), 2); i++) {
                g.drawString(this.font, lines.get(i), detX + 6, lineY, 0xCCCCCC);
                lineY += 10;
            }

            int boxY = detY + 52;
            int boxH = detH - 90;
            int itemBoxW = 130;
            int recBoxX = detX + itemBoxW + 6;
            int recBoxW = detW - itemBoxW - 12;

            g.fill(detX + 4, boxY, detX + 4 + itemBoxW, boxY + boxH, 0xFF10151A);
            g.fill(detX + 4, boxY, detX + 4 + itemBoxW, boxY + 1, 0x60FFFFFF);
            g.drawString(this.font, "§8ОБРАЗЕЦ / ЦЕЛЬ", detX + 8, boxY + 4, 0x777777);

            int px = detX + 4 + itemBoxW / 2;
            int bob = (int)(Math.sin(now / 850.0) * 1.8);

            Entity ent = QuestVisuals.getEntity(sel);
            if (ent != null) {
                QuestVisuals.renderEntity(g, ent, px, boxY + boxH - 10 + bob, 38.0f, now);
            } else {
                ItemStack preview = QuestVisuals.getPrimaryItem(sel);
                if (!preview.isEmpty()) {
                    int py = boxY + boxH / 2 - 16 + bob;
                    g.pose().pushPose();
                    g.pose().translate(px - 24, py, 0);
                    g.pose().scale(3.0F, 3.0F, 1.0F);
                    g.renderItem(preview, 0, 0);
                    g.pose().popPose();
                }
            }

            g.fill(recBoxX, boxY, recBoxX + recBoxW, boxY + boxH, 0xFF10151A);
            g.fill(recBoxX, boxY, recBoxX + recBoxW, boxY + 1, 0x60FFFFFF);

            QuestVisuals.RecipeData recipe = QuestVisuals.getRecipe(sel);
            int headerY;
            int descY;

            if (recipe != null) {
                g.drawString(this.font, "§8СХЕМА КРАФТА", recBoxX + 4, boxY + 4, 0x777777);
                int cell = 16;
                int gridSize = cell * 3;
                int gx = recBoxX + 6;
                int gy = boxY + 15;

                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        int sx = gx + c * cell;
                        int sy = gy + r * cell;
                        g.fill(sx, sy, sx + cell - 1, sy + cell - 1, 0xFF1A2229);
                        g.fill(sx, sy, sx + cell - 1, sy + 1, 0xFF2E3A44);
                        ItemStack ing = recipe.grid()[r * 3 + c];
                        if (ing != null && !ing.isEmpty()) {
                            g.renderItem(ing, sx + 1, sy + 1);
                        }
                    }
                }
                int arrowX = gx + gridSize + 5;
                int arrowY = gy + gridSize / 2 - 4;
                g.drawString(this.font, "§7>>", arrowX, arrowY, 0xAAAAAA);

                int outX = arrowX + 17;
                int outY = gy + gridSize / 2 - 8;
                g.fill(outX, outY, outX + 18, outY + 18, 0xFF1A2229);
                g.fill(outX, outY, outX + 18, outY + 1, color | 0xFF000000);
                if (!recipe.output().isEmpty()) {
                    g.renderItem(recipe.output(), outX + 1, outY + 1);
                }
                String outName = recipe.output().isEmpty() ? "?" : recipe.output().getHoverName().getString();
                g.drawString(this.font, "§f" + this.font.plainSubstrByWidth(outName, recBoxW - 8),
                    recBoxX + 4, boxY + 66, 0xCCCCCC);

                headerY = boxY + 78;
                descY = boxY + 89;
            } else {
                headerY = boxY + 4;
                descY = boxY + 15;
            }

            g.drawString(this.font, "§8ОПИСАНИЕ ЗАДАНИЯ / ЦЕЛЬ", recBoxX + 4, headerY, 0x777777);

            int descBottom = boxY + boxH - 12;
            int descH = Math.max(10, descBottom - descY);

            String details = buildDetails(uuid, sel);
            List<FormattedCharSequence> dLines = this.font.split(Component.literal(details), recBoxW - 16);
            int contentH = dLines.size() * 10;
            double maxScroll = Math.max(0, contentH - descH);
            lastMaxScroll = maxScroll;
            if (detailScroll > maxScroll) detailScroll = maxScroll;
            if (detailScroll < 0) detailScroll = 0;

            g.enableScissor(recBoxX + 2, descY, recBoxX + recBoxW - 4, descBottom);
            int startLineY = descY - (int)detailScroll;
            for (int i = 0; i < dLines.size(); i++) {
                int ly = startLineY + i * 10;
                if (ly + 10 < descY || ly > descBottom) continue;
                g.drawString(this.font, dLines.get(i), recBoxX + 5, ly, 0xCCCCCC, false);
            }
            g.disableScissor();

            if (maxScroll > 0) {
                int trackX = recBoxX + recBoxW - 5;
                g.fill(trackX, descY, trackX + 3, descBottom, 0xFF0A0D10);
                int trackH = descBottom - descY;
                int thumbH = Math.max(10, (int)(trackH * ((float)descH / contentH)));
                int thumbY = descY + (int)((trackH - thumbH) * (detailScroll / maxScroll));
                g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, color | 0xFF000000);
            }

            int prog = QuestManager.getProgress(uuid, sel);
            int target = sel.target();
            int barX = detX + 4;
            int barY = detY + detH - 18;
            int barW = detW - 8;
            g.drawString(this.font, "§7СТАТУС ВЫПОЛНЕНИЯ:", barX, barY - 11, 0xAAAAAA);
            g.fill(barX, barY, barX + barW, barY + 6, 0xFF0A0D10);
            if (target > 0) {
                int fillW = (int)(barW * Math.min(1f, (float)prog / target));
                g.fill(barX, barY, barX + fillW, barY + 6, done ? 0xFF4FCF6F : color);
                String pt = prog + " / " + target;
                g.drawString(this.font, "§f" + pt, barX + barW - this.font.width(pt), barY - 11, 0xFFFFFF);
            } else {
                g.fill(barX, barY, barX + (done ? barW : barW / 4), barY + 6, done ? 0xFF4FCF6F : color);
                String st = done ? "ВЫПОЛНЕНО" : "В ПРОЦЕССЕ";
                g.drawString(this.font, done ? "§a" + st : "§e" + st,
                    barX + barW - this.font.width(st), barY - 11, 0xFFFFFF);
            }

            g.disableScissor();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int w = Math.min(620, this.width - 20);
        int h = Math.min(360, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        if (mainTab == 0) {
            int listX = x0 + 6;
            int listY = y0 + 74;
            int listW = 230;
            int listH = h - 96;
            int detX = listX + listW + 8;
            int detW = x0 + w - detX - 6;
            if (mouseX >= detX && mouseX <= detX + detW && mouseY >= listY && mouseY <= listY + listH) {
                detailScroll = Math.max(0, Math.min(lastMaxScroll, detailScroll - scrollY * 16.0));
                return true;
            }
        } else {
            guideScroll = Math.max(0, Math.min(lastGuideMaxScroll, guideScroll - scrollY * 22.0));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = Math.min(620, this.width - 20);
        int h = Math.min(360, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        int mainTabY = y0 + 26;
        int mainTabH = 22;
        int mainTabW = (w - 12) / 4;
        for (int i = 0; i < 4; i++) {
            int tx = x0 + 6 + i * mainTabW;
            if (mouseX >= tx && mouseX <= tx + mainTabW - 2 && mouseY >= mainTabY && mouseY <= mainTabY + mainTabH) {
                if (mainTab != i) {
                    mainTab = i;
                    guideScroll = 0;
                    if (i == 0) detailScroll = 0;
                    playClick(1.2f);
                }
                return true;
            }
        }

        if (mainTab == 0) {
            int tabCount = QuestManager.GROUPS.size();
            int tabY = y0 + 50;
            int tabH = 20;
            int tabW = (w - 12) / tabCount;
            for (int i = 0; i < tabCount; i++) {
                int tx = x0 + 6 + i * tabW;
                if (mouseX >= tx && mouseX <= tx + tabW - 2 && mouseY >= tabY && mouseY <= tabY + tabH) {
                    if (activeTab != i) {
                        activeTab = i;
                        selectedQuestId = null;
                        detailScroll = 0;
                        playClick(1.2f);
                    }
                    return true;
                }
            }

            int listX = x0 + 6;
            int listY = y0 + 74;
            int listW = 230;
            int rowH = 46;
            int gap = 4;
            int idx = 0;
            for (var q : QuestManager.QUESTS) {
                if (!inTab(q, activeTab)) continue;
                int ry = listY + idx * (rowH + gap);
                if (mouseX >= listX && mouseX <= listX + listW && mouseY >= ry && mouseY <= ry + rowH) {
                    if (!q.id().equals(selectedQuestId)) detailScroll = 0;
                    selectedQuestId = q.id();
                    playClick(1.0f);
                    return true;
                }
                idx++;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 81) {
            mainTab = (mainTab + 3) % 4;
            guideScroll = 0;
            detailScroll = 0;
            playClick(1.2f);
            return true;
        }
        if (keyCode == 69) {
            mainTab = (mainTab + 1) % 4;
            guideScroll = 0;
            detailScroll = 0;
            playClick(1.2f);
            return true;
        }

        if (mainTab == 0) {
            int tabCount = QuestManager.GROUPS.size();
            if (keyCode == 258) {
                activeTab = (activeTab + 1) % tabCount;
                selectedQuestId = null;
                detailScroll = 0;
                playClick(1.2f);
                return true;
            }
            if (keyCode >= 49 && keyCode <= 54) {
                int idx = keyCode - 49;
                if (idx < tabCount) {
                    activeTab = idx;
                    selectedQuestId = null;
                    detailScroll = 0;
                    playClick(1.2f);
                    return true;
                }
            }
        }

        if (keyCode == 74) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void playClick(float pitch) {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
        }
    }

    private String shortName(int tab) {
        return switch (tab) {
            case 0 -> "НАЧАЛО";
            case 1 -> "КОНТАКТ";
            case 2 -> "ИССЛЕД.";
            case 3 -> "ОБОРОНА";
            case 4 -> "УНИЧТ.";
            default -> "ФИНАЛ";
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
