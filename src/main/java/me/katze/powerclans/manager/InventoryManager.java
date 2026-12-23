package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.inventory.impl.*;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;

public class InventoryManager {
    private final PowerClans plugin;
    private final ArrayList<AbstractInventory> inventories = new ArrayList<>();
    private FileConfiguration menusConfig;

    public InventoryManager(PowerClans plugin) {
        this.plugin = plugin;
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
        menusConfig = plugin.getLanguageManager().getMenusConfig();
    }

    public ArrayList<AbstractInventory> getInventories() {
        return inventories;
    }

    public FileConfiguration getConfig() {
        return menusConfig;
    }
}
