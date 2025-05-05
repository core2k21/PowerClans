package me.katze.powerclans.inventory.impl;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

public class GlowColorInventory extends AbstractInventory {

    public GlowColorInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("menus.glow.title")),
                PowerClans.getInstance().getConfig().getInt("menus.glow.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {

    }
}