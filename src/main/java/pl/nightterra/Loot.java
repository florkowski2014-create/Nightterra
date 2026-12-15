package pl.nightterra;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.*;
import java.util.function.Function;

/** Loot tables for structure chests. Edit the pools/weights below to rebalance. */
final class Loot {
    record E(int w, Function<Random, ItemStack> f) {}
    record Table(int min, int max, List<E> pool, int total) {}

    private static final Map<String, Table> T = new HashMap<>();

    private static E it(int w, Material m, int lo, int hi) {
        return new E(w, r -> new ItemStack(m, lo + r.nextInt(hi - lo + 1)));
    }

    private static E gear(int w, Material m, Enchantment e, int lo, int hi) {
        return new E(w, r -> { ItemStack s = new ItemStack(m); s.addUnsafeEnchantment(e, lo + r.nextInt(hi - lo + 1)); return s; });
    }

    private static E book(int w, Enchantment e, int lo, int hi) {
        return new E(w, r -> {
            ItemStack s = new ItemStack(Material.ENCHANTED_BOOK);
            EnchantmentStorageMeta m = (EnchantmentStorageMeta) s.getItemMeta();
            m.addStoredEnchant(e, lo + r.nextInt(hi - lo + 1), true);
            s.setItemMeta(m);
            return s;
        });
    }

    private static final List<E> FOOD = List.of(it(10, Material.BREAD, 2, 5), it(6, Material.COOKED_BEEF, 2, 4),
            it(6, Material.COOKED_PORKCHOP, 2, 4), it(5, Material.APPLE, 2, 5), it(5, Material.CARROT, 3, 6),
            it(4, Material.BAKED_POTATO, 2, 5), it(4, Material.COOKED_CHICKEN, 2, 4));
    private static final List<E> TOOLS = List.of(it(8, Material.TORCH, 6, 16), it(7, Material.COAL, 3, 8),
            it(6, Material.IRON_INGOT, 2, 6), it(4, Material.IRON_PICKAXE, 1, 1), it(3, Material.IRON_AXE, 1, 1),
            it(3, Material.IRON_SHOVEL, 1, 1), it(5, Material.ARROW, 8, 20));
    private static final List<E> ARMS = List.of(it(5, Material.BOW, 1, 1), gear(2, Material.BOW, Enchantment.POWER, 1, 3),
            it(4, Material.IRON_SWORD, 1, 1), gear(3, Material.IRON_SWORD, Enchantment.SHARPNESS, 1, 2),
            it(4, Material.SHIELD, 1, 1), it(4, Material.IRON_HELMET, 1, 1), it(3, Material.IRON_CHESTPLATE, 1, 1),
            it(3, Material.IRON_LEGGINGS, 1, 1), it(4, Material.IRON_BOOTS, 1, 1), it(4, Material.CHAINMAIL_CHESTPLATE, 1, 1),
            it(8, Material.ARROW, 12, 32));
    private static final List<E> RICH = List.of(it(6, Material.GOLD_INGOT, 2, 6), it(4, Material.EMERALD, 1, 4),
            it(2, Material.DIAMOND, 1, 2), it(1, Material.GOLDEN_APPLE, 1, 1), it(3, Material.EXPERIENCE_BOTTLE, 2, 6),
            book(2, Enchantment.SHARPNESS, 2, 4), book(2, Enchantment.PROTECTION, 2, 3), book(2, Enchantment.UNBREAKING, 2, 3),
            book(1, Enchantment.MENDING, 1, 1), it(2, Material.NAME_TAG, 1, 1), it(2, Material.SADDLE, 1, 1));
    private static final List<E> MAGE = List.of(it(10, Material.LAPIS_LAZULI, 4, 12), it(5, Material.ENDER_PEARL, 1, 3),
            it(6, Material.EXPERIENCE_BOTTLE, 3, 8), it(8, Material.BOOK, 1, 4), it(3, Material.AMETHYST_SHARD, 2, 8),
            book(3, Enchantment.POWER, 2, 4), book(3, Enchantment.PROTECTION, 2, 3), book(2, Enchantment.UNBREAKING, 2, 3),
            book(2, Enchantment.FORTUNE, 1, 3), book(1, Enchantment.MENDING, 1, 1), it(2, Material.GOLDEN_APPLE, 1, 1),
            it(1, Material.ENCHANTED_GOLDEN_APPLE, 1, 1), it(3, Material.DIAMOND, 1, 2));
    private static final List<E> HERB = List.of(it(8, Material.SWEET_BERRIES, 3, 8), it(6, Material.GLOW_BERRIES, 2, 6),
            it(6, Material.BROWN_MUSHROOM, 2, 6), it(6, Material.RED_MUSHROOM, 2, 6), it(5, Material.HONEY_BOTTLE, 1, 3),
            it(6, Material.GLASS_BOTTLE, 2, 6), it(4, Material.GOLDEN_CARROT, 1, 4), it(4, Material.SPIDER_EYE, 1, 3),
            it(5, Material.BONE_MEAL, 3, 10), it(5, Material.WHEAT_SEEDS, 4, 12), it(3, Material.NETHER_WART, 2, 6));
    private static final List<E> SAND = List.of(it(8, Material.BONE, 2, 6), it(8, Material.ROTTEN_FLESH, 2, 6),
            it(6, Material.GOLD_INGOT, 2, 6), it(4, Material.EMERALD, 1, 3), it(3, Material.GUNPOWDER, 2, 5),
            it(2, Material.IRON_HORSE_ARMOR, 1, 1), it(2, Material.SADDLE, 1, 1), it(2, Material.DIAMOND, 1, 2),
            it(1, Material.GOLDEN_APPLE, 1, 1));
    private static final List<E> SEA = List.of(it(8, Material.COOKED_COD, 2, 5), it(6, Material.COOKED_SALMON, 2, 4),
            it(5, Material.KELP, 3, 8), it(3, Material.NAUTILUS_SHELL, 1, 2), it(6, Material.GOLD_INGOT, 1, 5),
            it(4, Material.EMERALD, 1, 3), it(4, Material.COMPASS, 1, 1), it(3, Material.CLOCK, 1, 1),
            it(2, Material.DIAMOND, 1, 2), it(1, Material.HEART_OF_THE_SEA, 1, 1), it(2, Material.NAME_TAG, 1, 1),
            book(2, Enchantment.RESPIRATION, 1, 3), book(2, Enchantment.DEPTH_STRIDER, 1, 3), book(2, Enchantment.LUCK_OF_THE_SEA, 1, 3));
    private static final List<E> MINE = List.of(it(10, Material.COAL, 4, 12), it(8, Material.RAW_IRON, 2, 6),
            it(6, Material.RAW_COPPER, 3, 8), it(5, Material.IRON_INGOT, 2, 5), it(4, Material.REDSTONE, 3, 9),
            it(3, Material.GOLD_INGOT, 1, 4), it(2, Material.DIAMOND, 1, 2), it(3, Material.LAPIS_LAZULI, 2, 6),
            it(4, Material.IRON_PICKAXE, 1, 1), gear(2, Material.IRON_PICKAXE, Enchantment.EFFICIENCY, 1, 3),
            it(5, Material.TORCH, 8, 20));
    private static final List<E> FARM = List.of(it(10, Material.WHEAT, 4, 12), it(8, Material.BREAD, 3, 6),
            it(6, Material.HAY_BLOCK, 1, 3), it(5, Material.CARROT, 4, 9), it(5, Material.POTATO, 4, 9),
            it(3, Material.BONE_MEAL, 4, 10), it(3, Material.IRON_HOE, 1, 1));

    /** Scale a pool's weights (factor < 1 makes it rarer relative to other pools). */
    private static List<E> sc(List<E> p, double f) {
        List<E> o = new ArrayList<>();
        for (E e : p) o.add(new E(Math.max(1, (int) Math.round(e.w() * f)), e.f()));
        return o;
    }

    @SafeVarargs
    private static void table(String key, int min, int max, List<E>... pools) {
        List<E> all = new ArrayList<>();
        int total = 0;
        for (List<E> p : pools) for (E e : p) { all.add(e); total += e.w(); }
        T.put(key, new Table(min, max, all, total));
    }

    static {
        table("ruiny_fortu", 5, 8, ARMS, sc(TOOLS, 0.7), sc(FOOD, 0.6), sc(RICH, 0.5));
        table("schronisko_gorskie", 3, 5, FOOD, TOOLS, sc(ARMS, 0.3), sc(RICH, 0.2));
        table("krasnoludzka_brama", 5, 8, MINE, sc(ARMS, 0.5), sc(RICH, 0.7));
        table("lodowa_swiatynia", 5, 8, sc(RICH, 1.2), sc(MAGE, 0.5), sc(FOOD, 0.3));
        table("chata_drwala", 3, 5, FOOD, TOOLS, sc(ARMS, 0.2));
        table("oboz_lowcow", 3, 6, FOOD, sc(ARMS, 0.6), sc(TOOLS, 0.5));
        table("domek_zielarki", 3, 6, HERB, sc(FOOD, 0.4), sc(RICH, 0.25));
        table("wielkie_drzewo", 4, 7, FOOD, sc(HERB, 0.5), sc(TOOLS, 0.5), sc(RICH, 0.5));
        table("wiatrak_farma", 4, 7, FARM, sc(FOOD, 0.5));
        table("ruiny_zamku", 6, 9, ARMS, sc(RICH, 0.8), sc(TOOLS, 0.5));
        table("mlyn_wodny", 3, 6, FARM, sc(TOOLS, 0.4));
        table("kamienny_most", 3, 5, TOOLS, sc(ARMS, 0.4), sc(FOOD, 0.5), sc(RICH, 0.3));
        table("karawanseraj", 4, 7, SAND, sc(FOOD, 0.6), sc(RICH, 0.4));
        table("zasypana_swiatynia", 6, 9, SAND, RICH);
        table("oboz_nomadow", 3, 6, FOOD, sc(SAND, 0.5), sc(ARMS, 0.3));
        table("latarnia_morska", 3, 6, sc(SEA, 0.8), sc(TOOLS, 0.5), sc(FOOD, 0.5));
        table("chata_wiedzmy", 4, 7, HERB, sc(MAGE, 0.5));
        table("zatopiony_statek", 5, 8, SEA, sc(ARMS, 0.5), sc(RICH, 0.6));
        table("jaskinia_piratow", 6, 9, sc(SEA, 0.6), sc(RICH, 1.4), sc(ARMS, 0.4));
        table("wieza_maga", 6, 9, MAGE, sc(RICH, 0.5));
        table("default", 3, 5, FOOD, TOOLS);
    }

    static void fill(Inventory inv, Random r, String key) {
        Table t = T.getOrDefault(key, T.get("default"));
        int rolls = t.min() + r.nextInt(t.max() - t.min() + 1);
        for (int i = 0; i < rolls; i++) {
            int p = r.nextInt(t.total());
            for (E e : t.pool()) {
                p -= e.w();
                if (p >= 0) continue;
                ItemStack st = e.f().apply(r);
                for (int tries = 0; tries < 8; tries++) {
                    int slot = r.nextInt(inv.getSize());
                    if (inv.getItem(slot) == null) { inv.setItem(slot, st); break; }
                }
                break;
            }
        }
    }
                                         }
