package pl.nightterra;

import org.bukkit.Axis;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.block.data.type.Lantern;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.generator.LimitedRegion;

import java.util.Random;

/** Block-building helper. Coordinates are relative to the anchor; y=0 is the first air layer above ground. */
final class B {
    private static final BlockFace[] H = {BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST};
    final LimitedRegion r;
    final int ox, oy, oz, rot;
    final Random rnd;
    final String loot;

    B(LimitedRegion r, int ox, int oy, int oz, Random rnd, boolean rotate, String loot) {
        this.r = r; this.ox = ox; this.oy = oy; this.oz = oz; this.rnd = rnd; this.loot = loot;
        this.rot = rotate ? rnd.nextInt(4) : 0;
    }

    int ax(int x, int z) { return ox + switch (rot) { case 0 -> x; case 1 -> -z; case 2 -> -x; default -> z; }; }
    int az(int x, int z) { return oz + switch (rot) { case 0 -> z; case 1 -> x; case 2 -> -z; default -> -x; }; }

    private BlockFace rotFace(BlockFace f) {
        for (int i = 0; i < 4; i++) if (H[i] == f) return H[(i + rot) & 3];
        return f;
    }

    Material get(int x, int y, int z) {
        int a = ax(x, z), c = az(x, z);
        return r.isInRegion(a, oy + y, c) ? r.getType(a, oy + y, c) : Material.AIR;
    }

    void set(int x, int y, int z, Material m) {
        int a = ax(x, z), c = az(x, z);
        if (r.isInRegion(a, oy + y, c)) r.setType(a, oy + y, c, m);
    }

    void set(int x, int y, int z, BlockData d) {
        if (rot != 0) {
            if (d instanceof Directional dd) dd.setFacing(rotFace(dd.getFacing()));
            if (d instanceof Orientable o && (rot & 1) == 1) {
                if (o.getAxis() == Axis.X) o.setAxis(Axis.Z);
                else if (o.getAxis() == Axis.Z) o.setAxis(Axis.X);
            }
        }
        int a = ax(x, z), c = az(x, z);
        if (r.isInRegion(a, oy + y, c)) r.setBlockData(a, oy + y, c, d);
    }

    Material pick(Material... ms) { return ms[rnd.nextInt(ms.length)]; }

    void box(int x1, int y1, int z1, int x2, int y2, int z2, Material m) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) set(x, y, z, m);
    }

    void clear(int x1, int y1, int z1, int x2, int y2, int z2) { box(x1, y1, z1, x2, y2, z2, Material.AIR); }

    void walls(int x1, int y1, int z1, int x2, int y2, int z2, Material m) {
        for (int x = x1; x <= x2; x++)
            for (int z = z1; z <= z2; z++)
                if (x == x1 || x == x2 || z == z1 || z == z2) for (int y = y1; y <= y2; y++) set(x, y, z, m);
    }

    void shell(int x1, int y1, int z1, int x2, int y2, int z2, Material m) {
        box(x1, y1, z1, x2, y2, z2, m);
        clear(x1 + 1, y1 + 1, z1 + 1, x2 - 1, y2 - 1, z2 - 1);
    }

    void cyl(int cx, int cz, int rad, int y1, int y2, Material m, boolean hollow) {
        for (int dx = -rad; dx <= rad; dx++)
            for (int dz = -rad; dz <= rad; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > rad + 0.4 || (hollow && d <= rad - 0.9)) continue;
                for (int y = y1; y <= y2; y++) set(cx + dx, y, cz + dz, m);
            }
    }

    /** Fills a ball (only air/leaves cells) with persistent leaves. */
    void leaves(int cx, int cy, int cz, double rad, Material m) {
        Leaves lv = (Leaves) m.createBlockData();
        lv.setPersistent(true);
        int ri = (int) Math.ceil(rad);
        for (int dx = -ri; dx <= ri; dx++)
            for (int dy = -ri; dy <= ri; dy++)
                for (int dz = -ri; dz <= ri; dz++)
                    if (dx * dx + dy * dy + dz * dz <= rad * rad) {
                        Material c = get(cx + dx, cy + dy, cz + dz);
                        if (c.isAir()) set(cx + dx, cy + dy, cz + dz, lv.clone());
                    }
    }

    /** Foundation: replace non-solid cells below y=-1 down to the ground. */
    void found(int x1, int z1, int x2, int z2, Material m) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                for (int y = -1; y >= -18; y--) {
                    if (get(x, y, z).isSolid()) break;
                    set(x, y, z, m);
                }
    }

    Material rubble() {
        int i = rnd.nextInt(10);
        return i < 5 ? Material.STONE_BRICKS : i < 7 ? Material.CRACKED_STONE_BRICKS : i < 9 ? Material.MOSSY_STONE_BRICKS : Material.COBBLESTONE;
    }

    /** Crumbled rectangular wall ring. */
    void ruin(int x1, int z1, int x2, int z2, int hMin, int hMax) {
        for (int x = x1; x <= x2; x++)
            for (int z = z1; z <= z2; z++)
                if (x == x1 || x == x2 || z == z1 || z == z2) {
                    int h = hMin + rnd.nextInt(hMax - hMin + 1);
                    for (int y = 0; y < h; y++) set(x, y, z, rubble());
                }
    }

    void ruinCyl(int cx, int cz, int rad, int hMin, int hMax) {
        for (int dx = -rad; dx <= rad; dx++)
            for (int dz = -rad; dz <= rad; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > rad + 0.4 || d <= rad - 0.9) continue;
                int h = hMin + rnd.nextInt(hMax - hMin + 1);
                for (int y = 0; y < h; y++) set(cx + dx, y, cz + dz, rubble());
            }
    }

    void stairs(int x, int y, int z, Material m, BlockFace f, boolean top) {
        Stairs s = (Stairs) m.createBlockData();
        s.setFacing(f);
        s.setHalf(top ? Bisected.Half.TOP : Bisected.Half.BOTTOM);
        set(x, y, z, s);
    }

    /** Gabled roof running along X, centred on zc with half-width halfW. */
    void gable(int x1, int x2, int zc, int halfW, int y, Material st, Material fill) {
        for (int k = 0; k < halfW; k++) {
            for (int x = x1 - 1; x <= x2 + 1; x++) {
                stairs(x, y + k, zc - halfW + k, st, BlockFace.SOUTH, false);
                stairs(x, y + k, zc + halfW - k, st, BlockFace.NORTH, false);
            }
            for (int z = zc - halfW + k + 1; z <= zc + halfW - k - 1; z++) { set(x1, y + k, z, fill); set(x2, y + k, z, fill); }
        }
        for (int x = x1 - 1; x <= x2 + 1; x++) set(x, y + halfW, zc, fill);
    }

    void ladder(int x, int y, int z, BlockFace f) {
        Directional d = (Directional) Material.LADDER.createBlockData();
        d.setFacing(f);
        set(x, y, z, d);
    }

    void log(int x, int y, int z, Material m, Axis a) {
        Orientable o = (Orientable) m.createBlockData();
        o.setAxis(a);
        set(x, y, z, o);
    }

    void lantern(int x, int y, int z, boolean hanging) {
        Lantern l = (Lantern) Material.LANTERN.createBlockData();
        l.setHanging(hanging);
        set(x, y, z, l);
    }

    void campfire(int x, int y, int z, boolean lit) {
        Campfire c = (Campfire) Material.CAMPFIRE.createBlockData();
        c.setLit(lit);
        set(x, y, z, c);
    }

    void crop(int x, int y, int z, Material m) {
        Ageable a = (Ageable) m.createBlockData();
        a.setAge(a.getMaximumAge());
        set(x, y, z, a);
    }

    void farmland(int x, int y, int z) {
        Farmland f = (Farmland) Material.FARMLAND.createBlockData();
        f.setMoisture(f.getMaximumMoisture());
        set(x, y, z, f);
    }

    void chest(int x, int y, int z, BlockFace f) {
        Directional d = (Directional) Material.CHEST.createBlockData();
        d.setFacing(f);
        set(x, y, z, d);
        fill(x, y, z);
    }

    void barrel(int x, int y, int z) {
        set(x, y, z, Material.BARREL);
        fill(x, y, z);
    }

    private void fill(int x, int y, int z) {
        int a = ax(x, z), c = az(x, z), yy = oy + y;
        if (!r.isInRegion(a, yy, c)) return;
        BlockState st = r.getBlockState(a, yy, c);
        if (st instanceof Container ct) {
            Loot.fill(ct.getSnapshotInventory(), rnd, loot);
            st.update(true, false);
        }
    }
}
