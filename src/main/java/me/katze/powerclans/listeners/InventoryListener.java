package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.ArrayList;

public class InventoryListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        ArrayList<AbstractInventory> inventoriesArray = PowerClans.getInstance().getInventoryManager().getInventories();

        for (AbstractInventory inventory : inventoriesArray) {
            inventory.onClick(event);
        }
    }
}