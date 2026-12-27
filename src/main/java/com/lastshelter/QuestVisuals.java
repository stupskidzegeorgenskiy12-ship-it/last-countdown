package com.lastshelter;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public class QuestVisuals {
    public record RecipeData(ItemStack[] grid, ItemStack output) {}

    private static final Map<String, Entity> ENTITY_CACHE = new HashMap<>();

    public static ItemStack resolveItem(String namespace, String... keywords) {
        ItemStack fallback = ItemStack.EMPTY;
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
            if (!rl.getNamespace().equals(namespace)) continue;
            String path = rl.getPath();
            if (path.contains("spawn_egg") || path.contains("entity") || path.contains("shell")) continue;
            if (keywords.length == 0) return new ItemStack(item);
            for (String kw : keywords) {
                if (path.contains(kw)) return new ItemStack(item);
            }
            if (fallback.isEmpty()) fallback = new ItemStack(item);
        }
        return fallback;
    }

    public static ItemStack itemOrFallback(String id, Item fallbackItem) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (item == Items.AIR) return new ItemStack(fallbackItem);
        return new ItemStack(item);
    }

    // TaCZ: все пушки имеют ID tacz:modern_kinetic_gun; без компонента GunId модель "битая"
    public static ItemStack createTaczGun() {
        Item gunItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse("tacz:modern_kinetic_gun"));
        if (gunItem == Items.AIR) return new ItemStack(Items.CROSSBOW);
        ItemStack stack = new ItemStack(gunItem);

        try {
            CompoundTag tag = new CompoundTag();
            tag.putString("GunId", "tacz:ak47");
            tag.putString("AmmoCount", "30");
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        } catch (Throwable ignored) {}

        try {
            for (var entry : BuiltInRegistries.DATA_COMPONENT_TYPE.entrySet()) {
                ResourceLocation key = entry.getKey().location();
                if (!key.getNamespace().equals("tacz") && !key.getPath().contains("gun")) continue;
                var type = entry.getValue();
                try {
                    if (type.codec() != null) {
                        // Пробуем строку через кодек/рефлексию не трогаем — оставляем CUSTOM_DATA выше
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}

        // Если не удалось привязать компонент и игра рисует missing-текстуру, даём ванильный fallback
        if (stack.getComponentsPatch().isEmpty()) {
            return new ItemStack(Items.CROSSBOW);
        }
        return stack;
    }

    public static EntityType<?> getEntityType(String questId) {
        return switch (questId) {
            case "q3", "q4" -> EntityType.IRON_GOLEM;
            case "q6" -> EntityType.CREEPER;
            case "q8", "q9" -> EntityType.ZOMBIE;
            case "q11" -> EntityType.VILLAGER;
            case "q12" -> EntityType.ZOMBIE_VILLAGER;
            case "q16", "q17", "q18" -> EntityType.ZOMBIE;
            default -> null;
        };
    }

    public static Entity getEntity(QuestManager.Quest q) {
        EntityType<?> type = getEntityType(q.id());
        if (type == null) return null;
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) return null;

        Entity cached = ENTITY_CACHE.get(q.id());
        if (cached != null && cached.level() == level) return cached;

        Entity created = type.create(level);
        if (created == null) return null;
        if (q.id().equals("q4") && created instanceof IronGolem golem) {
            golem.setHealth(Math.max(1.0F, golem.getMaxHealth() * 0.25F));
        }
        ENTITY_CACHE.put(q.id(), created);
        return created;
    }

    // footY — координата ног в GUI (модель растёт вверх от неё)
    public static void renderEntity(GuiGraphics g, Entity entity, int x, int footY, float scale, long now) {
        if (entity == null) return;
        Minecraft mc = Minecraft.getInstance();
        float yaw = (float)((now / 25.0) % 360.0);
        g.pose().pushPose();
        g.pose().translate(x, footY, 50.0);
        g.pose().scale(scale, -scale, scale);
        g.pose().mulPose(Axis.YP.rotationDegrees(yaw));
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        dispatcher.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, g.pose(),
            mc.renderBuffers().bufferSource(), 0xF000F0);
        mc.renderBuffers().bufferSource().endBatch();
        Lighting.setupFor3DItems();
        g.pose().popPose();
    }

    public static ItemStack getPrimaryItem(QuestManager.Quest q) {
        return switch (q.id()) {
            case "q1" -> new ItemStack(Items.WRITTEN_BOOK);
            case "q2" -> {
                ItemStack s = resolveItem("sanity_renewed", "garland", "wreath", "crown");
                yield s.isEmpty() ? new ItemStack(Items.FLOWERING_AZALEA) : s;
            }
            case "q3", "q4" -> new ItemStack(Items.IRON_INGOT);
            case "q5" -> new ItemStack(Items.IRON_SWORD);
            case "q6" -> new ItemStack(Items.GUNPOWDER);
            case "q7" -> createTaczGun();
            case "q8", "q9" -> new ItemStack(Items.ZOMBIE_HEAD);
            case "q10" -> new ItemStack(Items.RED_BED);
            case "q11" -> new ItemStack(Items.EMERALD);
            case "q12" -> new ItemStack(Items.ROTTEN_FLESH);
            case "q13" -> {
                ItemStack s = resolveItem("superbwarfare", "mortar", "artillery", "cannon");
                yield s.isEmpty() ? new ItemStack(Items.TNT) : s;
            }
            case "q14" -> new ItemStack(Items.TNT);
            case "q15" -> new ItemStack(Items.LEATHER_BOOTS);
            case "q16", "q17", "q18", "q19" -> new ItemStack(Items.ZOMBIE_HEAD);
            case "q20" -> new ItemStack(Items.WRITABLE_BOOK);
            case "q21" -> itemOrFallback("kiloton:uranium_ore", Items.DEEPSLATE_EMERALD_ORE);
            case "q22" -> itemOrFallback("kiloton:enriched_uranium", Items.GLOWSTONE_DUST);
            case "q23" -> itemOrFallback("kiloton:plutonium", Items.NETHER_STAR);
            case "q24" -> itemOrFallback("kiloton:nuclear_bomb", Items.TNT);
            case "q25" -> itemOrFallback("kiloton:vault_door", Items.IRON_DOOR);
            case "q26" -> new ItemStack(Items.CLOCK);
            default -> ItemStack.EMPTY;
        };
    }

    public static RecipeData getRecipe(QuestManager.Quest q) {
        if (q.id().equals("q2")) {
            ItemStack[] grid = new ItemStack[9];
            Item[] flowers = {
                Items.POPPY, Items.DANDELION, Items.CORNFLOWER, Items.OXEYE_DAISY,
                Items.ALLIUM, Items.AZURE_BLUET, Items.RED_TULIP, Items.ORANGE_TULIP
            };
            int f = 0;
            for (int i = 0; i < 9; i++) {
                if (i == 4) grid[i] = ItemStack.EMPTY;
                else grid[i] = new ItemStack(flowers[f++ % flowers.length]);
            }
            ItemStack out = resolveItem("sanity_renewed", "garland", "wreath", "crown");
            if (out.isEmpty()) out = new ItemStack(Items.FLOWERING_AZALEA);
            return new RecipeData(grid, out);
        }
        if (q.id().equals("q5")) {
            ItemStack[] grid = new ItemStack[9];
            grid[0] = new ItemStack(Items.IRON_INGOT);
            grid[3] = new ItemStack(Items.IRON_INGOT);
            grid[7] = new ItemStack(Items.STICK);
            return new RecipeData(grid, new ItemStack(Items.IRON_SWORD));
        }
        return null;
    }

    public static void drawHazardStripes(GuiGraphics g, int x, int y, int w, int h, int colA, int colB, int offset) {
        g.fill(x, y, x + w, y + h, colA);
        for (int i = -h; i < w; i += 8) {
            int sx = x + i + (offset % 8);
            for (int row = 0; row < h; row++) {
                int px1 = Math.max(x, sx + row);
                int px2 = Math.min(x + w, sx + row + 4);
                if (px1 < px2) g.fill(px1, y + row, px2, y + row + 1, colB);
            }
        }
    }

    public static void drawDitherBand(GuiGraphics g, int x, int y, int w, int h, int color, int phase) {
        int a = (color >> 24) & 0xFF;
        if (a == 0) a = 0x80;
        int rgb = color & 0xFFFFFF;
        for (int dy = 0; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) {
                int check = ((dx + dy + phase) & 1);
                int dens = (dx * 4) / Math.max(1, w);
                boolean draw = switch (dens) {
                    case 0 -> true;
                    case 1 -> ((dx + dy + phase) % 3 != 0);
                    case 2 -> check == 0;
                    default -> ((dx + phase) & 1) == 0 && ((dy) & 1) == 0;
                };
                if (draw) {
                    g.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, (a << 24) | rgb);
                }
            }
        }
    }

    public static void drawRadar(GuiGraphics g, int cx, int cy, int r, int color, long now) {
        int dark = (0x60 << 24) | (color & 0xFFFFFF);
        g.fill(cx - r, cy, cx + r + 1, cy + 1, dark);
        g.fill(cx, cy - r, cx + 1, cy + r + 1, dark);
        for (int ring = r / 2; ring <= r; ring += Math.max(4, r / 2)) {
            drawCircle(g, cx, cy, ring, dark);
        }
        double angle = (now % 2000) / 2000.0 * Math.PI * 2.0;
        for (int step = 0; step < r; step++) {
            int px = cx + (int)(Math.cos(angle) * step);
            int py = cy + (int)(Math.sin(angle) * step);
            g.fill(px, py, px + 1, py + 1, color);
        }
        if ((now / 400) % 2 == 0) {
            g.fill(cx + r / 3, cy - r / 3, cx + r / 3 + 2, cy - r / 3 + 2, 0xFFFF4040);
        }
        if ((now / 600) % 2 == 0) {
            g.fill(cx - r / 2, cy + r / 4, cx - r / 2 + 2, cy + r / 4 + 2, 0xFF40FF80);
        }
    }

    private static void drawCircle(GuiGraphics g, int cx, int cy, int r, int color) {
        int steps = Math.max(16, r * 4);
        for (int i = 0; i < steps; i++) {
            double a = (i / (double) steps) * Math.PI * 2.0;
            int px = cx + (int) Math.round(Math.cos(a) * r);
            int py = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(px, py, px + 1, py + 1, color);
        }
    }

    public static void drawWaveform(GuiGraphics g, int x, int y, int w, int h, int color, long now) {
        g.fill(x, y + h / 2, x + w, y + h / 2 + 1, (0x40 << 24) | (color & 0xFFFFFF));
        int prevY = y + h / 2;
        for (int i = 0; i < w; i++) {
            double t = (now / 180.0) + i * 0.25;
            int py = y + h / 2 + (int)(Math.sin(t) * Math.cos(t * 0.37) * (h / 2 - 1));
            int y1 = Math.min(prevY, py);
            int y2 = Math.max(prevY, py);
            g.fill(x + i, y1, x + i + 1, y2 + 1, color);
            prevY = py;
        }
    }
}
