package me.smp.core;

import org.bukkit.Material;

public enum Setting {
    PVP("pvp", "PvP", Material.IRON_SWORD),
    NETHERITE("ban-netherite", "Ban Netherite", Material.NETHERITE_INGOT),
    EXPLOSIVES("ban-explosives", "Ban Explosives", Material.TNT_MINECART),
    FIRE("fire-spread", "Fire Spread", Material.FLINT_AND_STEEL),
    COOLDOWNS("cooldowns", "Cooldowns", Material.CLOCK);

    final String key, label;
    final Material icon;

    Setting(String key, String label, Material icon) {
        this.key = key;
        this.label = label;
        this.icon = icon;
    }
}
