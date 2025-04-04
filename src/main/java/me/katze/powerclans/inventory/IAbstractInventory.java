package me.katze.powerclans.inventory;

import org.bukkit.event.inventory.InventoryClickEvent;

public interface IAbstractInventory {

    default void onClick(InventoryClickEvent event) {}
}