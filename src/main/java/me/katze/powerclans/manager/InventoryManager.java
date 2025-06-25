package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.inventory.impl.*;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;

public class InventoryManager {
    private final PowerClans plugin = PowerClans.getInstance();
    private ArrayList<AbstractInventory> inventories = new ArrayList<>();
    private File menusFile;
    private FileConfiguration menusConfig;

    public InventoryManager() {
    }

    public void loadInventories() {
        inventories.clear();

        inventories.add(new MainInventory());
        inventories.add(new YouClanInventory());
        inventories.add(new MembersInventory());
        inventories.add(new ClanTopInventory());
        inventories.add(new GlowInventory());
        inventories.add(new PrefixInventory());
    }

    public void loadConfig() {
        menusFile = new File(plugin.getDataFolder(), "menus.yml");

        if (!menusFile.exists()) {
            FileConfiguration config = plugin.getConfig();
            ConfigurationSection section = config.getConfigurationSection("settings.menus");

            if (section != null) {
                ConfigurationSection newSection = new YamlConfiguration().createSection("menus");

                for (String key : section.getKeys(false)) {
                    ConfigurationSection levelData = section.getConfigurationSection(key);
                    if (levelData != null) {
                        newSection.set(key, levelData);
                    }
                }

                menusConfig = new YamlConfiguration();
                menusConfig.set("menus", newSection.getValues(false));
                try {
                    menusConfig.save(menusFile);
                } catch (IOException e) {
                    Bukkit.getLogger().severe(e.toString());
                }

                for (String key : new HashSet<>(section.getKeys(false))) {
                    section.set(key, null);
                }

                config.set("settings.menus", null);
                plugin.saveConfig();
            } else {
                plugin.saveResource("menus.yml", false);
            }
        }

        menusConfig = YamlConfiguration.loadConfiguration(menusFile);
    }

    public ArrayList<AbstractInventory> getInventories() {
        return inventories;
    }

    public FileConfiguration getConfig() {
        return menusConfig;
    }
}