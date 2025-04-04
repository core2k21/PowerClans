package me.katze.powerclans.manager;

import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.inventory.impl.ClanTopInventory;
import me.katze.powerclans.inventory.impl.MainInventory;
import me.katze.powerclans.inventory.impl.MembersInventory;
import me.katze.powerclans.inventory.impl.YouClanInventory;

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
    }

    public ArrayList<AbstractInventory> getInventories() {
        return inventories;
    }
}