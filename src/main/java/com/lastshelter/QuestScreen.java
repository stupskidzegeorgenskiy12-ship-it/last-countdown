package com.lastshelter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.UUID;

public class QuestScreen extends Screen {
    private int activeTab = 0;
    private String selectedQuestId = null;

    public QuestScreen() {
        super(Component.literal("LAST SHELTER"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Без размытия
    }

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

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        int w = Math.min(500, this.width - 24);
        int h = Math.min(280, this.height - 24);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        // Фон окна
        g.fill(x0, y0, x0 + w, y0 + h, 0xF0101418);
        g.fill(x0, y0, x0 + w, y0 + 18, 0xF01A2026);
        g.fill(x0, y0, x0 + w, y0 + 2, 0xFFE0A030);

        // Заголовок
        g.drawString(this.font, "§6LAST SHELTER // SURICAT TERMINAL", x0 + 6, y0 + 5, 0xFFFFFF);
        if ((now / 500) % 2 == 0) {
            g.drawString(this.font, "§c●", x0 + w - 34, y0 + 5, 0xFFFF4040);
        }
        g.drawString(this.font, "§c[X]", x0 + w - 18, y0 + 5, 0xFFFF4040);

        // Вкладки (6 штук)
        int tabCount = QuestManager.GROUPS.size();
        int tabW = (w - 8) / tabCount;
        int tabY = y0 + 22;
        int tabH = 16;

        for (int i = 0; i < tabCount; i++) {
            int tx = x0 + 4 + i * tabW;
            boolean active = i == activeTab;
            boolean hover = mouseX >= tx && mouseX <= tx + tabW - 2 && mouseY >= tabY && mouseY <= tabY + tabH;
            String group = QuestManager.GROUPS.get(i);
            int color = QuestManager.getGroupColor(group);

            int bg = active ? 0xFF2A3238 : (hover ? 0xFF222A30 : 0xFF161B20);
            g.fill(tx, tabY, tx + tabW - 2, tabY + tabH, bg);
            if (active) {
                g.fill(tx, tabY + tabH, tx + tabW - 2, tabY + tabH + 2, color | 0xFF000000);
            }
            g.drawString(this.font, shortName(i), tx + 3, tabY + 4, active ? color : (hover ? 0xFFFFFF : 0xAAAAAA));
        }

        // Разделение панелей
        int listX = x0 + 6;
        int listY = y0 + 44;
        int listW = 190;
        int listH = h - 66;
        int detX = listX + listW + 8;
        int detW = x0 + w - detX - 6;
        int detY = listY;
        int detH = listH;

        g.fill(listX, listY - 2, detX + detW, listY - 1, 0x40FFFFFF);

        var player = this.minecraft != null ? this.minecraft.player : null;
        if (player != null) {
            UUID uuid = player.getUUID();
            ensureSelection(uuid);

            // ЛЕВАЯ ПАНЕЛЬ: СПИСОК (с отсечением)
            g.enableScissor(listX, listY, listX + listW, listY + listH);
            int rowH = 24;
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

                int rowBg = done ? 0xFF1E3A24 : (selected ? 0xFF2A3238 : (hover ? 0xFF1F262C : 0xFF161B20));
                g.fill(listX, ry, listX + listW, ry + rowH, rowBg);
                g.fill(listX, ry, listX + 3, ry + rowH, done ? 0xFF4FCF6F : color);

                String title = (done ? "§a✔ " : "§e▸ ") + q.title();
                g.drawString(this.font, this.font.plainSubstrByWidth(title, listW - 12), listX + 8, ry + 4, selected ? 0xFFFFFF : 0xDDDDDD);
                g.drawString(this.font, "§7" + this.font.plainSubstrByWidth(q.hint(), listW - 12), listX + 8, ry + 14, 0xAAAAAA);
                idx++;
            }
            g.disableScissor();

            // ПРАВАЯ ПАНЕЛЬ: ДЕТАЛИ (с отсечением)
            QuestManager.Quest sel = QuestManager.getQuest(selectedQuestId);
            if (sel != null) {
                g.enableScissor(detX, detY, detX + detW, detY + detH);
                int color = QuestManager.getGroupColor(sel.group());
                boolean done = QuestManager.isCompleted(uuid, sel.id());

                g.drawString(this.font, "§6" + sel.title(), detX, detY, 0xFFFFFF);

                int lineY = detY + 16;
                List<FormattedCharSequence> lines = this.font.split(Component.literal(sel.hint()), detW);
                for (var line : lines) {
                    if (lineY > detY + detH - 40) break;
                    g.drawString(this.font, line, detX, lineY, 0xAAAAAA);
                    lineY += 11;
                }

                int prog = QuestManager.getProgress(uuid, sel);
                int target = sel.target();
                if (target > 0) {
                    int barW = detW;
                    int barY = lineY + 8;
                    g.fill(detX, barY, detX + barW, barY + 6, 0xFF1A1F24);
                    int fillW = (int)(barW * Math.min(1f, (float)prog / target));
                    g.fill(detX, barY, detX + fillW, barY + 6, color);
                    g.drawString(this.font, "§7Прогресс: " + prog + "/" + target, detX, barY + 10, 0xAAAAAA);
                } else {
                    g.drawString(this.font, done ? "§aВЫПОЛНЕНО" : "§eВ ПРОЦЕССЕ", detX, lineY + 8, done ? 0x4FCF6F : 0xE0A030);
                }

                String status = done ? "§a[✔] ЗАДАНИЕ ВЫПОЛНЕНО" : "§e[ ] ЗАДАНИЕ АКТИВНО";
                g.drawString(this.font, status, detX, detY + detH - 12, 0xFFFFFF);
                g.disableScissor();
            }
        }

        // Нижняя строка подсказок
        g.drawString(this.font, "§7[ЛКМ] выбор / вкладка   [1-6 / Tab] вкладки   [J / ESC] закрыть",
            x0 + 6, y0 + h - 12, 0xAAAAAA);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = Math.min(500, this.width - 24);
        int h = Math.min(280, this.height - 24);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        // Закрытие по [X]
        if (mouseX >= x0 + w - 20 && mouseX <= x0 + w - 2 && mouseY >= y0 + 2 && mouseY <= y0 + 18) {
            this.onClose();
            return true;
        }

        // Клик по вкладкам
        int tabCount = QuestManager.GROUPS.size();
        int tabW = (w - 8) / tabCount;
        int tabY = y0 + 22;
        int tabH = 16;
        for (int i = 0; i < tabCount; i++) {
            int tx = x0 + 4 + i * tabW;
            if (mouseX >= tx && mouseX <= tx + tabW - 2 && mouseY >= tabY && mouseY <= tabY + tabH) {
                if (activeTab != i) {
                    activeTab = i;
                    selectedQuestId = null;
                    playClick(1.2f);
                }
                return true;
            }
        }

        // Клик по списку заданий
        int listX = x0 + 6;
        int listY = y0 + 44;
        int listW = 190;
        int rowH = 24;
        int gap = 4;
        int idx = 0;
        for (var q : QuestManager.QUESTS) {
            if (!inTab(q, activeTab)) continue;
            int ry = listY + idx * (rowH + gap);
            if (mouseX >= listX && mouseX <= listX + listW && mouseY >= ry && mouseY <= ry + rowH) {
                selectedQuestId = q.id();
                playClick(1.0f);
                return true;
            }
            idx++;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int tabCount = QuestManager.GROUPS.size();
        if (keyCode == 258) { // Tab
            activeTab = (activeTab + 1) % tabCount;
            selectedQuestId = null;
            playClick(1.2f);
            return true;
        }
        if (keyCode >= 49 && keyCode <= 54) { // 1..6
            int idx = keyCode - 49;
            if (idx < tabCount) {
                activeTab = idx;
                selectedQuestId = null;
                playClick(1.2f);
                return true;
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
