package com.lastshelter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class QuestScreen extends Screen {
    private int activeTab = 0;

    public QuestScreen() {
        super(Component.literal("LAST SHELTER"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // без размытия
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Фон окна
        int w = 420, h = 260;
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        g.fill(x0, y0, x0 + w, y0 + h, 0xE6101418);
        g.fill(x0, y0, x0 + w, y0 + 18, 0xE61A2026);
        g.fill(x0, y0, x0 + w, y0 + 2, 0xFFE0A030);

        // Заголовок
        g.drawString(this.font, "§6LAST SHELTER // SURICAT TERMINAL", x0 + 6, y0 + 5, 0xFFFFFF);

        // Вкладки
        List<String> groups = QuestManager.GROUPS;
        int tabW = (w - 8) / Math.max(1, groups.size());
        for (int i = 0; i < groups.size(); i++) {
            int tx = x0 + 4 + i * tabW;
            int ty = y0 + 22;
            boolean active = i == activeTab;
            int color = QuestManager.getGroupColor(groups.get(i));
            g.fill(tx, ty, tx + tabW - 2, ty + 14, active ? 0xFF2A3238 : 0xFF161B20);
            if (active) g.fill(tx, ty + 14, tx + tabW - 2, ty + 16, color | 0xFF000000);
            g.drawString(this.font, shortName(groups.get(i)), tx + 3, ty + 3, active ? color : 0xAAAAAA);
        }

        // Содержимое вкладки
        String group = groups.get(activeTab);
        int cy = y0 + 42;
        var player = this.minecraft.player;
        if (player != null) {
            for (var q : QuestManager.QUESTS) {
                if (!q.group().equals(group)) continue;
                boolean done = QuestManager.isCompleted(player.getUUID(), q.id());
                int color = QuestManager.getGroupColor(group);
                g.fill(x0 + 6, cy, x0 + w - 6, cy + 24, done ? 0xFF1E3A24 : 0xFF1A1F24);
                g.fill(x0 + 6, cy, x0 + 10, cy + 24, done ? 0xFF4FCF6F : color);
                g.drawString(this.font, (done ? "§a✔ " : "§e▸ ") + q.title(), x0 + 14, cy + 4, 0xFFFFFF);
                g.drawString(this.font, "§7" + q.hint(), x0 + 14, cy + 14, 0xAAAAAA);
                cy += 28;
                if (cy > y0 + h - 24) break;
            }
        }

        // Подсказка внизу
        g.drawString(this.font, "§7[Tab] — вкладка  [J] — закрыть", x0 + 6, y0 + h - 12, 0xAAAAAA);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private String shortName(String group) {
        return switch (group) {
            case "Последний отсчёт: Начало" -> "НАЧАЛО";
            case "Последний отсчёт: Контакт" -> "КОНТАКТ";
            case "Последний отсчёт: Исследование" -> "ИССЛЕД.";
            case "Последний отсчёт: Оборона" -> "ОБОРОНА";
            case "Последний отсчёт: Уничтожение" -> "УНИЧТ.";
            default -> "ФИНАЛ";
        };
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 258) { // Tab
            activeTab = (activeTab + 1) % QuestManager.GROUPS.size();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
