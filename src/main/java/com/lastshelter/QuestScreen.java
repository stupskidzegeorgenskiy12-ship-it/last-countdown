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
import java.util.UUID;

public class QuestScreen extends Screen {
    private int activeTab = 0;
    private String selectedQuestId = null;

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

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        int w = Math.min(560, this.width - 20);
        int h = Math.min(320, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        g.fill(x0 - 2, y0 - 2, x0 + w + 2, y0 + h + 2, 0xFF0A0D10);
        g.fill(x0, y0, x0 + w, y0 + h, 0xFF12171C);
        g.fill(x0, y0, x0 + w, y0 + 22, 0xFF181F26);
        g.fill(x0, y0, x0 + w, y0 + 2, 0xFFE0A030);

        QuestVisuals.drawDitherBand(g, x0 + w - 180, y0 + 4, 90, 14, 0x80E0A030, (int)(now / 100));
        QuestVisuals.drawHazardStripes(g, x0 + w - 86, y0 + 4, 68, 14, 0xFFE0A030, 0xFF101418, (int)(now / 40));

        g.drawString(this.font, "§6SURICAT // LAST SHELTER TERMINAL", x0 + 8, y0 + 6, 0xFFFFFF);
        String sector = "§7SECTOR #23 §8| §a" + (QuestManager.GROUPS.size() - 1) + " MODULES";
        g.drawString(this.font, sector, x0 + 210, y0 + 6, 0xAAAAAA);
        if ((now / 500) % 2 == 0) {
            g.drawString(this.font, "§c● LIVE", x0 + w - 126, y0 + 6, 0xFFFF4040);
        }
        g.drawString(this.font, "§c[X]", x0 + w - 22, y0 + 6, 0xFFFF4040);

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
            QuestVisuals.drawDitherBand(g, tx + tabW - 30, tabY + 3, 26, tabH - 6,
                ((active ? 0xC0 : 0x50) << 24) | (color & 0xFFFFFF), (int)(now / 120) + i * 3);
            if (active) {
                g.fill(tx, tabY + tabH - 2, tx + tabW - 2, tabY + tabH, color | 0xFF000000);
                g.fill(tx, tabY, tx + 3, tabY + tabH, color | 0xFF000000);
            }
            g.drawString(this.font, shortName(i), tx + 6, tabY + 6, active ? color : (hover ? 0xFFFFFF : 0xAAAAAA));
        }

        int scanY = y0 + 50 + (int)((now / 18) % (h - 74));
        g.fill(x0 + 4, scanY, x0 + w - 4, scanY + 1, 0x18FFFFFF);

        var player = this.minecraft != null ? this.minecraft.player : null;
        if (player != null) {
            UUID uuid = player.getUUID();
            ensureSelection(uuid);

            int listX = x0 + 6;
            int listY = y0 + 52;
            int listW = 205;
            int listH = h - 74;

            g.fill(listX - 2, listY - 2, listX + listW + 2, listY + listH + 2, 0xFF0C1014);

            g.enableScissor(listX, listY, listX + listW, listY + listH);
            int rowH = 34;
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
                QuestVisuals.drawDitherBand(g, listX + listW - 28, ry + 2, 24, rowH - 4,
                    0x40 << 24 | (color & 0xFFFFFF), (int)(now / 150));

                // Иконка / 3D-сущность
                Entity ent = QuestVisuals.getEntity(q);
                if (ent != null) {
                    QuestVisuals.renderEntity(g, ent, listX + 15, ry + 29, 7.0f, now);
                } else {
                    ItemStack icon = QuestVisuals.getPrimaryItem(q);
                    if (!icon.isEmpty()) g.renderItem(icon, listX + 6, ry + 9);
                }

                String title = (done ? "§a✔ " : "§e▸ ") + q.title();
                g.drawString(this.font, this.font.plainSubstrByWidth(title, listW - 46), listX + 28, ry + 5,
                    selected ? 0xFFFFFF : 0xDDDDDD);
                g.drawString(this.font, "§7" + this.font.plainSubstrByWidth(q.hint(), listW - 46), listX + 28, ry + 16, 0xAAAAAA);

                int prog = QuestManager.getProgress(uuid, q);
                int target = q.target();
                if (target > 0) {
                    int barX = listX + 28;
                    int barY = ry + 27;
                    int barW = listW - 36;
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
                for (int i = 0; i < Math.min(lines.size(), 3); i++) {
                    g.drawString(this.font, lines.get(i), detX + 6, lineY, 0xCCCCCC);
                    lineY += 10;
                }

                int boxY = detY + 62;
                int boxH = detH - 96;
                int itemBoxW = 118;
                int recBoxX = detX + itemBoxW + 6;
                int recBoxW = detW - itemBoxW - 12;

                g.fill(detX + 4, boxY, detX + 4 + itemBoxW, boxY + boxH, 0xFF10151A);
                g.fill(detX + 4, boxY, detX + 4 + itemBoxW, boxY + 1, 0x60FFFFFF);
                g.drawString(this.font, "§8ОБРАЗЕЦ / ЦЕЛЬ", detX + 8, boxY + 4, 0x777777);

                int px = detX + 4 + itemBoxW / 2;
                int bob = (int)(Math.sin(now / 320.0) * 2.5);
                int py = boxY + boxH / 2 - 4 + bob;
                g.fill(px - 22, py + 22, px + 22, py + 24, 0x40000000 | (color & 0xFFFFFF));

                Entity ent = QuestVisuals.getEntity(sel);
                if (ent != null) {
                    QuestVisuals.renderEntity(g, ent, px, py + 24, 24.0f, now);
                } else {
                    ItemStack preview = QuestVisuals.getPrimaryItem(sel);
                    if (!preview.isEmpty()) {
                        g.pose().pushPose();
                        g.pose().translate(px - 16, py - 16, 0);
                        g.pose().scale(2.0F, 2.0F, 1.0F);
                        g.renderItem(preview, 0, 0);
                        g.pose().popPose();
                    }
                }

                g.fill(recBoxX, boxY, recBoxX + recBoxW, boxY + boxH, 0xFF10151A);
                g.fill(recBoxX, boxY, recBoxX + recBoxW, boxY + 1, 0x60FFFFFF);

                QuestVisuals.RecipeData recipe = QuestVisuals.getRecipe(sel);
                if (recipe != null) {
                    g.drawString(this.font, "§8СХЕМА СБОРКИ / КРАФТ", recBoxX + 4, boxY + 4, 0x777777);
                    int cell = 18;
                    int gridSize = cell * 3;
                    int gx = recBoxX + 8;
                    int gy = boxY + 18;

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
                    int arrowX = gx + gridSize + 6;
                    int arrowY = gy + gridSize / 2 - 4;
                    g.drawString(this.font, "§7>>", arrowX, arrowY, 0xAAAAAA);

                    int outX = arrowX + 18;
                    int outY = gy + gridSize / 2 - 9;
                    g.fill(outX, outY, outX + 20, outY + 20, 0xFF1A2229);
                    g.fill(outX, outY, outX + 20, outY + 1, color | 0xFF000000);
                    if (!recipe.output().isEmpty()) {
                        g.renderItem(recipe.output(), outX + 2, outY + 2);
                    }
                    String outName = recipe.output().isEmpty() ? "?" : recipe.output().getHoverName().getString();
                    g.drawString(this.font, "§f" + this.font.plainSubstrByWidth(outName, recBoxW - 8),
                        recBoxX + 4, boxY + boxH - 12, 0xCCCCCC);
                } else {
                    g.drawString(this.font, "§8СКАНЕР ЦЕЛИ / ТЕЛЕМЕТРИЯ", recBoxX + 4, boxY + 4, 0x777777);
                    int cx = recBoxX + recBoxW / 2;
                    int cy = boxY + boxH / 2 + 4;
                    if (sel.type() == QuestManager.QuestType.KILL_ZOMBIE
                            || sel.type() == QuestManager.QuestType.KILL_ANY
                            || sel.type() == QuestManager.QuestType.KILL_ALL_TYPES) {
                        QuestVisuals.drawRadar(g, cx, cy, 24, color | 0xFF000000, now);
                    } else {
                        QuestVisuals.drawWaveform(g, recBoxX + 6, cy - 12, recBoxW - 12, 24, color | 0xFF000000, now);
                    }
                }

                int prog = QuestManager.getProgress(uuid, sel);
                int target = sel.target();
                int barX = detX + 4;
                int barY = detY + detH - 24;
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
        if ((now / 400) % 2 == 0) {
            g.drawString(this.font, "§6█", x0 + w - 16, y0 + h - 12, 0xFFE0A030);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = Math.min(560, this.width - 20);
        int h = Math.min(320, this.height - 20);
        int x0 = (this.width - w) / 2;
        int y0 = (this.height - h) / 2;

        if (mouseX >= x0 + w - 24 && mouseX <= x0 + w - 4 && mouseY >= y0 + 2 && mouseY <= y0 + 20) {
            this.onClose();
            return true;
        }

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
                    playClick(1.2f);
                }
                return true;
            }
        }

        int listX = x0 + 6;
        int listY = y0 + 52;
        int listW = 205;
        int rowH = 34;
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
        if (keyCode == 258) {
            activeTab = (activeTab + 1) % tabCount;
            selectedQuestId = null;
            playClick(1.2f);
            return true;
        }
        if (keyCode >= 49 && keyCode <= 54) {
            int idx = keyCode - 49;
            if (idx < tabCount) {
                activeTab = idx;
                selectedQuestId = null;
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
