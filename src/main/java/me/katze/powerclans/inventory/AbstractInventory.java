package me.katze.powerclans.inventory;

import me.katze.powerclans.PowerClans;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public abstract class AbstractInventory implements InventoryHolder, IAbstractInventory {
    protected Inventory inventory;
    protected String title;
    protected int size;
    protected InventoryType inventoryType;

    public AbstractInventory(String title, int size, InventoryType inventoryType) {
        this.title = title;
        this.size = size;
        this.inventoryType = inventoryType;
    }

    protected abstract void setup(Player player);

    public void open(Player player) {
        this.inventory = Bukkit.createInventory(this, this.size, title);

        setup(player);
        player.openInventory(inventory);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public FileConfiguration getConfig() {
        return PowerClans.getInstance().getInventoryManager().getConfig();
    }
}