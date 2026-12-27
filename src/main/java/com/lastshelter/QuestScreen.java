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
    private int activeTab = 0;
    private String selectedQuestId = null;
    private double detailScroll = 0;
    private double lastMaxScroll = 0;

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
        sb.append("\n§7ID задания: §f").append(q.id());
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
        int h = Math.min(340, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        g.fill(x0 - 2, y0 - 2, x0 + w + 2, y0 + h + 2, 0xFF0A0D10);
        g.fill(x0, y0, x0 + w, y0 + h, 0xFF12171C);
        g.fill(x0, y0, x0 + w, y0 + 22, 0xFF181F26);
        g.fill(x0, y0, x0 + w, y0 + 2, 0xFFE0A030);

        QuestVisuals.drawHazardStripes(g, x0 + w - 76, y0 + 4, 68, 14, 0xFFE0A030, 0xFF101418, (int)(now / 120));

        g.drawString(this.font, "§6SURICAT // LAST SHELTER TERMINAL", x0 + 8, y0 + 6, 0xFFFFFF);
        String sector = "§7SECTOR #23 §8| §a" + (QuestManager.GROUPS.size() - 1) + " MODULES";
        g.drawString(this.font, sector, x0 + 210, y0 + 6, 0xAAAAAA);
        if ((now / 1100) % 2 == 0) {
            g.drawString(this.font, "§c● LIVE", x0 + w - 128, y0 + 6, 0xFFFF4040);
        }

        int tabCount = QuestManager.GROUPS.size();
        int tabY = y0 + 26;
        int tabH = 22;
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
            g.drawString(this.font, shortName(i), tx + 6, tabY + 6, active ? color : (hover ? 0xFFFFFF : 0xAAAAAA));
        }

        int scanY = y0 + 50 + (int)((now / 80) % (h - 74));
        g.fill(x0 + 4, scanY, x0 + w - 4, scanY + 1, 0x14FFFFFF);

        var player = this.minecraft != null ? this.minecraft.player : null;
        if (player != null) {
            UUID uuid = player.getUUID();
            String oldSel = selectedQuestId;
            ensureSelection(uuid);
            if (!Objects.equals(oldSel, selectedQuestId)) detailScroll = 0;

            int listX = x0 + 6;
            int listY = y0 + 52;
            int listW = 230;
            int listH = h - 74;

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
                    // Увеличенный моб в списке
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

                int boxY = detY + 54;
                int boxH = detH - 88;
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
                    // Крупный 3D-моб в детальной панели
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

                // Правая панель: рецепт (если есть) + прокручиваемое подробное описание
                g.fill(recBoxX, boxY, recBoxX + recBoxW, boxY + boxH, 0xFF10151A);
                g.fill(recBoxX, boxY, recBoxX + recBoxW, boxY + 1, 0x60FFFFFF);

                QuestVisuals.RecipeData recipe = QuestVisuals.getRecipe(sel);
                int descY = boxY + 14;
                int descH = boxH - 18;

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

                    descY = boxY + 78;
                    descH = boxH - 82;
                }

                g.drawString(this.font, "§8ОПИСАНИЕ ЗАДАНИЯ / ЦЕЛЬ", recBoxX + 4, descY - 10, 0x777777);

                String details = buildDetails(uuid, sel);
                List<FormattedCharSequence> dLines = this.font.split(Component.literal(details), recBoxW - 16);
                int contentH = dLines.size() * 10;
                double maxScroll = Math.max(0, contentH - descH);
                lastMaxScroll = maxScroll;
                if (detailScroll > maxScroll) detailScroll = maxScroll;
                if (detailScroll < 0) detailScroll = 0;

                int descAreaX = recBoxX + 2;
                int descAreaW = recBoxW - 4;

                g.enableScissor(descAreaX, descY, descAreaX + descAreaW, descY + descH);
                int startLineY = descY - (int)detailScroll;
                for (int i = 0; i < dLines.size(); i++) {
                    int ly = startLineY + i * 10;
                    if (ly + 10 < descY || ly > descY + descH) continue;
                    g.drawString(this.font, dLines.get(i), recBoxX + 5, ly, 0xCCCCCC, false);
                }
                g.disableScissor();

                if (maxScroll > 0) {
                    int trackX = recBoxX + recBoxW - 5;
                    int trackY = descY;
                    int trackH = descH;
                    g.fill(trackX, trackY, trackX + 3, trackY + trackH, 0xFF0A0D10);
                    int thumbH = Math.max(10, (int)(trackH * ((float)descH / contentH)));
                    int thumbY = trackY + (int)((trackH - thumbH) * (detailScroll / maxScroll));
                    g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, color | 0xFF000000);
                    g.drawString(this.font, "§8[колесо мыши — прокрутка]", recBoxX + 4, boxY + boxH - 10, 0x666666);
                }

                int prog = QuestManager.getProgress(uuid, sel);
                int target = sel.target();
                int barX = detX + 4;
                int barY = detY + detH - 22;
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

        g.fill(x0, y0 + h - 18, x0 + w, y0 + h, 0xFF181F26);
        g.fill(x0, y0 + h - 18, x0 + w, y0 + h - 17, 0x40FFFFFF);
        g.drawString(this.font, "§7[ЛКМ] выбор / вкладка  [1-6 / Tab] вкладки  [J / ESC] закрыть",
            x0 + 8, y0 + h - 12, 0xAAAAAA);
        if ((now / 900) % 2 == 0) {
            g.drawString(this.font, "§6█", x0 + w - 16, y0 + h - 12, 0xFFE0A030);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int w = Math.min(620, this.width - 20);
        int h = Math.min(340, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;
        int listX = x0 + 6;
        int listY = y0 + 52;
        int listW = 230;
        int listH = h - 74;
        int detX = listX + listW + 8;
        int detW = x0 + w - detX - 6;

        if (mouseX >= detX && mouseX <= detX + detW && mouseY >= listY && mouseY <= listY + listH) {
            detailScroll = Math.max(0, Math.min(lastMaxScroll, detailScroll - scrollY * 16.0));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = Math.min(620, this.width - 20);
        int h = Math.min(340, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        int tabCount = QuestManager.GROUPS.size();
        int tabY = y0 + 26;
        int tabH = 22;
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

        int listX = x0 + 6;
        int listY = y0 + 52;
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
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int tabCount = QuestManager.GROUPS.size();
        if (keyCode == 258) {
            activeTab = (activeTab + 1) % tabCount;
            selectedQuestId = null;
            detailScroll = 0;
            playClick(1.2f);
            return true;
        }
        if (keyCode >= 49 && keyCode <= 54) {
            int idx = keyCode - 49;
            if (idx < tabCount) {
                activeTab = idx;
                selectedQuestId = null;
                detailScroll = 0;
                playClick(1.2f);
                return true;
            }
        }
        if (keyCode == 74) {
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
