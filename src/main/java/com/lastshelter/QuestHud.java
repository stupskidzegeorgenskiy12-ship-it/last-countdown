package com.lastshelter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.List;
import java.util.UUID;

public class QuestHud {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.options.hideGui) return;

        long now = System.currentTimeMillis();
        UUID uuid = mc.player.getUUID();
        GuiGraphics g = event.getGuiGraphics();

        long lastTime = QuestEvents.LAST_COMPLETED_TIME.getOrDefault(uuid, 0L);
        if (now - lastTime < 4000) {
            QuestManager.Quest q = QuestEvents.LAST_COMPLETED.get(uuid);
            if (q != null) {
                renderBanner(g, mc, q, now - lastTime);
                return;
            }
        }

        QuestManager.Quest active = null;
        for (var q : QuestManager.QUESTS) {
            if (!QuestManager.isCompleted(uuid, q.id())) {
                active = q;
                break;
            }
        }
        if (active == null) return;

        renderActive(g, mc, uuid, active);
    }

    private static void renderActive(GuiGraphics g, Minecraft mc, UUID uuid, QuestManager.Quest q) {
        int x = 8;
        int y = 24; // ниже счётчика FPS
        int w = 220;
        int color = QuestManager.getGroupColor(q.group());
        int prog = QuestManager.getProgress(uuid, q);
        int target = q.target();

        List<FormattedCharSequence> lines = mc.font.split(
            net.minecraft.network.chat.Component.literal(q.hint()), w - 16);
        int shownLines = Math.min(lines.size(), 2);
        int h = 24 + shownLines * 10 + (target > 0 ? 12 : 4);

        g.fill(x, y, x + w, y + h, 0xD0101418);
        g.fill(x, y, x + 3, y + h, color | 0xFF000000);

        g.enableScissor(x, y, x + w, y + h);
        g.drawString(mc.font, "§6" + shortGroup(q.group()), x + 8, y + 4, color);
        g.drawString(mc.font, "§f" + mc.font.plainSubstrByWidth(q.title(), w - 16), x + 8, y + 14, 0xFFFFFF);

        int ty = y + 24;
        for (int i = 0; i < shownLines; i++) {
            g.drawString(mc.font, lines.get(i), x + 8, ty, 0xAAAAAA, false);
            ty += 10;
        }

        if (target > 0) {
            int barX = x + 8;
            int barY = y + h - 9;
            int barW = w - 16;
            g.fill(barX, barY, barX + barW, barY + 3, 0xFF1A1F24);
            int fillW = (int)(barW * Math.min(1f, (float)prog / target));
            g.fill(barX, barY, barX + fillW, barY + 3, color);
            g.drawString(mc.font, "§7" + prog + "/" + target, x + w - 38, y + h - 18, 0xAAAAAA);
        }
        g.disableScissor();
    }

    private static void renderBanner(GuiGraphics g, Minecraft mc, QuestManager.Quest q, long elapsed) {
        float slide = Math.min(1f, elapsed / 250f);
        float fade = 1f - Math.max(0f, (elapsed - 3200f) / 800f);
        int alpha = (int)(255 * Math.max(0f, Math.min(1f, fade)));

        int x = -200 + (int)(slide * 208);
        int y = 24;
        int w = 200;
        int h = 34;
        int color = QuestManager.getGroupColor(q.group());

        int bgColor = (alpha << 24) | 0x101418;
        int accent = (alpha << 24) | (color & 0xFFFFFF);
        int textColor = (alpha << 24) | 0xFFFFFF;
        int subColor = (alpha << 24) | 0xAAAAAA;

        g.fill(x, y, x + w, y + h, bgColor);
        g.fill(x, y, x + 3, y + h, accent);
        g.enableScissor(x, y, x + w, y + h);
        g.drawString(mc.font, "§a✔ ЗАДАНИЕ ВЫПОЛНЕНО", x + 8, y + 4, 0x4FCF6F | (alpha << 24));
        g.drawString(mc.font, mc.font.plainSubstrByWidth(q.title(), w - 16), x + 8, y + 15, textColor, false);
        g.drawString(mc.font, "§7" + mc.font.plainSubstrByWidth(q.hint(), w - 16), x + 8, y + 24, subColor, false);
        g.disableScissor();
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
