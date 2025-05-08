package me.katze.powerclans.manager;

import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.inventory.impl.*;

import java.util.ArrayList;

public class InventoryManager {
    private ArrayList<AbstractInventory> inventories = new ArrayList<>();

    public InventoryManager() {
        loadInventories();
    }

    private void loadInventories() {
        inventories.add(new MainInventory());
        inventories.add(new YouClanInventory());
        inventories.add(new MembersInventory());
        inventories.add(new ClanTopInventory());
        inventories.add(new GlowInventory());
    }

    public ArrayList<AbstractInventory> getInventories() {
        return inventories;
    }
}