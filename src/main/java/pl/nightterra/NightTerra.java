package pl.nightterra;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class NightTerra extends JavaPlugin implements TabExecutor {
    private static final String[] DIRS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    @Override
    public void onEnable() {
        PluginCommand c = getCommand("nightterra");
        if (c != null) { c.setExecutor(this); c.setTabCompleter(this); }
        getLogger().info("NightTerra: set 'generator: NightTerra' for your world in bukkit.yml");
    }

    @Override
    public ChunkGenerator getDefaultWorldGenerator(String worldName, String id) { return new NTGenerator(); }

    private static String biomeName(Biome b) { return b.getKey().getKey(); }

    private static Biome findBiome(String s) {
        String q = s.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        for (Biome b : Terrain.USED) if (biomeName(b).equals(q)) return b;
        return null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Tylko dla graczy."); return true; }
        if (args.length == 0) {
            p.sendMessage(Component.text("/nightterra locate <struktura> | locatebiome <biom> | list", NamedTextColor.YELLOW));
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) {
            p.sendMessage(Component.text("Struktury:", NamedTextColor.GOLD));
            for (Struct s : Struct.ALL) p.sendMessage(Component.text(" • " + s.id + " – " + s.label, NamedTextColor.GRAY));
            return true;
        }
        if (!(p.getWorld().getGenerator() instanceof NTGenerator)) {
            p.sendMessage(Component.text("Ten świat nie używa generatora NightTerra.", NamedTextColor.RED));
            return true;
        }
        Terrain t = NTGenerator.terrain(p.getWorld().getSeed());
        Location loc = p.getLocation();
        UUID id = p.getUniqueId();
        int px = loc.getBlockX(), pz = loc.getBlockZ();
        if (sub.equals("locate")) {
            Struct s = args.length > 1 ? Struct.byId(args[1]) : null;
            if (s == null) { p.sendMessage(Component.text("Użyj: /nightterra locate <struktura> (lista: /nightterra list)", NamedTextColor.RED)); return true; }
            p.sendMessage(Component.text("Szukam: " + s.label + "…", NamedTextColor.GRAY));
            Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
                Terrain.Pos pos = Struct.locate(t, s, px, pz, 9000);
                int y = pos == null ? 0 : s.groundY(t, pos);
                Bukkit.getScheduler().runTask(this, () -> report(id, s.label, pos, y, px, pz));
            });
            return true;
        }
        if (sub.equals("locatebiome")) {
            Biome b = args.length > 1 ? findBiome(args[1]) : null;
            if (b == null) { p.sendMessage(Component.text("Nieznany biom. Użyj TAB, aby zobaczyć listę.", NamedTextColor.RED)); return true; }
            p.sendMessage(Component.text("Szukam biomu: " + biomeName(b) + "…", NamedTextColor.GRAY));
            Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
                Terrain.Pos pos = t.locateBiome(b, px, pz, 9000);
                int y = pos == null ? 0 : t.height(pos.x(), pos.z());
                Bukkit.getScheduler().runTask(this, () -> report(id, biomeName(b), pos, y, px, pz));
            });
            return true;
        }
        return false;
    }

    private void report(UUID id, String what, Terrain.Pos pos, int y, int px, int pz) {
        Player p = Bukkit.getPlayer(id);
        if (p == null) return;
        if (pos == null) { p.sendMessage(Component.text("Nie znaleziono: " + what + " w promieniu 9000 bloków.", NamedTextColor.RED)); return; }
        double dx = pos.x() - px, dz = pos.z() - pz;
        int dist = (int) Math.hypot(dx, dz);
        double ang = Math.toDegrees(Math.atan2(dx, -dz));
        String dir = DIRS[Math.floorMod((int) Math.round(ang / 45.0), 8)];
        Component msg = Component.text(what + ": ", NamedTextColor.GOLD)
                .append(Component.text(pos.x() + " ~" + y + " " + pos.z(), NamedTextColor.GREEN))
                .append(Component.text(" (" + dist + " bloków, " + dir + ")", NamedTextColor.GRAY));
        if (p.hasPermission("nightterra.teleport"))
            msg = msg.append(Component.text(" [TP]", NamedTextColor.AQUA)
                    .clickEvent(ClickEvent.suggestCommand("/tp @s " + pos.x() + " " + (y + 2) + " " + pos.z())));
        p.sendMessage(msg);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) out.addAll(List.of("locate", "locatebiome", "list"));
        else if (args.length == 2 && args[0].equalsIgnoreCase("locate")) for (Struct s : Struct.ALL) out.add(s.id);
        else if (args.length == 2 && args[0].equalsIgnoreCase("locatebiome")) for (Biome b : Terrain.USED) out.add(biomeName(b));
        String pre = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.startsWith(pre));
        return out;
    }
}
