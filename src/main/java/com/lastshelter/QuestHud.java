package com.lastshelter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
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
                renderBanner(g, mc, q, now - lastTime, now);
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

        renderActive(g, mc, uuid, active, now);
    }

    private static void renderActive(GuiGraphics g, Minecraft mc, UUID uuid, QuestManager.Quest q, long now) {
        int x = 8;
        int y = 24;
        int w = 240;
        int color = QuestManager.getGroupColor(q.group());
        int prog = QuestManager.getProgress(uuid, q);
        int target = q.target();

        List<FormattedCharSequence> lines = mc.font.split(
            net.minecraft.network.chat.Component.literal(q.hint()), w - 48);
        int shownLines = Math.min(lines.size(), 2);
        int h = 28 + shownLines * 10 + (target > 0 ? 10 : 4);

        g.fill(x, y, x + w, y + h, 0xD80E1318);
        g.fill(x, y, x + 3, y + h, color | 0xFF000000);
        QuestVisuals.drawDitherBand(g, x + w - 36, y + 2, 34, 14,
            0x60 << 24 | (color & 0xFFFFFF), (int)(now / 150));

        g.enableScissor(x, y, x + w, y + h);

        Entity ent = QuestVisuals.getEntity(q);
        if (ent != null) {
            int bob = (int)(Math.sin(now / 350.0) * 1.5);
            QuestVisuals.renderEntity(g, ent, x + 18, y + h - 6 + bob, 12.0f, now);
        } else {
            ItemStack icon = QuestVisuals.getPrimaryItem(q);
            if (!icon.isEmpty()) {
                int bob = (int)(Math.sin(now / 350.0) * 1.5);
                g.renderItem(icon, x + 8, y + 7 + bob);
            }
        }

        g.drawString(mc.font, "§6" + shortGroup(q.group()), x + 34, y + 4, color);
        g.drawString(mc.font, "§f" + mc.font.plainSubstrByWidth(q.title(), w - 40), x + 34, y + 14, 0xFFFFFF);

        int ty = y + 26;
        for (int i = 0; i < shownLines; i++) {
            g.drawString(mc.font, lines.get(i), x + 8, ty, 0xAAAAAA, false);
            ty += 10;
        }

        if (target > 0) {
            int barX = x + 8;
            int barY = y + h - 8;
            int barW = w - 16;
            g.fill(barX, barY, barX + barW, barY + 3, 0xFF0A0D10);
            int fillW = (int)(barW * Math.min(1f, (float)prog / target));
            g.fill(barX, barY, barX + fillW, barY + 3, color);
            g.drawString(mc.font, "§7" + prog + "/" + target, x + w - 36, y + h - 18, 0xAAAAAA);
        }
        g.disableScissor();
    }

    private static void renderBanner(GuiGraphics g, Minecraft mc, QuestManager.Quest q, long elapsed, long now) {
        float slide = Math.min(1f, elapsed / 220f);
        float fade = 1f - Math.max(0f, (elapsed - 3200f) / 800f);
        int alpha = (int)(255 * Math.max(0f, Math.min(1f, fade)));

        int x = -240 + (int)(slide * 248);
        int y = 24;
        int w = 230;
        int h = 38;
        int color = QuestManager.getGroupColor(q.group());

        int bg = (alpha << 24) | 0x0E1318;
        int accent = (alpha << 24) | (color & 0xFFFFFF);

        g.fill(x, y, x + w, y + h, bg);
        g.fill(x, y, x + 4, y + h, accent);
        QuestVisuals.drawDitherBand(g, x + w - 42, y + 2, 40, 16,
            (0x80 << 24) | (color & 0xFFFFFF), (int)(now / 80));

        g.enableScissor(x, y, x + w, y + h);
        g.drawString(mc.font, "§a✔ ЗАДАНИЕ ВЫПОЛНЕНО", x + 10, y + 4, 0x4FCF6F | (alpha << 24));
        g.drawString(mc.font, "§f" + mc.font.plainSubstrByWidth(q.title(), w - 44), x + 10, y + 15,
            0xFFFFFF | (alpha << 24), false);
        g.drawString(mc.font, "§7" + mc.font.plainSubstrByWidth(q.hint(), w - 16), x + 10, y + 26,
            0xAAAAAA | (alpha << 24), false);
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
