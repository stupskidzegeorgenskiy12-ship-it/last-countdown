package com.lastshelter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.List;

public class QuestHud {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        List<QuestManager.Quest> quests = QuestManager.QUESTS;
        QuestManager.Quest active = null;
        for (var q : quests) {
            if (!QuestManager.isCompleted(mc.player.getUUID(), q.id())) {
                active = q;
                break;
            }
        }
        if (active == null) return;

        GuiGraphics g = event.getGuiGraphics();
        int x = 8;
        int y = 8;
        int w = 190;
        int color = QuestManager.getGroupColor(active.group());

        g.fill(x, y, x + w, y + 34, 0xC0101418);
        g.fill(x, y, x + 3, y + 34, color | 0xFF000000);
        g.drawString(mc.font, "§6" + shortGroup(active.group()), x + 8, y + 4, color);
        g.drawString(mc.font, "§f" + active.title(), x + 8, y + 15, 0xFFFFFF);
        g.drawString(mc.font, "§7" + active.hint(), x + 8, y + 25, 0xAAAAAA);
    }

    private static String shortGroup(String group) {
        return switch (group) {
            case "Последний отсчёт: Начало" -> "НАЧАЛО";
            case "Последний отсчёт: Контакт" -> "КОНТАКТ";
            case "Последний отсчёт: Исследование" -> "ИССЛЕДОВАНИЕ";
            case "Последний отсчёт: Оборона" -> "ОБОРОНА";
            case "Последний отсчёт: Уничтожение" -> "УНИЧТОЖЕНИЕ";
            default -> "ФИНАЛ";
        };
    }
}
