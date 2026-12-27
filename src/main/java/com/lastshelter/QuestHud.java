package com.lastshelter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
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
        if (now - lastTime < 4200) {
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
        int y = 22;
        int w = 196;
        int color = QuestManager.getGroupColor(q.group());
        int prog = QuestManager.getProgress(uuid, q);
        int target = q.target();

        List<FormattedCharSequence> lines = mc.font.split(
            net.minecraft.network.chat.Component.literal(q.hint()), w - 30);
        int shownLines = Math.min(lines.size(), 1);
        int h = 42 + (shownLines > 0 ? 10 : 0);

        g.fill(x, y, x + w, y + h, 0xD80E1318);
        g.fill(x, y, x + 3, y + h, color | 0xFF000000);

        g.enableScissor(x, y, x + w, y + h);

        Entity ent = QuestVisuals.getEntity(q);
        if (ent != null) {
            int bob = (int)(Math.sin(now / 800.0) * 1.0);
            QuestVisuals.renderEntity(g, ent, x + 14, y + 20 + bob, 8.0f, now);
        } else {
            ItemStack icon = QuestVisuals.getPrimaryItem(q);
            if (!icon.isEmpty()) {
                int bob = (int)(Math.sin(now / 800.0) * 1.0);
                g.renderItem(icon, x + 6, y + 4 + bob);
            }
        }

        g.drawString(mc.font, "§6" + shortGroup(q.group()) + " §8| §f" + mc.font.plainSubstrByWidth(q.title(), w - 66),
            x + 26, y + 4, 0xFFFFFF);

        int ty = y + 15;
        if (shownLines > 0) {
            g.drawString(mc.font, lines.get(0), x + 6, ty, 0xAAAAAA, false);
            ty += 10;
        }

        if (target > 0) {
            int barX = x + 6;
            int barY = ty + 2;
            int barW = w - 44;
            g.fill(barX, barY, barX + barW, barY + 3, 0xFF0A0D10);
            int fillW = (int)(barW * Math.min(1f, (float)prog / target));
            g.fill(barX, barY, barX + fillW, barY + 3, color);
            g.drawString(mc.font, "§7" + prog + "/" + target, x + w - 36, barY - 3, 0xAAAAAA);
        }

        // Статусная строка: день, рассудок, координаты
        Player p = mc.player;
        long day = p.level().getDayTime() / 24000L + 1;
        int bx = (int)Math.floor(p.getX());
        int by = (int)Math.floor(p.getY());
        int bz = (int)Math.floor(p.getZ());
        int sanity = getSanityPercent(p);
        String sanityStr = sanity >= 0 ? "§b" + sanity + "%" : "§8--%";
        String status = "§7☀ " + day + " §8| " + sanityStr + " §8| §7" + bx + " " + by + " " + bz;
        g.drawString(mc.font, status, x + 6, y + h - 11, 0xAAAAAA, false);

        g.disableScissor();
    }

    private static void renderBanner(GuiGraphics g, Minecraft mc, QuestManager.Quest q, long elapsed, long now) {
        // медленнее выезд и затухание
        float slide = Math.min(1f, elapsed / 380f);
        float fade = 1f - Math.max(0f, (elapsed - 3800f) / 900f);
        int alpha = (int)(255 * Math.max(0f, Math.min(1f, fade)));

        int x = -210 + (int)(slide * 218);
        int y = 22;
        int w = 196;
        int h = 34;
        int color = QuestManager.getGroupColor(q.group());

        int bg = (alpha << 24) | 0x0E1318;
        int accent = (alpha << 24) | (color & 0xFFFFFF);

        g.fill(x, y, x + w, y + h, bg);
        g.fill(x, y, x + 4, y + h, accent);

        g.enableScissor(x, y, x + w, y + h);
        g.drawString(mc.font, "§a✔ ЗАДАНИЕ ВЫПОЛНЕНО", x + 10, y + 4, 0x4FCF6F | (alpha << 24));
        g.drawString(mc.font, "§f" + mc.font.plainSubstrByWidth(q.title(), w - 20), x + 10, y + 15,
            0xFFFFFF | (alpha << 24), false);
        g.drawString(mc.font, "§7" + mc.font.plainSubstrByWidth(q.hint(), w - 20), x + 10, y + 24,
            0xAAAAAA | (alpha << 24), false);
        g.disableScissor();
    }

    // Безопасное чтение рассудка из Sanity: Renewed через рефлексию
    private static int getSanityPercent(Player player) {
        try {
            String[] classNames = {
                "net.sanityrenewed.SanityRenewed",
                "com.sanityrenewed.SanityRenewed",
                "sanity_renewed.SanityRenewed",
                "net.sanityrenewed.data.SanityData",
                "com.sanityrenewed.data.SanityData",
                "sanity_renewed.data.SanityData"
            };
            for (String cn : classNames) {
                try {
                    Class<?> c = Class.forName(cn);
                    for (var m : c.getDeclaredMethods()) {
                        if (m.getParameterCount() == 1
                                && m.getParameterTypes()[0].isAssignableFrom(player.getClass())
                                && (m.getName().toLowerCase().contains("sanity")
                                    || m.getName().toLowerCase().contains("percent"))) {
                            m.setAccessible(true);
                            Object res = m.invoke(null, player);
                            if (res instanceof Number num) {
                                double v = num.doubleValue();
                                if (v <= 1.0 && v >= 0.0) v *= 100.0;
                                return (int) Math.round(v);
                            }
                        }
                    }
                } catch (ClassNotFoundException ignored) {}
            }
        } catch (Throwable ignored) {}
        return -1;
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
