package me.smp.core;

import org.bukkit.Material;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

final class Rules implements Listener {
    private final SMPCore plugin;

    Rules(SMPCore plugin) { this.plugin = plugin; }

    private boolean banned(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        Material type = item.getType();
        if (plugin.getConfig().getStringList("banned-items").contains(type.name())) return true;
        if (plugin.on(Setting.NETHERITE) && type.name().startsWith("NETHERITE_")) return true;
        return plugin.on(Setting.EXPLOSIVES) && (type == Material.TNT || type == Material.TNT_MINECART
                || type == Material.END_CRYSTAL || type == Material.RESPAWN_ANCHOR);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent e) {
        if (banned(e.getItem())) e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (banned(e.getItemInHand())) e.setCancelled(true);
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        if (e.getEntity() instanceof Player && banned(e.getItem().getItemStack())) e.setCancelled(true);
    }

    @EventHandler
    public void onCraft(PrepareItemCraftEvent e) {
        if (banned(e.getInventory().getResult())) e.getInventory().setResult(null);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        Player attacker = null;
        if (e.getDamager() instanceof Player p) attacker = p;
        else if (e.getDamager() instanceof Projectile pr && pr.getShooter() instanceof Player p) attacker = p;
        if (attacker == null) return;

        if (e.getDamager() == attacker && banned(attacker.getInventory().getItemInMainHand())) {
            e.setCancelled(true);
            return;
        }
        if (!(e.getEntity() instanceof Player victim) || victim == attacker) return;
        if (!plugin.on(Setting.PVP)) e.setCancelled(true);
        else e.setDamage(e.getDamage() * plugin.getConfig().getInt("damage-percent") / 100.0);
    }

    @EventHandler
    public void onSpread(BlockSpreadEvent e) {
        if (!plugin.on(Setting.FIRE) && e.getSource().getType() == Material.FIRE) e.setCancelled(true);
    }

    @EventHandler
    public void onBurn(BlockBurnEvent e) {
        if (!plugin.on(Setting.FIRE)) e.setCancelled(true);
    }

    private void cooldown(Player player, Material type, String key) {
        if (!plugin.on(Setting.COOLDOWNS)) return;
        int ticks = plugin.getConfig().getInt("cooldown-seconds." + key) * 20;
        // one tick later, so vanilla does not overwrite it
        plugin.getServer().getScheduler().runTask(plugin, () -> player.setCooldown(type, ticks));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPearl(ProjectileLaunchEvent e) {
        if (e.getEntity() instanceof EnderPearl pearl && pearl.getShooter() instanceof Player p)
            cooldown(p, Material.ENDER_PEARL, "ender-pearl");
    }

    @EventHandler(ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent e) {
        if (banned(e.getItem())) e.setCancelled(true);
        else if (e.getItem().getType() == Material.GOLDEN_APPLE) {
            if (plugin.on(Setting.COOLDOWNS) && e.getPlayer().hasCooldown(Material.GOLDEN_APPLE)) e.setCancelled(true);
            else cooldown(e.getPlayer(), Material.GOLDEN_APPLE, "golden-apple");
        }
    }
}
