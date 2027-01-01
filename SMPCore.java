package me.smp.core;

import java.io.File;
import java.io.IOException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class SMPCore extends JavaPlugin {
    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!new File(getDataFolder(), "lang/en.yml").exists()) saveResource("lang/en.yml", false);
        lang = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "lang/en.yml"));
        dataFile = new File(getDataFolder(), "data/data.yml");
        data = YamlConfiguration.loadConfiguration(dataFile);
        saveData(); // creates the data folder on first start
        Menu menu = new Menu(this);
        getServer().getPluginManager().registerEvents(menu, this);
        getServer().getPluginManager().registerEvents(new Rules(this), this);
        new Commands(this, menu).register();
    }

    private YamlConfiguration lang;
    private File dataFile;
    YamlConfiguration data;

    String msg(String key) {
        return lang.getString(key, key);
    }

    void saveData() {
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().severe("Could not save data.yml: " + e.getMessage());
        }
    }

    boolean on(Setting s) {
        return getConfig().getBoolean("features." + s.key);
    }
}
