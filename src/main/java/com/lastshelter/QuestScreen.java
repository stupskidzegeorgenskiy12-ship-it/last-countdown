package com.lastshelter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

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

    private static final String GUIDE_TACZ =
        "§6ОРУЖЕЙНОЕ ДЕЛО // TIMELESS & CLASSICS GUNS\n\n" +
        "§fTaCZ — мод реалистичного огнестрельного оружия. Добавляет\n" +
        "десятки стволов с анимациями, магазинами, патронами и модулями.\n" +
        "Главная особенность — у всех пушек один общий ID, поэтому\n" +
        "конкретный ствол определяется компонентом оружия.\n\n" +
        "§e1. ВЕРСТАК ОРУЖЕЙНИКА\n" +
        "§fНайди или скрафти Оружейный верстак (Gunsmith Table) —\n" +
        "поиск в JEI по слову «gunsmith». На верстаке создаются\n" +
        "стволы, патроны, магазины и модули. Верстак ставят в базе,\n" +
        "он нужен для всего оружейного дела.\n\n" +
        "§e2. ПАТРОНЫ И КАЛИБРЫ\n" +
        "§fПатроны — отдельные предметы для каждого калибра.\n" +
        "Проверяй калибр в подсказке к оружию и к патронам.\n" +
        "Перезарядка: клавиша R (по умолчанию). Смена магазина —\n" +
        "отдельная клавиша, смотри в настройках управления.\n\n" +
        "§e3. СБОРКА ОРУЖИЯ\n" +
        "§fОружие собирается из компонентов: ресивер/корпус, ствол,\n" +
        "приклад, цевьё, магазин. После сборки оружие можно доработать:\n" +
        "открой инвентарь оружия (клавиша Y по умолчанию) и перетащи\n" +
        "модули в слоты.\n\n" +
        "§e4. МОДУЛИ И ПРИЦЕЛЫ\n" +
        "§fДоступны: прицелы (в т.ч. коллиматоры и оптику),\n" +
        "фонари, ДТК/глушители, лазерные целеуказатели, рукоятки,\n" +
        "тактические приклады. Глушитель снижает шум — зомби\n" +
        "реагируют на выстрелы, это важно в обороне.\n\n" +
        "§e5. ТИПЫ ОРУЖИЯ\n" +
        "§f- Пистолеты: ближний бой, быстрая смена, дешёвый патрон\n" +
        "§f- ПП: баланс скорости и урона на средней дистанции\n" +
        "§f- Винтовки: универсальный выбор, основной калибр\n" +
        "§f- Дробовики: против толпы в упор (5–10 блоков)\n" +
        "§f- Снайперские: дальний бой, редкий патрон, оптика\n" +
        "§f- Пулемёты: подавление орды, тяжёлый патрон, перегрев\n\n" +
        "§e6. ГДЕ ИСКАТЬ ОРУЖИЕ\n" +
        "§f- Крафт на Оружейном верстаке (основной путь)\n" +
        "§f- Луты в военных структурах (если есть мод на структуры)\n" +
        "§f- Сундуки в деревнях, аванпостах, бункерах\n\n" +
        "§e7. СОВЕТЫ ПО ЗОМБИ-АПОКАЛИПСИСУ\n" +
        "§f- Носи 2–3 ствола разного калибра (пистолет + винтовка)\n" +
        "§f- Экономь патроны: стреляй одиночными в голову\n" +
        "§f- Дробовик — против толпы на 5–10 блоков\n" +
        "§f- Прицел на винтовке — для дальнего боя в городах\n" +
        "§f- Глушитель — чтобы не собирать орду выстрелами\n" +
        "§f- Всегда имей запасной магазин в инвентаре оружия\n\n" +
        "§7Точные рецепты и клавиши — проверяй в JEI и в настройках\n" +
        "§7управления, они зависят от версии мода.";

    private static final String GUIDE_SUPERB =
        "§6ВОЕННОЕ ДЕЛО // SUPERB WARFARE\n\n" +
        "§fSuperb Warfare — современный военный мод. Добавляет\n" +
        "технику, вооружение, броню и снаряжение для ведения\n" +
        "войны в условиях апокалипсиса.\n\n" +
        "§e1. ЧТО ДОБАВЛЯЕТ МОД\n" +
        "§f- Стрелковое оружие: винтовки, ПП, пулемёты, снайперки\n" +
        "§f- Тяжёлое вооружение: РПГ, миномёты, гранатомёты, гранаты\n" +
        "§f- Бронетехника: танки, БТР, БМП, ЗРК\n" +
        "§f- Авиация: вертолёты, самолёты, дроны\n" +
        "§f- Броня и экипировка: шлемы, бронежилеты, разгрузки\n" +
        "§f- Инструменты, взрывчатка, инженерные блоки\n\n" +
        "§e2. ВОЕННЫЕ СТАНЦИИ И КРАФТ\n" +
        "§fМод добавляет собственные станции/верстаки. Многие рецепты\n" +
        "требуют сталь, алюминий, порох, электронику, компоненты\n" +
        "техники. Все рецепты ищи в JEI по названию предмета.\n\n" +
        "§e3. ОРУЖИЕ И БОЕПРИПАСЫ\n" +
        "§f- Стрелковое: свои модели, свои патроны\n" +
        "§f- РПГ: против техники и крупных скоплений зомби\n" +
        "§f- Миномёт: навесная стрельба по площади (нужен расчёт)\n" +
        "§f- Гранаты: осколочные, дымовые, зажигательные\n" +
        "§f- Станции ПВО: сбивают воздушные цели, полезны против\n" +
        "§f  вражеской авиации и ракет (если есть в моде)\n\n" +
        "§e4. ТЕХНИКА И УПРАВЛЕНИЕ\n" +
        "§f- Танки: мощная броня и пушка, но прожорливы по топливу\n" +
        "§f- Вертолёты: разведка и огневая поддержка с воздуха\n" +
        "§f- БТР/БМП: транспорт и защита пехоты\n" +
        "§f- Заправка: техника требует топливо (биодизель/керосин)\n" +
        "§f- Ремонт: повреждённую технику можно починить\n" +
        "§f- Управление обычно: W/S/A/D, ЛКМ/ПКМ, Пробел — подъём\n\n" +
        "§e5. БРОНЯ И ЗАЩИТА\n" +
        "§f- Бронежилеты снижают урон от пуль и взрывов\n" +
        "§f- Шлемы защищают голову и дают обзорные бонусы\n" +
        "§f- Тяжёлая броня замедляет, но спасает от большого урона\n" +
        "§f- В зомби-апокалипсисе броня — приоритет №1 после оружия\n\n" +
        "§e6. ТАКТИКА В ОБОРОНЕ БАЗЫ\n" +
        "§f- Используй технику для зачистки орд на открытой местности\n" +
        "§f- Миномёты — для обороны периметра базы\n" +
        "§f- РПГ — против скоплений зомби и мутантов\n" +
        "§f- Гранаты — в узких проходах и коридорах\n" +
        "§f- Не выходи без брони, аптечек и запасных патронов\n\n" +
        "§e7. ГДЕ ИСКАТЬ В МИРЕ\n" +
        "§f- Военные базы, склады, аэродромы (если есть в генерации)\n" +
        "§f- Обломки техники в городах и на трассах\n" +
        "§f- Сундуки в бункерах и аванпостах\n" +
        "§f- Крафт на станциях мода\n\n" +
        "§7Точные рецепты и клавиши управления — проверяй в JEI\n" +
        "§7и в настройках, они зависят от версии мода.";

    private static final String GUIDE_KILOTON =
        "§6ЯДЕРНОЕ ДЕЛО // KILOTON\n\n" +
        "§fKiloton — мод ядерного оружия. Добавляет полную цепочку\n" +
        "производства: от добычи урана до пуска ракеты и\n" +
        "радиоактивного заражения местности.\n\n" +
        "§e1. ДОБЫЧА УРАНА\n" +
        "§f- Урановая руда встречается глубоко под землёй\n" +
        "§f- Добывается железной киркой или лучше\n" +
        "§f- Перерабатывается в концентрат на дробилке/мельнице\n" +
        "§f- Храни в защищённом месте: руда и пыль фоново фонят!\n\n" +
        "§e2. ОБОГАЩЕНИЕ УРАНА\n" +
        "§f- Обогащённый уран получается в центрифуге\n" +
        "§f- Требует много энергии (генераторы, реактор)\n" +
        "§f- Побочный продукт — обеднённый уран\n" +
        "§f- Обогащённый уран — основа сердечника бомбы\n\n" +
        "§e3. ПЛУТОНИЙ\n" +
        "§f- Плутоний получается из отработанного топлива реактора\n" +
        "§f- Нужен реактор и перерабатывающая линия\n" +
        "§f- Плутониевый заряд даёт большую мощность деления\n" +
        "§f- Храни в свинцовых контейнерах — фон сильнее урана\n\n" +
        "§e4. СБОРКА БОМБЫ\n" +
        "§fВ моде несколько типов зарядов:\n" +
        "§f- Ядерная бомба (fission): уран/плутоний\n" +
        "§f- Термоядерная бомба (fusion): плутониевый запал + термояд\n" +
        "§f- Бомба собирается из сердечника, оболочки, взрывателей\n" +
        "§f- Сборка на специальном верстаке/столе сборки\n" +
        "§f- В интерфейсе бомбы отображаются: выход (kt),\n" +
        "§f  эффективность (EFF), радиус фугаса, площадь пожаров\n\n" +
        "§e5. ПУСК И ДОСТАВКА\n" +
        "§f- Установи пусковую шахту или пусковой стол\n" +
        "§f- Загрузи бомбу/ракету и задай цель (координаты X, Z)\n" +
        "§f- Проверь зону поражения и подтверди пуск\n" +
        "§f- Ракета летит по навесной траектории — время полёта\n" +
        "§f  зависит от расстояния\n" +
        "§f- Либо используй предмет-бомбу и активируй таймер вручную\n\n" +
        "§e6. РАДИАЦИЯ\n" +
        "§f- Взрыв оставляет радиоактивное заражение местности\n" +
        "§f- Радиация убивает всё живое в радиусе поражения\n" +
        "§f- Защита: расстояние, гермодверь, бункер под землёй\n" +
        "§f- Дозиметр (geiger counter) показывает уровень радиации\n" +
        "§f- Облучённые зомби могут мутировать (если есть в сборке)\n\n" +
        "§e7. МЕРЫ БЕЗОПАСНОСТИ\n" +
        "§f- Строй базу далеко от зоны поражения\n" +
        "§f- Имей гермодверь и фильтры вентиляции\n" +
        "§f- Не стой близко к эпицентру в момент взрыва\n" +
        "§f- Следи за дозой, не ходи в заражённую зону без защиты\n" +
        "§f- После взрыва — не выходи наружу без костюма/фильтров\n\n" +
        "§e8. СВЯЗЬ С НАШЕЙ СБОРКОЙ\n" +
        "§fВ сюжете агента SURICAT ядерная бомба — финал:\n" +
        "§f- Задание 21: найди урановую руду\n" +
        "§f- Задание 22: получи обогащённый уран\n" +
        "§f- Задание 23: получи плутоний\n" +
        "§f- Задание 24: собери ядерную/термоядерную бомбу\n" +
        "§f- Задание 25: найди Гермодверь\n" +
        "§f- Задание 26: активируй таймер — миссия выполнена\n\n" +
        "§7Точные рецепты и интерфейсы — смотри в JEI и в самом\n" +
        "§7моде Kiloton, они могут отличаться между версиями.";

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

        // ============ ВЕРХНИЕ ВКЛАДКИ-РАЗДЕЛЫ ============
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

        // ============ КОНТЕНТ ============
        if (mainTab == 0) {
            renderQuestsView(g, x0, y0, w, h, mouseX, mouseY, now);
        } else {
            renderGuideView(g, x0, y0, w, h, now);
        }

        // ============ НИЖНЯЯ СТРОКА ============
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

    private void renderQuestsView(GuiGraphics g, int x0, int y0, int w, int h, int mouseX, int mouseY, long now) {
        // Групповые вкладки (только в разделе «ЗАДАНИЯ»)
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

    private void renderGuideView(GuiGraphics g, int x0, int y0, int w, int h, long now) {
        String title;
        String body;
        int accentColor;
        if (mainTab == 1) {
            title = "ОРУЖЕЙНОЕ ДЕЛО // TIMELESS & CLASSICS GUNS";
            body = GUIDE_TACZ;
            accentColor = MAIN_COLORS[1];
        } else if (mainTab == 2) {
            title = "ВОЕННОЕ ДЕЛО // SUPERB WARFARE";
            body = GUIDE_SUPERB;
            accentColor = MAIN_COLORS[2];
        } else {
            title = "ЯДЕРНОЕ ДЕЛО // KILOTON";
            body = GUIDE_KILOTON;
            accentColor = MAIN_COLORS[3];
        }

        int contentX = x0 + 6;
        int contentY = y0 + 50;
        int contentW = w - 12;
        int contentH = h - 68;

        // Шапка гайда
        g.fill(contentX, contentY, contentX + contentW, contentY + 20, 0xFF161D23);
        g.fill(contentX, contentY, contentX + 3, contentY + 20, accentColor | 0xFF000000);
        g.drawString(this.font, "§6" + title, contentX + 8, contentY + 6, 0xFFFFFF);

        // Область текста
        int textX = contentX + 6;
        int textY = contentY + 28;
        int textW = contentW - 16;
        int textBottom = contentY + contentH - 4;
        int textH = textBottom - textY;

        g.fill(contentX, contentY + 22, contentX + contentW, contentY + contentH, 0xFF10151A);

        List<FormattedCharSequence> lines = this.font.split(Component.literal(body), textW);
        int contentTextH = lines.size() * 10;
        double maxScroll = Math.max(0, contentTextH - textH);
        lastGuideMaxScroll = maxScroll;
        if (guideScroll > maxScroll) guideScroll = maxScroll;
        if (guideScroll < 0) guideScroll = 0;

        g.enableScissor(textX, textY, textX + textW, textBottom);
        int startY = textY - (int)guideScroll;
        for (int i = 0; i < lines.size(); i++) {
            int ly = startY + i * 10;
            if (ly + 10 < textY || ly > textBottom) continue;
            g.drawString(this.font, lines.get(i), textX, ly, 0xCCCCCC, false);
        }
        g.disableScissor();

        if (maxScroll > 0) {
            int trackX = contentX + contentW - 5;
            g.fill(trackX, textY, trackX + 3, textBottom, 0xFF0A0D10);
            int thumbH = Math.max(12, (int)(textH * ((float)textH / contentTextH)));
            int thumbY = textY + (int)((textH - thumbH) * (guideScroll / maxScroll));
            g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, accentColor | 0xFF000000);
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
            guideScroll = Math.max(0, Math.min(lastGuideMaxScroll, guideScroll - scrollY * 20.0));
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

        // Клик по верхним вкладкам-разделам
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
            // Клик по групповым вкладкам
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

            // Клик по списку заданий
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
        // Q — предыдущий раздел, E — следующий
        if (keyCode == 81) { // Q
            mainTab = (mainTab + 3) % 4;
            guideScroll = 0;
            detailScroll = 0;
            playClick(1.2f);
            return true;
        }
        if (keyCode == 69) { // E
            mainTab = (mainTab + 1) % 4;
            guideScroll = 0;
            detailScroll = 0;
            playClick(1.2f);
            return true;
        }

        if (mainTab == 0) {
            int tabCount = QuestManager.GROUPS.size();
            if (keyCode == 258) { // Tab
                activeTab = (activeTab + 1) % tabCount;
                selectedQuestId = null;
                detailScroll = 0;
                playClick(1.2f);
                return true;
            }
            if (keyCode >= 49 && keyCode <= 54) { // 1..6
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

        if (keyCode == 74) { // J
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
