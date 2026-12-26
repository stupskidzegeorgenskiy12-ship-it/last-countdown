package com.lastshelter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QuestScreen extends Screen {
    public QuestScreen() {
        super(Component.literal("Последнее убежище — Задания"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        int y = 40;
        g.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);

        var player = this.minecraft.player;
        if (player == null) return;
        int kills = QuestManager.getKills(player.getUUID());

        for (var q : QuestManager.QUESTS) {
            boolean done = QuestManager.isCompleted(player.getUUID(), q.id());
            String status = done ? "§a[ВЫПОЛНЕНО]" : "§e[В ПРОЦЕССЕ]";
            g.drawString(this.font, status + " §f" + q.title(), 40, y, 0xFFFFFF);
            g.drawString(this.font, "§7" + q.hint(), 50, y + 12, 0xAAAAAA);
            g.drawString(this.font, "§7Прогресс: " + Math.min(kills, q.targetKills()) + "/" + q.targetKills(), 50, y + 24, 0xAAAAAA);
            y += 50;
        }
        g.drawString(this.font, "§7Всего убито: " + kills, 40, this.height - 30, 0xAAAAAA);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
