package com.lastshelter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QuestScreen extends Screen {
    public QuestScreen() {
        super(Component.literal("Последнее убежище — Задания"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Отключаем размытие и затемнение фона
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int y = 50;
        g.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);

        var player = this.minecraft.player;
        if (player == null) return;

        String lastGroup = "";
        for (var q : QuestManager.QUESTS) {
            if (!q.group().equals(lastGroup)) {
                lastGroup = q.group();
                if (!lastGroup.isEmpty()) {
                    g.drawString(this.font, "§6§l" + lastGroup, 20, y, 0xFFAA00);
                    y += 14;
                }
            }
            boolean done = QuestManager.isCompleted(player.getUUID(), q.id());
            String status = done ? "§a[✔]" : "§e[ ]";
            g.drawString(this.font, status + " §f" + q.title(), 30, y, 0xFFFFFF);
            g.drawString(this.font, "§7" + q.hint(), 40, y + 11, 0xAAAAAA);
            y += 26;
            if (y > this.height - 40) break;
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
