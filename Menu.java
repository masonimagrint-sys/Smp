package me.smp.core;

import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

final class Menu implements Listener {
    private static final int DAMAGE_SLOT = 15;
    private final SMPCore plugin;

    Menu(SMPCore plugin) { this.plugin = plugin; }

    private static final class Holder implements InventoryHolder {
        private Inventory inventory;
        @Override public Inventory getInventory() { return inventory; }
    }

    void open(Player player) {
        Holder holder = new Holder();
        holder.inventory = Bukkit.createInventory(holder, 27,
                Component.text("SMP Core Settings", NamedTextColor.DARK_PURPLE));
        draw(holder.inventory);
        player.openInventory(holder.inventory);
    }

    private void draw(Inventory inv) {
        for (Setting s : Setting.values()) {
            boolean on = plugin.on(s);
            inv.setItem(10 + s.ordinal(), item(s.icon, s.label,
                    Component.text(on ? "ENABLED" : "DISABLED", on ? NamedTextColor.GREEN : NamedTextColor.RED),
                    Component.text("Left click: toggle", NamedTextColor.GRAY)));
        }
        inv.setItem(DAMAGE_SLOT, item(Material.POTION, "Damage Mod",
                Component.text("PvP damage: " + plugin.getConfig().getInt("damage-percent") + "%", NamedTextColor.GREEN),
                Component.text("Left: +10  Right: -10  Shift: 50", NamedTextColor.GRAY)));
    }

    private ItemStack item(Material type, String name, Component... lore) {
        ItemStack stack = new ItemStack(type);
        stack.editMeta(meta -> {
            meta.displayName(Component.text(name, NamedTextColor.GOLD));
            meta.lore(List.of(lore));
        });
        return stack;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Holder)) return;
        event.setCancelled(true);
        if (!event.getWhoClicked().hasPermission("smpcore.admin")) return;
        if (event.getClickedInventory() != event.getView().getTopInventory()) return;

        int slot = event.getRawSlot();
        int index = slot - 10;
        if (slot == DAMAGE_SLOT) {
            if (!event.isLeftClick() && !event.isRightClick()) return;
            int step = event.isShiftClick() ? 50 : 10;
            int value = plugin.getConfig().getInt("damage-percent") + (event.isLeftClick() ? step : -step);
            plugin.getConfig().set("damage-percent", Math.clamp(value, 0, 500));
        } else if (index >= 0 && index < Setting.values().length && event.isLeftClick()) {
            Setting s = Setting.values()[index];
            plugin.getConfig().set("features." + s.key, !plugin.on(s));
        } else {
            return;
        }
        plugin.saveConfig();
        draw(event.getView().getTopInventory());
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Holder) event.setCancelled(true);
    }
}
