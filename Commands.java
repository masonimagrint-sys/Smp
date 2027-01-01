package me.smp.core;

import io.papermc.paper.command.brigadier.BasicCommand;
import java.util.*;
import java.util.function.BiConsumer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

final class Commands implements Listener {
    private final SMPCore plugin;
    private final Menu menu;
    private final Set<UUID> vanished = new HashSet<>();

    Commands(SMPCore plugin, Menu menu) {
        this.plugin = plugin;
        this.menu = menu;
    }

    void register() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        add("settings", false, (p, a) -> menu.open(p));
        add("banitem", true, this::banItem);
        add("setspawn", true, (p, a) -> save("spawn", p, plugin.msg("spawn-set")));
        add("spawn", false, (p, a) -> go("spawn", p));
        add("sethome", false, (p, a) -> save("homes." + p.getUniqueId(), p, plugin.msg("home-set")));
        add("home", false, (p, a) -> go("homes." + p.getUniqueId(), p));
        add("heal", true, (p, a) -> {
            p.setHealth(p.getAttribute(Attribute.MAX_HEALTH).getValue());
            p.setFoodLevel(20);
            p.sendMessage(plugin.msg("healed"));
        });
        add("vanish", true, (p, a) -> vanish(p));
    }

    private void add(String name, boolean adminOnly, BiConsumer<Player, String[]> action) {
        if (!plugin.getConfig().getBoolean("commands." + name)) return;
        BasicCommand command = (source, args) -> {
            if (!(source.getSender() instanceof Player p)) {
                source.getSender().sendMessage(plugin.msg("players-only"));
            } else if (adminOnly && !p.hasPermission("smpcore.admin")) {
                p.sendMessage(plugin.msg("no-permission"));
            } else {
                action.accept(p, args);
            }
        };
        plugin.registerCommand(name, command);
    }

    private void banItem(Player p, String[] args) {
        Material type = args.length == 1 ? Material.matchMaterial(args[0])
                : p.getInventory().getItemInMainHand().getType();
        if (type == null || type.isAir()) {
            p.sendMessage(plugin.msg("banitem-usage"));
            return;
        }
        List<String> list = new ArrayList<>(plugin.getConfig().getStringList("banned-items"));
        boolean removed = list.remove(type.name());
        if (!removed) list.add(type.name());
        plugin.getConfig().set("banned-items", list);
        plugin.saveConfig();
        p.sendMessage(plugin.msg(removed ? "unbanned" : "banned").replace("%item%", type.name()));
    }

    private void save(String path, Player p, String message) {
        plugin.data.set(path, p.getLocation());
        plugin.saveData();
        p.sendMessage(message);
    }

    private void go(String path, Player p) {
        Location to = plugin.data.getLocation(path);
        if (to == null) p.sendMessage(plugin.msg("not-set"));
        else p.teleportAsync(to);
    }

    private void vanish(Player p) {
        boolean hide = vanished.add(p.getUniqueId());
        if (!hide) vanished.remove(p.getUniqueId());
        for (Player other : plugin.getServer().getOnlinePlayers()) {
            if (hide && !other.hasPermission("smpcore.admin")) other.hidePlayer(plugin, p);
            else other.showPlayer(plugin, p);
        }
        p.sendMessage(plugin.msg(hide ? "vanished" : "visible"));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (e.getPlayer().hasPermission("smpcore.admin")) return;
        for (UUID id : vanished) {
            Player hidden = plugin.getServer().getPlayer(id);
            if (hidden != null) e.getPlayer().hidePlayer(plugin, hidden);
        }
    }
}
