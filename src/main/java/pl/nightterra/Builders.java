package pl.nightterra;

import org.bukkit.Axis;
import org.bukkit.Material;

import static org.bukkit.Material.*;
import static org.bukkit.block.BlockFace.*;

/** The 20 structures. Coordinates are relative to the anchor; y=0 is the first air layer above ground. */
final class Builders {
    private Builders() {}

    // 1. Ruiny fortu strażniczego (góry)
    static void fort(B b) {
        b.clear(-10, 0, -10, 10, 14, 10);
        b.found(-10, -10, 10, 10, COBBLESTONE);
        b.ruin(-8, -8, 8, 8, 2, 6);
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sz = -1; sz <= 1; sz += 2) b.ruin(sx * 8 - 1, sz * 8 - 1, sx * 8 + 1, sz * 8 + 1, 6, 10);
        b.ruin(-3, -3, 3, 3, 3, 6);
        b.box(-2, -1, -2, 2, -1, 2, STONE_BRICKS);
        b.clear(0, 0, 3, 0, 3, 3);
        b.chest(0, 0, 0, SOUTH); b.chest(-5, 0, 5, NORTH); b.barrel(5, 0, -5);
        for (int i = 0; i < 6; i++) b.set(b.rnd.nextInt(5) - 2, 2, b.rnd.nextInt(5) - 2, COBWEB);
    }

    // 2. Schronisko górskie
    static void hut(B b) {
        b.clear(-6, 0, -5, 6, 9, 5);
        b.found(-5, -4, 5, 4, COBBLESTONE);
        b.box(-4, -1, -3, 4, -1, 3, SPRUCE_PLANKS);
        b.walls(-4, 0, -3, 4, 2, 3, SPRUCE_PLANKS);
        for (int x : new int[]{-4, 4}) for (int z : new int[]{-3, 3}) b.box(x, 0, z, x, 2, z, SPRUCE_LOG);
        b.clear(0, 0, 3, 0, 1, 3);
        b.set(-4, 1, 0, GLASS_PANE); b.set(4, 1, 0, GLASS_PANE);
        b.gable(-4, 4, 0, 3, 3, SPRUCE_STAIRS, SPRUCE_PLANKS);
        b.chest(3, 0, -2, WEST); b.barrel(3, 0, 2);
        b.set(-3, 0, -2, FURNACE); b.set(-3, 0, 2, CRAFTING_TABLE);
        b.set(0, 0, 0, OAK_FENCE); b.lantern(0, 1, 0, false);
    }

    // 3. Krasnoludzka brama
    static void dwarf(B b) {
        b.clear(-9, 0, -7, 9, 12, 10);
        b.found(-8, -1, 8, 9, DEEPSLATE_BRICKS);
        b.box(-7, -1, 0, 7, 9, 8, DEEPSLATE_BRICKS);
        b.clear(-2, 0, 0, 2, 4, 2); b.clear(-1, 5, 0, 1, 5, 2);
        b.box(-5, 0, -1, -4, 8, -1, POLISHED_DEEPSLATE); b.box(4, 0, -1, 5, 8, -1, POLISHED_DEEPSLATE);
        b.clear(-5, 0, 3, 5, 5, 7);
        b.chest(-4, 0, 7, NORTH); b.chest(4, 0, 7, NORTH);
        b.set(0, 0, 7, BLAST_FURNACE); b.set(2, 0, 7, ANVIL); b.barrel(-2, 0, 7);
        b.lantern(-4, 0, 4, false); b.lantern(4, 0, 4, false);
    }

    // 4. Lodowa świątynia
    static void ice(B b) {
        b.clear(-6, 0, -6, 6, 11, 6);
        b.found(-6, -6, 6, 6, PACKED_ICE);
        b.box(-5, -1, -5, 5, 3, 5, PACKED_ICE);
        b.box(-3, 4, -3, 3, 6, 3, BLUE_ICE);
        b.box(-1, 7, -1, 1, 9, 1, BLUE_ICE);
        b.set(0, 10, 0, SEA_LANTERN);
        b.clear(-3, 0, -3, 3, 2, 3); b.clear(-1, 0, 4, 1, 2, 5);
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) b.set(sx * 3, 0, sz * 3, SEA_LANTERN);
        b.chest(0, 0, -2, SOUTH); b.chest(-2, 0, 0, EAST);
    }

    // 5. Chata drwala
    static void lumber(B b) {
        b.clear(-7, 0, -6, 7, 9, 6);
        b.found(-5, -4, 5, 4, COBBLESTONE);
        b.box(-4, -1, -3, 4, -1, 3, SPRUCE_PLANKS);
        b.walls(-4, 0, -3, 4, 2, 3, SPRUCE_PLANKS);
        for (int x : new int[]{-4, 4}) for (int z : new int[]{-3, 3}) b.box(x, 0, z, x, 2, z, SPRUCE_LOG);
        b.clear(0, 0, 3, 0, 1, 3);
        b.set(-4, 1, -1, GLASS_PANE); b.set(4, 1, 1, GLASS_PANE); b.set(-1, 1, -3, GLASS_PANE);
        b.gable(-4, 4, 0, 3, 3, SPRUCE_STAIRS, SPRUCE_PLANKS);
        b.set(-3, 0, -2, CRAFTING_TABLE); b.set(-3, 0, -1, FURNACE);
        b.chest(3, 0, -2, WEST); b.barrel(3, 0, 2);
        b.set(0, 0, 0, OAK_FENCE); b.lantern(0, 1, 0, false);
        for (int z = -2; z <= 2; z++) {
            b.log(6, 0, z, SPRUCE_LOG, Axis.Z);
            if (Math.abs(z) <= 1) b.log(6, 1, z, SPRUCE_LOG, Axis.Z);
        }
        b.set(5, 0, 4, STRIPPED_SPRUCE_LOG);
    }

    // 6. Obóz łowców
    private static void tent(B b, int cx, int cz, Material wool) {
        for (int h = 0; h < 3; h++) {
            int w = 2 - h;
            b.box(cx - w, h, cz, cx - w, h, cz + 4, wool);
            if (w > 0) b.box(cx + w, h, cz, cx + w, h, cz + 4, wool);
        }
    }

    static void hunters(B b) {
        b.clear(-9, 0, -9, 9, 6, 9);
        b.found(-8, -8, 8, 8, DIRT);
        b.campfire(0, 0, 0, true);
        b.stairs(2, 0, 0, SPRUCE_STAIRS, WEST, false); b.stairs(-2, 0, 0, SPRUCE_STAIRS, EAST, false);
        b.stairs(0, 0, 2, SPRUCE_STAIRS, NORTH, false); b.stairs(0, 0, -2, SPRUCE_STAIRS, SOUTH, false);
        tent(b, -7, -6, BROWN_WOOL); tent(b, 3, 3, WHITE_WOOL);
        b.chest(-7, 0, -3, SOUTH); b.chest(3, 0, 6, NORTH);
        b.barrel(5, 0, -4);
        b.set(6, 0, -4, HAY_BLOCK); b.set(6, 1, -4, HAY_BLOCK); b.set(7, 0, -4, HAY_BLOCK);
        b.box(-5, 0, 5, -5, 1, 5, OAK_FENCE); b.box(-1, 0, 5, -1, 1, 5, OAK_FENCE);
        b.box(-4, 1, 5, -2, 1, 5, OAK_FENCE);
    }

    // 7. Domek zielarki
    static void herb(B b) {
        b.clear(-8, 0, -7, 8, 8, 7);
        b.found(-6, -5, 6, 5, COBBLESTONE);
        b.box(-3, -1, -2, 3, -1, 2, OAK_PLANKS);
        b.walls(-3, 0, -2, 3, 2, 2, BIRCH_PLANKS);
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-2, 2}) b.box(x, 0, z, x, 2, z, OAK_LOG);
        b.clear(0, 0, 2, 0, 1, 2);
        b.set(-3, 1, 0, GLASS_PANE); b.set(3, 1, 0, GLASS_PANE); b.set(-1, 1, -2, GLASS_PANE); b.set(1, 1, -2, GLASS_PANE);
        b.gable(-3, 3, 0, 2, 3, OAK_STAIRS, BIRCH_PLANKS);
        b.chest(2, 0, -1, WEST); b.set(-2, 0, -1, CAULDRON); b.set(-2, 0, 1, BREWING_STAND);
        b.set(-2, 0, 0, BOOKSHELF); b.set(2, 0, 1, POTTED_RED_MUSHROOM);
        Material[] fl = {POPPY, DANDELION, CORNFLOWER, AZURE_BLUET, OXEYE_DAISY, ALLIUM};
        for (int x = -6; x <= 6; x++)
            for (int z = 3; z <= 6; z++) if (b.rnd.nextInt(10) < 7) b.set(x, 0, z, fl[b.rnd.nextInt(fl.length)]);
        b.set(5, 0, -3, COMPOSTER); b.barrel(-5, 0, -3);
    }

    // 8. Wielkie drzewo
    static void bigtree(B b) {
        b.clear(-12, 0, -12, 12, 34, 12);
        b.leaves(0, 24, 0, 8.5, OAK_LEAVES);
        for (int[] c : new int[][]{{6, 19, 3}, {-6, 19, -3}, {4, 20, -6}, {-5, 18, 5}, {0, 28, 0}})
            b.leaves(c[0], c[1], c[2], 5.5, OAK_LEAVES);
        b.box(-4, 12, -4, 4, 12, 4, OAK_PLANKS);
        b.box(-1, 0, -1, 1, 25, 1, OAK_LOG);
        for (int[] d : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) b.box(d[0], 0, d[1], d[0], 1, d[1], OAK_LOG);
        for (int i = 2; i <= 6; i++) {
            b.log(i, 15, 0, OAK_LOG, Axis.X); b.log(-i, 15, 0, OAK_LOG, Axis.X);
            b.log(0, 15, i, OAK_LOG, Axis.Z); b.log(0, 15, -i, OAK_LOG, Axis.Z);
        }
        b.leaves(7, 16, 0, 3, OAK_LEAVES); b.leaves(-7, 16, 0, 3, OAK_LEAVES);
        b.leaves(0, 16, 7, 3, OAK_LEAVES); b.leaves(0, 16, -7, 3, OAK_LEAVES);
        for (int y = 0; y <= 13; y++) b.ladder(1, y, 2, SOUTH);
        for (int i = -4; i <= 4; i++) {
            b.set(i, 13, -4, OAK_FENCE); b.set(i, 13, 4, OAK_FENCE);
            b.set(-4, 13, i, OAK_FENCE); b.set(4, 13, i, OAK_FENCE);
        }
        b.chest(3, 13, -3, SOUTH); b.chest(-3, 13, 3, NORTH); b.lantern(3, 13, 3, false);
    }

    // 9. Wiatrak z farmą
    static void windmill(B b) {
        b.clear(-12, 0, -12, 12, 16, 12);
        b.found(-4, -4, 4, 4, COBBLESTONE);
        b.cyl(0, 0, 3, -1, -1, OAK_PLANKS, false);
        b.cyl(0, 0, 3, 0, 2, STONE_BRICKS, true);
        b.cyl(0, 0, 3, 3, 7, OAK_PLANKS, true);
        b.cyl(0, 0, 3, 8, 8, SPRUCE_PLANKS, false); b.cyl(0, 0, 2, 9, 9, SPRUCE_PLANKS, false);
        b.cyl(0, 0, 1, 10, 10, SPRUCE_PLANKS, false); b.set(0, 11, 0, SPRUCE_PLANKS);
        b.clear(0, 0, 3, 0, 1, 3);
        b.set(0, 6, -4, OAK_LOG);
        for (int i = 1; i <= 5; i++) {
            b.set(i, 6, -4, OAK_FENCE); b.set(-i, 6, -4, OAK_FENCE);
            b.set(0, 6 + i, -4, OAK_FENCE); b.set(0, 6 - i, -4, OAK_FENCE);
        }
        for (int i = 2; i <= 5; i++) {
            b.set(i, 7, -4, WHITE_WOOL); b.set(-i, 5, -4, WHITE_WOOL);
            b.set(1, 6 + i, -4, WHITE_WOOL); b.set(-1, 6 - i, -4, WHITE_WOOL);
        }
        b.chest(0, 0, 0, SOUTH); b.barrel(-1, 0, -1); b.barrel(1, 0, -1); b.set(-1, 0, 1, HAY_BLOCK);
        int[] px = {-10, -3, 4};
        Material[] cr = {WHEAT, CARROTS, POTATOES};
        for (int k = 0; k < 3; k++)
            for (int x = px[k]; x <= px[k] + 5; x++) {
                b.farmland(x, -1, 6); b.farmland(x, -1, 8); b.set(x, -1, 7, WATER);
                b.crop(x, 0, 6, cr[k]); b.crop(x, 0, 8, cr[k]);
            }
    }

    // 10. Ruiny zamku
    static void castle(B b) {
        b.clear(-14, 0, -14, 14, 18, 14);
        b.found(-12, -12, 12, 12, COBBLESTONE);
        b.ruin(-10, -10, 10, 10, 3, 7);
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) b.ruinCyl(sx * 10, sz * 10, 3, 7, 14);
        b.box(-3, -1, -3, 3, -1, 3, STONE_BRICKS);
        b.ruin(-4, -4, 4, 4, 8, 14);
        b.clear(-1, 0, -10, 1, 3, -10); b.clear(-1, 0, -4, 1, 2, -4);
        b.chest(0, 0, 0, SOUTH); b.chest(2, 0, 2, NORTH); b.barrel(-2, 0, 2); b.set(-2, 0, -2, ANVIL);
        for (int i = 0; i < 8; i++) b.set(b.rnd.nextInt(7) - 3, 1 + b.rnd.nextInt(2), b.rnd.nextInt(7) - 3, COBWEB);
    }

    // 11. Młyn wodny
    static void watermill(B b) {
        b.clear(-8, 0, -8, 8, 9, 8);
        b.found(-6, -4, 2, 4, COBBLESTONE);
        b.box(-5, -1, -3, 1, -1, 3, OAK_PLANKS);
        b.walls(-5, 0, -3, 1, 2, 3, OAK_PLANKS);
        for (int x : new int[]{-5, 1}) for (int z : new int[]{-3, 3}) b.box(x, 0, z, x, 2, z, OAK_LOG);
        b.clear(-2, 0, -3, -2, 1, -3);
        b.set(-5, 1, 0, GLASS_PANE); b.set(-2, 1, 3, GLASS_PANE);
        b.gable(-5, 1, 0, 3, 3, OAK_STAIRS, OAK_PLANKS);
        b.chest(-4, 0, -2, EAST); b.barrel(-4, 0, 2); b.barrel(-3, 0, 2);
        b.set(0, 0, 2, HAY_BLOCK); b.set(0, 0, -2, CRAFTING_TABLE);
        b.log(2, 3, 0, OAK_LOG, Axis.X);
        for (int dy = -3; dy <= 3; dy++)
            for (int dz = -3; dz <= 3; dz++) {
                double d = Math.sqrt(dy * dy + dz * dz);
                if (d >= 2.3 && d <= 3.4) b.set(3, 3 + dy, dz, SPRUCE_PLANKS);
                else if ((dy == 0 || dz == 0) && d > 0 && d < 2.3) b.set(3, 3 + dy, dz, OAK_FENCE);
            }
        b.set(3, 3, 0, OAK_LOG);
        for (int x = 2; x <= 4; x++) for (int z = -2; z <= 2; z++) b.set(x, -1, z, WATER);
    }

    // 12. Kamienny most z wieżami (zawsze wzdłuż osi X, bez obrotu)
    static void bridge(B b) {
        b.clear(-14, 1, -3, 14, 10, 3);
        b.box(-13, 0, -1, 13, 0, 1, STONE_BRICKS);
        for (int x = -10; x <= 10; x++) { b.set(x, 1, -1, STONE_BRICK_WALL); b.set(x, 1, 1, STONE_BRICK_WALL); }
        for (int x : new int[]{-6, 0, 6}) { b.lantern(x, 2, -1, false); b.lantern(x, 2, 1, false); }
        for (int x : new int[]{-12, -6, 0, 6, 12}) b.found(x, -1, x, 1, STONE_BRICKS);
        b.found(-13, -1, -9, 1, STONE_BRICKS); b.found(9, -1, 13, 1, STONE_BRICKS);
        for (int s = -1; s <= 1; s += 2) {
            int cx = s * 12;
            b.box(cx - 1, 1, -2, cx + 1, 6, 2, STONE_BRICKS);
            b.clear(cx - 1, 1, -1, cx + 1, 3, 1);
            for (int x = cx - 1; x <= cx + 1; x++)
                for (int z = -2; z <= 2; z++) if ((x + z) % 2 == 0) b.set(x, 7, z, STONE_BRICKS);
            b.set(cx, 4, -2, IRON_BARS); b.set(cx, 4, 2, IRON_BARS);
        }
        b.chest(12, 1, 1, WEST);
    }

    // 13. Karawanseraj z oazą
    static void caravan(B b) {
        b.clear(-11, 0, -11, 11, 9, 11);
        b.found(-10, -10, 10, 10, SANDSTONE);
        b.box(-10, -1, -10, 10, -1, 10, SMOOTH_SANDSTONE);
        b.walls(-10, 0, -10, 10, 3, 10, SANDSTONE);
        for (int x = -10; x <= 10; x += 2) {
            b.set(x, 4, -10, CUT_SANDSTONE); b.set(x, 4, 10, CUT_SANDSTONE);
            b.set(-10, 4, x, CUT_SANDSTONE); b.set(10, 4, x, CUT_SANDSTONE);
        }
        b.clear(-1, 0, 10, 1, 2, 10); b.set(0, 3, 10, CHISELED_SANDSTONE);
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sz = -1; sz <= 1; sz += 2) {
                int cx = sx * 7, cz = sz * 7;
                b.shell(cx - 2, -1, cz - 2, cx + 2, 4, cz + 2, SANDSTONE);
                b.clear(cx - sx * 2, 0, cz, cx - sx * 2, 1, cz);
                if (sx == sz) b.chest(cx + sx, 0, cz + sz, sz > 0 ? NORTH : SOUTH);
                else b.barrel(cx + sx, 0, cz + sz);
                b.set(cx, 0, cz, HAY_BLOCK);
            }
        b.box(-1, -1, -1, 1, 0, 1, SANDSTONE);
        b.set(0, 0, 0, WATER); b.set(0, -1, 0, WATER);
        b.set(4, 0, 0, HAY_BLOCK); b.set(-4, 0, 1, HAY_BLOCK); b.barrel(0, 0, -5);
    }

    // 14. Zasypana świątynia
    static void temple(B b) {
        b.clear(-7, 0, -7, 7, 8, 7);
        for (int t = 0; t < 5; t++) b.box(-6 + t, t, -6 + t, 6 - t, t, 6 - t, t % 2 == 0 ? SANDSTONE : CUT_SANDSTONE);
        b.set(0, 5, 0, CHISELED_SANDSTONE);
        b.box(-4, -9, -4, 4, -1, 4, CUT_SANDSTONE);
        b.clear(-3, -8, -3, 3, -2, 3);
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) b.box(sx * 3, -8, sz * 3, sx * 3, -2, sz * 3, CHISELED_SANDSTONE);
        b.clear(0, 0, -6, 0, 1, -4);
        b.clear(0, -8, -4, 0, -1, -4);
        for (int y = -8; y <= -1; y++) b.ladder(0, y, -4, SOUTH);
        b.chest(0, -8, 3, NORTH); b.chest(-2, -8, 3, NORTH);
        b.lantern(0, -8, 0, false);
    }

    // 15. Obóz nomadów
    private static void yurt(B b, int cx, int cz, Material w) {
        b.cyl(cx, cz, 3, 0, 2, w, true);
        b.cyl(cx, cz, 3, 3, 3, w, false); b.cyl(cx, cz, 2, 4, 4, w, false); b.cyl(cx, cz, 1, 5, 5, w, false);
        b.clear(cx, 0, cz + 3, cx, 1, cz + 3);
    }

    static void nomad(B b) {
        b.clear(-11, 0, -11, 11, 8, 11);
        yurt(b, -6, -5, RED_WOOL); yurt(b, 6, -4, WHITE_WOOL); yurt(b, 0, 6, ORANGE_WOOL);
        b.chest(-6, 0, -5, SOUTH); b.chest(6, 0, -4, SOUTH); b.barrel(0, 0, 6);
        b.campfire(0, 0, -2, true); b.set(2, 0, -2, HAY_BLOCK); b.set(-2, 0, -2, HAY_BLOCK);
    }

    // 16. Latarnia morska
    static void lighthouse(B b) {
        b.clear(-6, 0, -6, 6, 26, 6);
        b.found(-4, -4, 4, 4, STONE_BRICKS);
        b.cyl(0, 0, 5, -1, -1, STONE_BRICKS, false);
        for (int y = 0; y <= 17; y++) b.cyl(0, 0, 3, y, y, (y / 3) % 2 == 0 ? WHITE_CONCRETE : RED_CONCRETE, true);
        b.clear(0, 0, -3, 0, 1, -3);
        for (int y = 0; y <= 17; y++) b.ladder(0, y, 2, NORTH);
        b.cyl(0, 0, 5, 18, 18, STONE_BRICKS, false);
        b.ladder(0, 18, 2, NORTH);
        b.cyl(0, 0, 5, 19, 19, IRON_BARS, true);
        b.cyl(0, 0, 1, 19, 20, GLASS, true);
        b.set(0, 19, 0, SEA_LANTERN); b.set(0, 20, 0, SEA_LANTERN);
        b.cyl(0, 0, 2, 21, 21, RED_CONCRETE, false); b.cyl(0, 0, 1, 22, 22, RED_CONCRETE, false);
        b.set(0, 23, 0, RED_CONCRETE);
        b.chest(-1, 0, -1, SOUTH); b.barrel(1, 0, -1);
    }

    // 17. Chata wiedźmy
    static void witch(B b) {
        b.clear(-6, 0, -6, 6, 10, 6);
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) { b.found(x, z, x, z, SPRUCE_LOG); b.box(x, 0, z, x, 3, z, SPRUCE_LOG); }
        b.box(-4, 4, -4, 4, 4, 4, SPRUCE_PLANKS);
        b.walls(-3, 5, -3, 3, 7, 3, SPRUCE_PLANKS);
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) b.box(x, 5, z, x, 7, z, SPRUCE_LOG);
        b.clear(0, 5, 3, 0, 6, 3);
        b.set(-3, 6, 0, GLASS_PANE); b.set(3, 6, 0, GLASS_PANE); b.set(0, 6, -3, GLASS_PANE);
        b.gable(-3, 3, 0, 3, 8, SPRUCE_STAIRS, SPRUCE_PLANKS);
        b.set(-2, 5, -2, CAULDRON); b.set(2, 5, -2, BREWING_STAND); b.chest(2, 5, 2, WEST);
        b.set(-2, 5, 2, CRAFTING_TABLE); b.set(0, 5, -2, POTTED_RED_MUSHROOM); b.set(-2, 5, 0, BOOKSHELF);
        for (int y = 0; y <= 5; y++) b.ladder(3, y, 4, SOUTH);
    }

    // 18. Zatopiony statek
    static void ship(B b) {
        int[] hw = {1, 2, 3, 3}, xr = {6, 7, 8, 8};
        for (int y = 0; y < 4; y++)
            for (int x = -xr[y]; x <= xr[y]; x++)
                for (int z = -hw[y]; z <= hw[y]; z++)
                    if ((Math.abs(z) == hw[y] || Math.abs(x) == xr[y]) && b.rnd.nextInt(12) != 0)
                        b.set(x, y, z, y % 2 == 0 ? DARK_OAK_PLANKS : SPRUCE_PLANKS);
        b.box(-6, 0, -1, 6, 0, 1, DARK_OAK_PLANKS);
        for (int x = 2; x <= 7; x++) for (int z = -2; z <= 2; z++) b.set(x, 3, z, DARK_OAK_PLANKS);
        for (int y = 1; y <= 8; y++) b.set(-2, y, 0, DARK_OAK_LOG);
        for (int z = -2; z <= 2; z++) {
            b.set(-2, 6, z, DARK_OAK_FENCE);
            for (int y = 3; y <= 5; y++) if (b.rnd.nextInt(10) < 6) b.set(-3, y, z, WHITE_WOOL);
        }
        b.chest(4, 1, 0, WEST); b.chest(-4, 1, 1, EAST); b.barrel(5, 1, -1);
    }

    // 19. Jaskinia piratów
    static void pirate(B b) {
        b.clear(-9, 0, -9, 9, 10, 9);
        for (int dx = -8; dx <= 8; dx++)
            for (int dz = -8; dz <= 8; dz++) {
                if (dx * dx + dz * dz <= 27) b.set(dx, -1, dz, SAND);
                for (int dy = 0; dy <= 8; dy++) {
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (d <= 7.6 && d > 5.2) b.set(dx, dy, dz, b.pick(STONE, ANDESITE, COBBLESTONE, STONE, MOSSY_COBBLESTONE));
                }
            }
        b.clear(-1, 0, 5, 1, 2, 8);
        b.chest(0, 0, -4, SOUTH); b.chest(-2, 0, -4, SOUTH);
        b.set(1, 0, -4, GOLD_BLOCK); b.set(2, 0, -3, GOLD_BLOCK); b.set(-3, 0, -3, SKELETON_SKULL);
        b.barrel(3, 0, 0); b.barrel(3, 0, 1);
        b.lantern(-3, 0, 2, false); b.lantern(3, 0, -2, false);
        for (int i = 0; i < 6; i++) b.set(b.rnd.nextInt(7) - 3, 3 + b.rnd.nextInt(2), b.rnd.nextInt(7) - 3, COBWEB);
    }

    // 20. Wieża maga (na latającej wyspie)
    static void mage(B b) {
        b.clear(-6, 0, -6, 6, 32, 6);
        b.found(-5, -5, 5, 5, STONE_BRICKS);
        b.cyl(0, 0, 4, -1, -1, STONE_BRICKS, false);
        for (int y = 0; y <= 16; y++)
            b.cyl(0, 0, 3, y, y, y % 6 == 5 ? PURPUR_BLOCK : b.pick(STONE_BRICKS, STONE_BRICKS, MOSSY_STONE_BRICKS, CRACKED_STONE_BRICKS), true);
        for (int y : new int[]{3, 9, 14}) {
            b.set(3, y, 0, PURPLE_STAINED_GLASS_PANE); b.set(-3, y, 0, PURPLE_STAINED_GLASS_PANE);
            b.set(0, y, -3, PURPLE_STAINED_GLASS_PANE);
        }
        b.clear(0, 0, -3, 0, 1, -3);
        for (int y : new int[]{5, 11}) b.cyl(0, 0, 2, y, y, OAK_PLANKS, false);
        for (int y = 0; y <= 16; y++) b.ladder(0, y, 2, NORTH);
        b.set(0, 0, 0, ENCHANTING_TABLE);
        for (int y = 0; y <= 1; y++) { b.set(2, y, 0, BOOKSHELF); b.set(-2, y, 0, BOOKSHELF); }
        b.chest(-1, 6, -1, SOUTH); b.set(1, 6, -1, CAULDRON); b.set(1, 6, 1, BREWING_STAND);
        b.chest(-1, 12, -1, SOUTH); b.chest(1, 12, -1, SOUTH);
        b.set(-2, 12, 0, BOOKSHELF); b.set(2, 12, 0, BOOKSHELF); b.lantern(0, 12, 0, false);
        for (int i = 0; i <= 4; i++) b.cyl(0, 0, 4 - i, 17 + i, 17 + i, PURPUR_BLOCK, false);
        b.set(0, 22, 0, END_ROD);
    }
                }
