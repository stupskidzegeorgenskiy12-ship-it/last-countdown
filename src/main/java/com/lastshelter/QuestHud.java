package com.lastshelter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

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
        if (now - lastTime < 4200) {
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

        renderActive(g, mc, uuid, active, now);
    }

    private static void renderActive(GuiGraphics g, Minecraft mc, UUID uuid, QuestManager.Quest q, long now) {
        int x = 8;
        int y = 22;
        int w = 228;
        int h = 50;
        int color = QuestManager.getGroupColor(q.group());
        int prog = QuestManager.getProgress(uuid, q);
        int target = q.target();

        g.fill(x, y, x + w, y + h, 0xD80E1318);
        g.fill(x, y, x + 3, y + h, color | 0xFF000000);

        g.enableScissor(x, y, x + w, y + h);

        // Иконка или 3D-моб слева в отдельной колонке
        Entity ent = QuestVisuals.getEntity(q);
        if (ent != null) {
            int bob = (int)(Math.sin(now / 800.0) * 1.0);
            QuestVisuals.renderEntity(g, ent, x + 19, y + 35 + bob, 9.5f, now);
        } else {
            ItemStack icon = QuestVisuals.getPrimaryItem(q);
            if (!icon.isEmpty()) {
                int bob = (int)(Math.sin(now / 800.0) * 1.0);
                g.pose().pushPose();
                g.pose().translate(x + 8, y + 14 + bob, 0);
                g.pose().scale(1.5F, 1.5F, 1.0F);
                g.renderItem(icon, 0, 0);
                g.pose().popPose();
            }
        }

        // Текст начинается с x+36, чтобы не пересекаться с иконкой
        String groupShort = shortGroup(q.group());
        g.drawString(mc.font, "§6" + groupShort + " §8| §f" + mc.font.plainSubstrByWidth(q.title(), w - 86),
            x + 36, y + 4, 0xFFFFFF);
        g.drawString(mc.font, "§7" + mc.font.plainSubstrByWidth(q.shortHint(), w - 44),
            x + 36, y + 15, 0xAAAAAA, false);

        if (target > 0) {
            int barX = x + 36;
            int barY = y + 27;
            int barW = w - 78;
            g.fill(barX, barY, barX + barW, barY + 3, 0xFF0A0D10);
            int fillW = (int)(barW * Math.min(1f, (float)prog / target));
            g.fill(barX, barY, barX + fillW, barY + 3, color);
            g.drawString(mc.font, "§7" + prog + "/" + target, x + w - 36, y + 25, 0xAAAAAA);
        }

        // Статусная строка: день и краткие координаты (без рассудка)
        Player p = mc.player;
        long day = p.level().getDayTime() / 24000L + 1;
        int bx = (int)Math.floor(p.getX());
        int by = (int)Math.floor(p.getY());
        int bz = (int)Math.floor(p.getZ());
        String status = "§7☀ " + day + " §8| §7" + bx + " " + by + " " + bz;
        g.drawString(mc.font, status, x + 8, y + h - 12, 0xAAAAAA, false);

        g.disableScissor();
    }

    private static void renderBanner(GuiGraphics g, Minecraft mc, QuestManager.Quest q, long elapsed) {
        float slide = Math.min(1f, elapsed / 380f);
        float fade = 1f - Math.max(0f, (elapsed - 3800f) / 900f);
        int alpha = (int)(255 * Math.max(0f, Math.min(1f, fade)));

        int x = -240 + (int)(slide * 248);
        int y = 22;
        int w = 228;
        int h = 36;
        int color = QuestManager.getGroupColor(q.group());

        int bg = (alpha << 24) | 0x0E1318;
        int accent = (alpha << 24) | (color & 0xFFFFFF);

        g.fill(x, y, x + w, y + h, bg);
        g.fill(x, y, x + 4, y + h, accent);

        g.enableScissor(x, y, x + w, y + h);
        g.drawString(mc.font, "§a✔ ЗАДАНИЕ ВЫПОЛНЕНО", x + 10, y + 4, 0x4FCF6F | (alpha << 24));
        g.drawString(mc.font, "§f" + mc.font.plainSubstrByWidth(q.title(), w - 20), x + 10, y + 15,
            0xFFFFFF | (alpha << 24), false);
        g.drawString(mc.font, "§7" + mc.font.plainSubstrByWidth(q.shortHint(), w - 20), x + 10, y + 25,
            0xAAAAAA | (alpha << 24), false);
        g.disableScissor();
    }

    private static String shortGroup(String group) {
        return switch (group) {
            case "Последний отсчёт: Начало" -> "НАЧАЛО";
            case "Последний отсчёт: Контакт" -> "КОНТАКТ";
            case "Последний отсчёт: Исследование" -> "ИССЛЕД.";
            case "Последний отсчёт: Оборона" -> "ОБОРОНА";
            case "Последний отсчёт: Уничтожение" -> "УНИЧТ.";
            default -> "ФИНАЛ";
        };
    }
}
