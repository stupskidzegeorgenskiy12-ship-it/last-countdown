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

    // Проверенные GunId, которые реально рисуются в текущей сборке TaCZ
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
        // Не пытаемся рендерить непроверенные GunId — иначе будет missing-текстура
        if (!VALID_TACZ_GUN_IDS.contains(gunId)) {
            return new ItemStack(fallback);
        }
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
        // Патроны TaCZ без компонентов рендерятся «битыми», используем ванильные иконки
        return new ItemStack(fallback);
    }

    public static ItemStack getTable(String keyword, Item fallback) {
        // Блоки-столы TaCZ могут не иметь модели/быть 2-блочными — используем безопасный ванильный значок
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

    public static ItemStack kilotonUraniumOre() {
        return kilotonItem("§aУрановая руда", Items.DEEPSLATE_EMERALD_ORE, "uranium_ore", "uranium");
    }

    public static ItemStack kilotonMill() {
        return kilotonItem("§aУрановая мельница", Items.IRON_BLOCK, "uranium_mill", "mill", "crusher");
    }

    public static ItemStack kilotonCentrifuge() {
        return kilotonItem("§aКаскад газовых центрифуг", Items.HOPPER, "centrifuge", "gas_centrifuge");
    }

    public static ItemStack kilotonBreeder() {
        return kilotonItem("§aРеактор-размножитель", Items.BLAST_FURNACE, "breeder", "breeder_reactor", "reactor");
    }

    public static ItemStack kilotonFoundry() {
        return kilotonItem("§aЛитейная сердечников", Items.CAULDRON, "core_foundry", "foundry", "casting");
    }

    public static ItemStack kilotonSolar() {
        return kilotonItem("§aСолнечная панель", Items.DAYLIGHT_DETECTOR, "solar_panel", "solar");
    }

    public static ItemStack kilotonCable() {
        return kilotonItem("§aКабель (до 1 000 000 FE/t)", Items.REDSTONE_BLOCK, "cable", "wire", "energy_cable");
    }

    public static ItemStack kilotonEnriched() {
        return kilotonItem("§aОбогащённый уран", Items.GLOWSTONE_DUST, "enriched_uranium", "enriched");
    }

    public static ItemStack kilotonPlutonium() {
        return kilotonItem("§aПлутоний", Items.NETHER_STAR, "plutonium");
    }

    public static ItemStack kilotonCore() {
        return kilotonItem("§aЯдро бомбы (Core)", Items.HEAVY_CORE, "core", "pit", "uranium_core", "plutonium_core");
    }

    public static ItemStack kilotonNuclearBomb() {
        return kilotonItem("§aЯдерная бомба", Items.TNT, "nuclear_bomb", "fission_bomb", "bomb");
    }

    public static ItemStack kilotonThermoBomb() {
        return kilotonItem("§aТермоядерная бомба", Items.END_CRYSTAL, "thermonuclear_bomb", "hydrogen_bomb", "thermo");
    }

    public static ItemStack kilotonTacticalMissile() {
        return kilotonItem("§aТактическая ракета (20 км)", Items.FIREWORK_ROCKET, "tactical_missile", "missile");
    }

    public static ItemStack kilotonIcbm() {
        return kilotonItem("§aМБР / Тяжёлая МБР (15 Мт)", Items.SPECTRAL_ARROW, "heavy_icbm", "icbm");
    }

    public static ItemStack kilotonLaunchPad() {
        return kilotonItem("§aПусковая платформа 3×3", Items.OBSIDIAN, "launch_pad", "launch_platform", "silo");
    }

    public static ItemStack kilotonConsole() {
        return kilotonItem("§aПульт управления пуском", Items.TARGET, "launch_console", "console");
    }

    public static ItemStack kilotonDesignator() {
        return kilotonItem("§aЛазерный целеуказатель", Items.SPYGLASS, "laser_designator", "designator", "laser");
    }

    public static ItemStack kilotonRadar() {
        return kilotonItem("§aРадар ПРО", Items.DAYLIGHT_DETECTOR, "radar");
    }

    public static ItemStack kilotonInterceptor() {
        return kilotonItem("§aБатарея перехватчиков", Items.DISPENSER, "interceptor", "sam", "patriot");
    }

    public static ItemStack kilotonHazmat() {
        return kilotonItem("§aКостюм химзащиты", Items.LEATHER_CHESTPLATE, "hazmat", "hazmat_suit");
    }

    public static ItemStack kilotonExosuit() {
        return kilotonItem("§aЭкзокостюм", Items.NETHERITE_CHESTPLATE, "exosuit");
    }

    public static ItemStack kilotonShower() {
        return kilotonItem("§aДезактивационный душ", Items.WATER_BUCKET, "shower", "decontamination");
    }

    public static ItemStack kilotonIodide() {
        return kilotonItem("§aЙодид калия", Items.SUGAR, "potassium_iodide", "iodide", "pill");
    }

    public static ItemStack kilotonGeiger() {
        return kilotonItem("§aСчётчик Гейгера", Items.COMPASS, "geiger", "dosimeter");
    }

    public static ItemStack kilotonVaultDoor() {
        return kilotonItem("§aВзрывозащитная дверь 3×3 / 5×5", Items.IRON_DOOR, "vault_door", "hermetic_door", "blast_door", "door");
    }

    public static ItemStack kilotonSurveyMeter() {
        return kilotonItem("§aИзмеритель убежища", Items.SPYGLASS, "shelter_survey", "survey_meter", "meter");
    }

    public static ItemStack kilotonCommandCenter() {
        return kilotonItem("§aШтаб фракции (Escalation)", Items.BEACON, "command_center", "hq", "escalation");
    }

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
}
