package com.lastshelter;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import java.util.Set;

public class QuestVisuals {
    public record RecipeData(ItemStack[] grid, ItemStack output) {}

    private static final Map<String, Entity> ENTITY_CACHE = new HashMap<>();

    private static final Set<String> VALID_TACZ_GUN_IDS = Set.of(
        "tacz:glock_17", "tacz:ak47", "tacz:m4a1", "tacz:m700", "tacz:rpk", "tacz:rpg7"
    );

    public static ItemStack resolveItem(String namespace, String... keywords) {
        for (String kw : keywords) {
            for (Item item : BuiltInRegistries.ITEM) {
                ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
                if (!rl.getNamespace().equals(namespace)) continue;
                String path = rl.getPath();
                if (path.contains("spawn_egg") || path.contains("entity") || path.contains("shell")) continue;
                if (path.contains(kw)) return new ItemStack(item);
            }
        }
        if (keywords.length == 0) {
            for (Item item : BuiltInRegistries.ITEM) {
                ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
                if (rl.getNamespace().equals(namespace)) return new ItemStack(item);
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack named(ItemStack stack, String name) {
        if (!stack.isEmpty()) {
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        }
        return stack;
    }

    public static ItemStack itemOrFallback(String id, Item fallbackItem) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (item == Items.AIR) return new ItemStack(fallbackItem);
        return new ItemStack(item);
    }

    public static ItemStack createTaczGun() {
        return getTaczGun("tacz:ak47", Items.CROSSBOW);
    }

    public static ItemStack getTaczGun(String gunId, Item fallback) {
        if (!VALID_TACZ_GUN_IDS.contains(gunId)) return new ItemStack(fallback);
        Item gunItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse("tacz:modern_kinetic_gun"));
        if (gunItem == Items.AIR) return new ItemStack(fallback);
        ItemStack stack = new ItemStack(gunItem);
        try {
            CompoundTag tag = new CompoundTag();
            tag.putString("GunId", gunId);
            tag.putString("AmmoCount", "30");
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        } catch (Throwable ignored) {}
        if (stack.getComponentsPatch().isEmpty()) return new ItemStack(fallback);
        return stack;
    }

    public static ItemStack getTaczAmmo(String caliber, Item fallback) {
        return new ItemStack(fallback);
    }

    public static ItemStack getTable(String keyword, Item fallback) {
        return new ItemStack(fallback);
    }

    public static ItemStack getMaterial(String key) {
        return switch (key) {
            case "logs" -> new ItemStack(Items.OAK_LOG);
            case "iron" -> new ItemStack(Items.IRON_INGOT);
            case "iron_block" -> new ItemStack(Items.IRON_BLOCK);
            case "copper" -> new ItemStack(Items.COPPER_INGOT);
            case "glass" -> new ItemStack(Items.GLASS);
            case "chest" -> new ItemStack(Items.CHEST);
            case "redstone_torch" -> new ItemStack(Items.REDSTONE_TORCH);
            case "gunpowder" -> new ItemStack(Items.GUNPOWDER);
            case "gold" -> new ItemStack(Items.GOLD_INGOT);
            case "diamond" -> new ItemStack(Items.DIAMOND);
            case "lapis" -> new ItemStack(Items.LAPIS_LAZULI);
            case "quartz" -> new ItemStack(Items.QUARTZ);
            case "blaze_rod" -> new ItemStack(Items.BLAZE_ROD);
            case "netherite" -> new ItemStack(Items.NETHERITE_INGOT);
            case "ammo_box" -> new ItemStack(Items.CHEST);
            default -> ItemStack.EMPTY;
        };
    }

    // ===== SUPERB WARFARE =====
    public static ItemStack superbGalena() {
        ItemStack s = resolveItem("superbwarfare", "galena_ore", "galena", "raw_galena", "lead_ore");
        return s.isEmpty() ? named(new ItemStack(Items.RAW_IRON), "§fГалена / Свинцовая руда") : s;
    }
    public static ItemStack superbScheelite() {
        ItemStack s = resolveItem("superbwarfare", "scheelite_ore", "scheelite", "raw_scheelite", "tungsten_ore");
        return s.isEmpty() ? named(new ItemStack(Items.RAW_GOLD), "§fШеелит / Вольфрамовая руда") : s;
    }
    public static ItemStack superbSilver() {
        ItemStack s = resolveItem("superbwarfare", "silver_ore", "raw_silver", "deepslate_silver");
        return s.isEmpty() ? named(new ItemStack(Items.RAW_COPPER), "§fСеребряная руда") : s;
    }
    public static ItemStack superbHammer() {
        ItemStack s = resolveItem("superbwarfare", "hammer");
        return s.isEmpty() ? named(new ItemStack(Items.IRON_AXE), "§fМолот (Hammer)") : s;
    }
    public static ItemStack superbCopperPlate() {
        ItemStack s = resolveItem("superbwarfare", "copper_plate", "plate");
        return s.isEmpty() ? named(new ItemStack(Items.COPPER_INGOT), "§fМедная пластина") : s;
    }
    public static ItemStack superbIronPowder() {
        ItemStack s = resolveItem("superbwarfare", "iron_powder", "powder");
        return s.isEmpty() ? named(new ItemStack(Items.GUNPOWDER), "§fЖелезный порошок") : s;
    }
    public static ItemStack superbCoalPowder() {
        ItemStack s = resolveItem("superbwarfare", "coal_powder");
        return s.isEmpty() ? named(new ItemStack(Items.COAL), "§fУгольный порошок") : s;
    }
    public static ItemStack superbSteel() {
        ItemStack s = resolveItem("superbwarfare", "steel_ingot", "steel");
        return s.isEmpty() ? named(new ItemStack(Items.IRON_INGOT), "§fСтальной слиток") : s;
    }
    public static ItemStack superbBlueprint(int tier) {
        String[] names = {"common", "rare", "epic", "legendary"};
        String[] colors = {"§f", "§9", "§5", "§6"};
        String[] labels = {"Обычный", "Редкий", "Эпический", "Легендарный"};
        ItemStack s = resolveItem("superbwarfare", "blueprint_" + names[tier], "blueprint", names[tier]);
        if (s.isEmpty()) s = new ItemStack(Items.PAPER);
        return named(s, colors[tier] + "Чертёж: " + labels[tier]);
    }
    public static ItemStack superbMaterialPack(int tier) {
        String[] names = {"common", "rare", "epic", "legendary"};
        String[] colors = {"§f", "§9", "§5", "§6"};
        String[] labels = {"Обычный", "Редкий", "Эпический", "Легендарный"};
        ItemStack s = resolveItem("superbwarfare", "material_pack_" + names[tier], "material_pack", "pack", names[tier]);
        if (s.isEmpty()) {
            Item fallback = switch (tier) {
                case 0 -> Items.IRON_INGOT;
                case 1 -> Items.IRON_BLOCK;
                case 2 -> Items.NETHERITE_SCRAP;
                default -> Items.NETHERITE_INGOT;
            };
            s = new ItemStack(fallback);
        }
        return named(s, colors[tier] + "Материал-пак: " + labels[tier]);
    }
    public static ItemStack superbTungstenPowder() {
        ItemStack s = resolveItem("superbwarfare", "tungsten_powder", "scheelite_powder");
        return s.isEmpty() ? named(new ItemStack(Items.GUNPOWDER), "§fВольфрамовый порошок") : s;
    }
    public static ItemStack superbCarbide() {
        ItemStack s = resolveItem("superbwarfare", "carbide_ingot", "cemented_carbide", "carbide");
        return s.isEmpty() ? named(new ItemStack(Items.NETHERITE_SCRAP), "§fКарбидный слиток") : s;
    }
    public static ItemStack superbHomemadeShotgun() {
        ItemStack s = resolveItem("superbwarfare", "homemade_shotgun", "shotgun");
        return s.isEmpty() ? named(new ItemStack(Items.CROSSBOW), "§fДробовик (Homemade)") : s;
    }
    public static ItemStack superbIronBarrel() {
        ItemStack s = resolveItem("superbwarfare", "iron_barrel", "barrel");
        return s.isEmpty() ? named(new ItemStack(Items.IRON_INGOT), "§fЖелезный ствол") : s;
    }
    public static ItemStack superbAmmo(String type) {
        ItemStack s = resolveItem("superbwarfare", "ammo_" + type, type + "_ammo", type + "_bullet");
        if (s.isEmpty()) s = resolveItem("superbwarfare", "ammo", "bullet");
        if (s.isEmpty()) {
            Item fallback = switch (type) {
                case "rifle" -> Items.ARROW;
                case "shotgun" -> Items.FIREWORK_STAR;
                case "sniper" -> Items.SPECTRAL_ARROW;
                case "heavy" -> Items.FIRE_CHARGE;
                default -> Items.GUNPOWDER;
            };
            s = new ItemStack(fallback);
        }
        return s;
    }
    public static ItemStack superbPrimer() {
        ItemStack s = resolveItem("superbwarfare", "primer", "capsule");
        return s.isEmpty() ? named(new ItemStack(Items.FLINT), "§fКапсюль") : s;
    }
    public static ItemStack superbWeapon(String... keywords) {
        ItemStack s = resolveItem("superbwarfare", keywords);
        return s.isEmpty() ? named(new ItemStack(Items.IRON_SWORD), "§fОружие Superb Warfare") : s;
    }
    public static ItemStack superbReforgeTable() {
        ItemStack s = resolveItem("superbwarfare", "gun_reforge", "reforge");
        return s.isEmpty() ? named(new ItemStack(Items.SMITHING_TABLE), "§fВерстак перековки") : s;
    }
    public static ItemStack superbVehicleTable() {
        ItemStack s = resolveItem("superbwarfare", "vehicle_assembling", "vehicle");
        return s.isEmpty() ? named(new ItemStack(Items.CRAFTING_TABLE), "§fВерстак сборки техники") : s;
    }
    public static ItemStack superbChargingStation() {
        ItemStack s = resolveItem("superbwarfare", "charging_station", "charging");
        return s.isEmpty() ? named(new ItemStack(Items.LODESTONE), "§fЗарядная станция") : s;
    }
    public static ItemStack superbCrowbar() {
        ItemStack s = resolveItem("superbwarfare", "crowbar");
        return s.isEmpty() ? named(new ItemStack(Items.IRON_PICKAXE), "§fЛом (Crowbar)") : s;
    }

    // ===== KILOTON =====
    public static ItemStack kilotonItem(String fallbackName, Item fallbackItem, String... keywords) {
        ItemStack s = resolveItem("kiloton", keywords);
        if (s.isEmpty()) s = new ItemStack(fallbackItem);
        return named(s, fallbackName);
    }
    public static ItemStack kilotonUraniumOre() { return kilotonItem("§aУрановая руда", Items.DEEPSLATE_EMERALD_ORE, "uranium_ore", "uranium"); }
    public static ItemStack kilotonMill() { return kilotonItem("§aУрановая мельница", Items.IRON_BLOCK, "uranium_mill", "mill", "crusher"); }
    public static ItemStack kilotonCentrifuge() { return kilotonItem("§aКаскад газовых центрифуг", Items.HOPPER, "centrifuge", "gas_centrifuge"); }
    public static ItemStack kilotonBreeder() { return kilotonItem("§aРеактор-размножитель", Items.BLAST_FURNACE, "breeder", "breeder_reactor", "reactor"); }
    public static ItemStack kilotonFoundry() { return kilotonItem("§aЛитейная сердечников", Items.CAULDRON, "core_foundry", "foundry", "casting"); }
    public static ItemStack kilotonSolar() { return kilotonItem("§aСолнечная панель", Items.DAYLIGHT_DETECTOR, "solar_panel", "solar"); }
    public static ItemStack kilotonCable() { return kilotonItem("§aКабель (до 1 000 000 FE/t)", Items.REDSTONE_BLOCK, "cable", "wire", "energy_cable"); }
    public static ItemStack kilotonEnriched() { return kilotonItem("§aОбогащённый уран", Items.GLOWSTONE_DUST, "enriched_uranium", "enriched"); }
    public static ItemStack kilotonPlutonium() { return kilotonItem("§aПлутоний", Items.NETHER_STAR, "plutonium"); }
    public static ItemStack kilotonCore() { return kilotonItem("§aЯдро бомбы (Core)", Items.HEAVY_CORE, "core", "pit", "uranium_core", "plutonium_core"); }
    public static ItemStack kilotonNuclearBomb() { return kilotonItem("§aЯдерная бомба", Items.TNT, "nuclear_bomb", "fission_bomb", "bomb"); }
    public static ItemStack kilotonThermoBomb() { return kilotonItem("§aТермоядерная бомба", Items.END_CRYSTAL, "thermonuclear_bomb", "hydrogen_bomb", "thermo"); }
    public static ItemStack kilotonTacticalMissile() { return kilotonItem("§aТактическая ракета (20 км)", Items.FIREWORK_ROCKET, "tactical_missile", "missile"); }
    public static ItemStack kilotonIcbm() { return kilotonItem("§aМБР / Тяжёлая МБР (15 Мт)", Items.SPECTRAL_ARROW, "heavy_icbm", "icbm"); }
    public static ItemStack kilotonLaunchPad() { return kilotonItem("§aПусковая платформа 3×3", Items.OBSIDIAN, "launch_pad", "launch_platform", "silo"); }
    public static ItemStack kilotonConsole() { return kilotonItem("§aПульт управления пуском", Items.TARGET, "launch_console", "console"); }
    public static ItemStack kilotonDesignator() { return kilotonItem("§aЛазерный целеуказатель", Items.SPYGLASS, "laser_designator", "designator", "laser"); }
    public static ItemStack kilotonRadar() { return kilotonItem("§aРадар ПРО", Items.DAYLIGHT_DETECTOR, "radar"); }
    public static ItemStack kilotonInterceptor() { return kilotonItem("§aБатарея перехватчиков", Items.DISPENSER, "interceptor", "sam", "patriot"); }
    public static ItemStack kilotonHazmat() { return kilotonItem("§aКостюм химзащиты", Items.LEATHER_CHESTPLATE, "hazmat", "hazmat_suit"); }
    public static ItemStack kilotonExosuit() { return kilotonItem("§aЭкзокостюм", Items.NETHERITE_CHESTPLATE, "exosuit"); }
    public static ItemStack kilotonShower() { return kilotonItem("§aДезактивационный душ", Items.WATER_BUCKET, "shower", "decontamination"); }
    public static ItemStack kilotonIodide() { return kilotonItem("§aЙодид калия", Items.SUGAR, "potassium_iodide", "iodide", "pill"); }
    public static ItemStack kilotonGeiger() { return kilotonItem("§aСчётчик Гейгера", Items.COMPASS, "geiger", "dosimeter"); }
    public static ItemStack kilotonVaultDoor() { return kilotonItem("§aВзрывозащитная дверь 3×3 / 5×5", Items.IRON_DOOR, "vault_door", "hermetic_door", "blast_door", "door"); }
    public static ItemStack kilotonSurveyMeter() { return kilotonItem("§aИзмеритель убежища", Items.SPYGLASS, "shelter_survey", "survey_meter", "meter"); }
    public static ItemStack kilotonCommandCenter() { return kilotonItem("§aШтаб фракции (Escalation)", Items.BEACON, "command_center", "hq", "escalation"); }

    // ===== QUESTS & ENTITIES =====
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

    public static void renderEntity(GuiGraphics g, Entity entity, int x, int footY, float scale, long now) {
        if (entity == null) return;
        Minecraft mc = Minecraft.getInstance();
        float yaw = (float)((now / 130.0) % 360.0);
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
            case "q13" -> superbWeapon("mortar", "artillery", "cannon");
            case "q14" -> new ItemStack(Items.TNT);
            case "q15" -> new ItemStack(Items.LEATHER_BOOTS);
            case "q16", "q17", "q18", "q19" -> new ItemStack(Items.ZOMBIE_HEAD);
            case "q20" -> new ItemStack(Items.WRITABLE_BOOK);
            case "q21" -> kilotonUraniumOre();
            case "q22" -> kilotonEnriched();
            case "q23" -> kilotonPlutonium();
            case "q24" -> kilotonNuclearBomb();
            case "q25" -> kilotonVaultDoor();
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
            grid[1] = new ItemStack(Items.IRON_INGOT);
            grid[4] = new ItemStack(Items.IRON_INGOT);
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

    // ==================== БАННЕРЫ-РАЗДЕЛЫ ====================

    public static void drawDitherBand(GuiGraphics g, int x, int y, int w, int h, int color, int phase) {
        int a = (color >> 24) & 0xFF;
        if (a == 0) a = 0x80;
        int rgb = color & 0xFFFFFF;
        for (int dy = 0; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) {
                int dens = (dx * 4) / Math.max(1, w);
                boolean draw = switch (dens) {
                    case 0 -> true;
                    case 1 -> ((dx + dy + phase) % 3 != 0);
                    case 2 -> ((dx + dy + phase) & 1) == 0;
                    default -> ((dx + phase) & 1) == 0 && (dy & 1) == 0;
                };
                if (draw) g.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, (a << 24) | rgb);
            }
        }
    }

    public static void drawBanner(GuiGraphics g, int x, int y, int w, int h, int color, String iconKey, long now) {
        int rgb = color & 0xFFFFFF;
        // тёмный фон баннера
        g.fill(x, y, x + w, y + h, 0xFF0B1015);
        // цветная полоса слева
        g.fill(x, y, x + 3, y + h, 0xFF000000 | rgb);
        // дизеринг-переход к правой части
        drawDitherBand(g, x + w / 3, y + 1, w / 3, h - 2, (0xB0 << 24) | rgb, (int)(now / 140));
        // лёгкая подсветка верхней грани
        g.fill(x, y, x + w, y + 1, 0x30FFFFFF);
        g.fill(x, y + h - 1, x + w, y + h, 0x50000000);
        // иконка справа
        int ix = x + w - 23;
        int iy = y + 1;
        drawIcon(g, ix, iy, iconKey, rgb, now);
    }

    private static void drawIcon(GuiGraphics g, int x, int y, String key, int rgb, long now) {
        switch (key) {
            case "bomb" -> iconBomb(g, x, y, now);
            case "missile" -> iconMissile(g, x, y, now);
            case "radar" -> iconRadar(g, x, y, now);
            case "radiation" -> iconRadiation(g, x, y, now);
            case "bunker" -> iconBunker(g, x, y, now);
            case "power" -> iconPower(g, x, y, now);
            case "fission" -> iconFission(g, x, y, now);
            case "fusion" -> iconFusion(g, x, y, now);
            case "aftermath" -> iconAftermath(g, x, y, now);
            case "gun" -> iconGun(g, x, y, now);
            case "ammo" -> iconAmmo(g, x, y, now);
            case "attachment" -> iconAttachment(g, x, y, now);
            case "gunsmith" -> iconGunsmith(g, x, y, now);
            case "ore" -> iconOre(g, x, y, now);
            case "hammer" -> iconHammer(g, x, y, now);
            case "steel" -> iconSteel(g, x, y, now);
            case "blueprint" -> iconBlueprint(g, x, y, now);
            case "shotgun" -> iconShotgun(g, x, y, now);
            case "vehicle" -> iconVehicle(g, x, y, now);
            case "uranium" -> iconUranium(g, x, y, now);
            case "mill" -> iconMill(g, x, y, now);
            case "centrifuge" -> iconCentrifuge(g, x, y, now);
            case "reactor" -> iconReactor(g, x, y, now);
            case "foundry" -> iconFoundry(g, x, y, now);
            case "warhead" -> iconWarhead(g, x, y, now);
            case "core" -> iconCore(g, x, y, now);
            case "silo" -> iconSilo(g, x, y, now);
            case "console" -> iconConsole(g, x, y, now);
            case "shield" -> iconShield(g, x, y, now);
            case "hazmat" -> iconHazmat(g, x, y, now);
            case "vault" -> iconVault(g, x, y, now);
            case "hq" -> iconHq(g, x, y, now);
            default -> iconDefault(g, x, y, rgb, now);
        }
    }

    private static void drawCirclePx(GuiGraphics g, int cx, int cy, int r, int color) {
        int steps = Math.max(12, r * 4);
        for (int i = 0; i < steps; i++) {
            double a = (i / (double) steps) * Math.PI * 2.0;
            int px = cx + (int) Math.round(Math.cos(a) * r);
            int py = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(px, py, px + 1, py + 1, color);
        }
    }

    private static void iconBomb(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 9, y + 9, x + 11, y + 15, 0xFFFFD27A);
        g.fill(x + 8, y + 12, x + 12, y + 14, 0xFFFFA040);
        g.fill(x + 5, y + 4, x + 15, y + 6, 0xFFFFB040);
        g.fill(x + 3, y + 6, x + 17, y + 8, 0xFFFF8A20);
        g.fill(x + 6, y + 2, x + 14, y + 4, 0xFFFFD060);
        if ((now / 300) % 2 == 0) g.fill(x + 8, y + 1, x + 12, y + 2, 0xFFFFE080);
        g.fill(x + 1, y + 9, x + 5, y + 11, 0x80FFA040);
        g.fill(x + 15, y + 9, x + 19, y + 11, 0x80FFA040);
    }

    private static void iconMissile(GuiGraphics g, int x, int y, long now) {
        for (int i = 0; i < 12; i++) {
            int px = x + 4 + i;
            int py = y + 13 - i;
            int c = i > 9 ? 0xFFFF3030 : (i > 6 ? 0xFFE8E8E8 : 0xFFB0B0B0);
            g.fill(px, py, px + 2, py + 2, c);
        }
        g.fill(x + 2, y + 13, x + 5, y + 15, 0xFFFFA030);
        if ((now / 200) % 2 == 0) g.fill(x + 1, y + 14, x + 3, y + 15, 0xFFFFE060);
    }

    private static void iconRadar(GuiGraphics g, int x, int y, long now) {
        int cx = x + 10, cy = y + 8;
        int green = 0xFF40E070;
        int dark = 0xFF18502A;
        g.fill(cx - 7, cy, cx + 8, cy + 1, dark);
        g.fill(cx, cy - 7, cx + 1, cy + 8, dark);
        drawCirclePx(g, cx, cy, 4, dark);
        drawCirclePx(g, cx, cy, 7, dark);
        double a = (now % 2000) / 2000.0 * Math.PI * 2;
        for (int r = 1; r <= 7; r++) {
            int px = cx + (int)(Math.cos(a) * r);
            int py = cy + (int)(Math.sin(a) * r);
            g.fill(px, py, px + 1, py + 1, green);
        }
        for (int i = 0; i < 4; i++) g.fill(x + 17, y + 3 + i * 3, x + 20, y + 4 + i * 3, dark);
    }

    private static void iconRadiation(GuiGraphics g, int x, int y, long now) {
        int cx = x + 10, cy = y + 8;
        int black = 0xFF151515;
        g.fill(cx - 1, cy - 6, cx + 2, cy - 1, black);
        g.fill(cx - 6, cy + 1, cx - 1, cy + 4, black);
        g.fill(cx + 2, cy + 1, cx + 7, cy + 4, black);
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, black);
    }

    private static void iconBunker(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 2, y + 4, x + 19, y + 13, 0xFF4A5560);
        g.fill(x + 2, y + 4, x + 19, y + 5, 0xFF6A7580);
        int cx = x + 13, cy = y + 8;
        g.fill(cx - 3, cy, cx + 4, cy + 1, 0xFFFF3030);
        g.fill(cx, cy - 3, cx + 1, cy + 4, 0xFFFF3030);
        for (int i = 0; i < 18; i += 4) {
            g.fill(x + 2 + i, y + 12, x + 4 + i, y + 14, 0xFFFFC020);
        }
    }

    private static void iconPower(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 2, y + 3, x + 18, y + 5, 0xFFFF9020);
        g.fill(x + 2, y + 7, x + 18, y + 9, 0xFFFFD030);
        g.fill(x + 2, y + 11, x + 18, y + 13, 0xFF40C0FF);
        int sx = x + 11;
        g.fill(sx, y + 2, sx + 2, y + 6, 0xFFFFFF80);
        g.fill(sx - 2, y + 6, sx + 1, y + 8, 0xFFFFFF80);
        g.fill(sx, y + 8, sx + 2, y + 13, 0xFFFFFF80);
    }

    private static void iconFission(GuiGraphics g, int x, int y, long now) {
        for (int i = 0; i < 6; i++) {
            int px = x + 4 + i * 2;
            g.fill(px, y + 3, px + 1, y + 14, 0xFF80B0E0);
            g.fill(px, y + 3, px + 1, y + 5, 0xFFD0E8FF);
        }
        g.fill(x + 2, y + 14, x + 19, y + 15, 0xFF204080);
    }

    private static void iconFusion(GuiGraphics g, int x, int y, long now) {
        int cx = x + 10, cy = y + 9;
        for (int a = 0; a < 360; a += 12) {
            double rad = Math.toRadians(a);
            int px = cx + (int)(Math.cos(rad) * 7);
            int py = cy + (int)(Math.sin(rad) * 3);
            g.fill(px, py, px + 2, py + 1, 0xFFE060FF);
        }
        g.fill(cx, y + 3, cx + 2, y + 13, 0xFF9050C0);
    }

    private static void iconAftermath(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 2, y + 12, x + 19, y + 15, 0xFF4A3828);
        g.fill(x + 5, y + 10, x + 7, y + 12, 0xFF40E070);
        g.fill(x + 9, y + 9, x + 11, y + 12, 0xFF60F080);
        g.fill(x + 13, y + 11, x + 15, y + 12, 0xFF40E070);
        g.fill(x + 16, y + 4, x + 18, y + 12, 0xFF302018);
        g.fill(x + 14, y + 3, x + 18, y + 4, 0xFF302018);
        g.fill(x + 15, y + 2, x + 17, y + 3, 0xFF40C060);
    }

    private static void iconGun(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 3, y + 7, x + 17, y + 9, 0xFF808890);
        g.fill(x + 5, y + 9, x + 8, y + 13, 0xFF505860);
        g.fill(x + 12, y + 9, x + 14, y + 11, 0xFF505860);
        g.fill(x + 3, y + 6, x + 4, y + 10, 0xFFA0A8B0);
    }

    private static void iconAmmo(GuiGraphics g, int x, int y, long now) {
        for (int i = 0; i < 3; i++) {
            int px = x + 4 + i * 5;
            g.fill(px, y + 5, px + 3, y + 12, 0xFFD0A020);
            g.fill(px, y + 3, px + 3, y + 5, 0xFFE0C060);
        }
    }

    private static void iconAttachment(GuiGraphics g, int x, int y, long now) {
        int cx = x + 10, cy = y + 8;
        drawCirclePx(g, cx, cy, 6, 0xFF808890);
        g.fill(cx - 1, cy - 6, cx + 2, cy + 7, 0xFFA0A8B0);
        g.fill(cx - 6, cy - 1, cx + 7, cy + 2, 0xFFA0A8B0);
    }

    private static void iconGunsmith(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 3, y + 7, x + 17, y + 10, 0xFF8A6030);
        g.fill(x + 3, y + 10, x + 5, y + 14, 0xFF6A4820);
        g.fill(x + 15, y + 10, x + 17, y + 14, 0xFF6A4820);
        g.fill(x + 6, y + 4, x + 8, y + 7, 0xFFC0C0C0);
        g.fill(x + 12, y + 3, x + 14, y + 7, 0xFFD0A020);
    }

    private static void iconOre(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 5, x + 16, y + 13, 0xFF6A6A72);
        g.fill(x + 5, y + 4, x + 15, y + 5, 0xFF8A8A92);
        g.fill(x + 6, y + 7, x + 8, y + 9, 0xFFFFD040);
        g.fill(x + 11, y + 9, x + 13, y + 11, 0xFF40E070);
        g.fill(x + 9, y + 5, x + 10, y + 6, 0xFFB0B0B8);
    }

    private static void iconHammer(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 5, y + 3, x + 15, y + 6, 0xFF9AA0A8);
        g.fill(x + 9, y + 6, x + 11, y + 14, 0xFF8A6030);
    }

    private static void iconSteel(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 8, x + 16, y + 12, 0xFF9AA0A8);
        g.fill(x + 5, y + 6, x + 15, y + 8, 0xFFC0C6CE);
        g.fill(x + 6, y + 4, x + 14, y + 6, 0xFFDDE2E8);
    }

    private static void iconBlueprint(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 3, x + 16, y + 14, 0xFFE0D8B0);
        g.fill(x + 6, y + 5, x + 14, y + 6, 0xFF405080);
        g.fill(x + 6, y + 8, x + 12, y + 9, 0xFF405080);
        g.fill(x + 6, y + 11, x + 13, y + 12, 0xFF405080);
    }

    private static void iconShotgun(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 3, y + 7, x + 18, y + 9, 0xFF9098A0);
        g.fill(x + 4, y + 9, x + 10, y + 11, 0xFF6A4820);
        g.fill(x + 11, y + 9, x + 13, y + 12, 0xFF505860);
        g.fill(x + 14, y + 9, x + 18, y + 10, 0xFF606870);
    }

    private static void iconVehicle(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 3, y + 8, x + 17, y + 12, 0xFF4A5A3A);
        g.fill(x + 6, y + 5, x + 14, y + 8, 0xFF5A6A4A);
        g.fill(x + 12, y + 5, x + 17, y + 6, 0xFF3A4A2A);
        g.fill(x + 4, y + 12, x + 7, y + 14, 0xFF202020);
        g.fill(x + 13, y + 12, x + 16, y + 14, 0xFF202020);
    }

    private static void iconUranium(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 4, x + 16, y + 13, 0xFF5A6A3A);
        g.fill(x + 5, y + 5, x + 15, y + 7, 0xFF8AE040);
        g.fill(x + 7, y + 8, x + 9, y + 10, 0xFFC0FF60);
        g.fill(x + 11, y + 9, x + 13, y + 11, 0xFFC0FF60);
    }

    private static void iconMill(GuiGraphics g, int x, int y, long now) {
        int cx = x + 10, cy = y + 8;
        drawCirclePx(g, cx, cy, 6, 0xFF808890);
        g.fill(cx - 5, cy - 1, cx + 6, cy + 1, 0xFFB0B8C0);
        g.fill(cx - 1, cy - 5, cx + 1, cy + 6, 0xFFB0B8C0);
        g.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF505860);
    }

    private static void iconCentrifuge(GuiGraphics g, int x, int y, long now) {
        for (int i = 0; i < 3; i++) {
            int px = x + 4 + i * 5;
            g.fill(px, y + 3, px + 3, y + 14, 0xFF506070);
            g.fill(px + 1, y + 5, px + 2, y + 12, 0xFF80C0E0);
            g.fill(px, y + 14, px + 3, y + 15, 0xFF303840);
        }
    }

    private static void iconReactor(GuiGraphics g, int x, int y, long now) {
        int cx = x + 10, cy = y + 8;
        g.fill(cx - 5, cy - 5, cx + 6, cy + 6, 0xFF405060);
        g.fill(cx - 3, cy - 3, cx + 4, cy + 4, 0xFF80E080);
        if ((now / 400) % 2 == 0) g.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFFC0FFC0);
        g.fill(cx - 1, cy - 7, cx + 2, cy - 5, 0xFF9098A0);
    }

    private static void iconFoundry(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 5, x + 16, y + 13, 0xFF4A4A52);
        g.fill(x + 5, y + 4, x + 15, y + 5, 0xFF6A6A72);
        g.fill(x + 6, y + 7, x + 14, y + 11, 0xFFFFA020);
        if ((now / 350) % 2 == 0) g.fill(x + 8, y + 8, x + 12, y + 10, 0xFFFFE060);
    }

    private static void iconWarhead(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 9, y + 2, x + 11, y + 5, 0xFFFF3030);
        g.fill(x + 7, y + 5, x + 13, y + 10, 0xFFC0C8D0);
        g.fill(x + 6, y + 10, x + 14, y + 12, 0xFF808890);
        g.fill(x + 8, y + 12, x + 12, y + 14, 0xFFFFA030);
    }

    private static void iconCore(GuiGraphics g, int x, int y, long now) {
        int cx = x + 10, cy = y + 8;
        g.fill(cx - 4, cy - 4, cx + 5, cy + 5, 0xFF505860);
        g.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF80E0FF);
        if ((now / 300) % 2 == 0) g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFC0);
    }

    private static void iconSilo(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 10, x + 16, y + 14, 0xFF3A4048);
        g.fill(x + 6, y + 6, x + 14, y + 10, 0xFF505860);
        g.fill(x + 9, y + 2, x + 11, y + 9, 0xFFC0C8D0);
        g.fill(x + 9, y + 2, x + 11, y + 4, 0xFFFF3030);
        g.fill(x + 8, y + 9, x + 12, y + 10, 0xFFFFA030);
    }

    private static void iconConsole(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 3, y + 4, x + 17, y + 12, 0xFF303840);
        g.fill(x + 5, y + 6, x + 15, y + 10, 0xFF102020);
        if ((now / 500) % 2 == 0) g.fill(x + 6, y + 7, x + 9, y + 9, 0xFF40E070);
        g.fill(x + 12, y + 6, x + 14, y + 7, 0xFFFF3030);
        g.fill(x + 4, y + 12, x + 16, y + 14, 0xFF505860);
    }

    private static void iconShield(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 5, y + 3, x + 15, y + 9, 0xFF406A9A);
        g.fill(x + 7, y + 9, x + 13, y + 12, 0xFF30507A);
        g.fill(x + 9, y + 12, x + 11, y + 14, 0xFF203A5A);
        g.fill(x + 9, y + 5, x + 11, y + 10, 0xFFC0E0FF);
    }

    private static void iconHazmat(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 5, y + 4, x + 15, y + 12, 0xFFE0C020);
        g.fill(x + 7, y + 2, x + 13, y + 4, 0xFFC0A010);
        g.fill(x + 7, y + 6, x + 9, y + 8, 0xFF202020);
        g.fill(x + 11, y + 6, x + 13, y + 8, 0xFF202020);
        g.fill(x + 8, y + 10, x + 12, y + 12, 0xFF404040);
    }

    private static void iconVault(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 3, x + 16, y + 14, 0xFF505860);
        g.fill(x + 6, y + 5, x + 14, y + 12, 0xFF6A7480);
        int cx = x + 10, cy = y + 8;
        g.fill(cx - 2, cy, cx + 3, cy + 1, 0xFF303840);
        g.fill(cx, cy - 2, cx + 1, cy + 3, 0xFF303840);
        g.fill(x + 13, y + 8, x + 15, y + 9, 0xFFFF3030);
    }

    private static void iconHq(GuiGraphics g, int x, int y, long now) {
        g.fill(x + 4, y + 6, x + 16, y + 14, 0xFF404A54);
        g.fill(x + 5, y + 4, x + 15, y + 6, 0xFF5A6670);
        g.fill(x + 9, y + 1, x + 11, y + 4, 0xFF808890);
        if ((now / 450) % 2 == 0) g.fill(x + 9, y + 1, x + 11, y + 2, 0xFFFF4040);
        g.fill(x + 7, y + 9, x + 9, y + 11, 0xFFFFD040);
        g.fill(x + 11, y + 9, x + 13, y + 11, 0xFFFFD040);
    }

    private static void iconDefault(GuiGraphics g, int x, int y, int rgb, long now) {
        g.fill(x + 5, y + 4, x + 15, y + 14, 0xFF202830);
        g.fill(x + 5, y + 4, x + 15, y + 5, rgb | 0xFF000000);
        g.fill(x + 5, y + 4, x + 6, y + 14, rgb | 0xFF000000);
    }
}
