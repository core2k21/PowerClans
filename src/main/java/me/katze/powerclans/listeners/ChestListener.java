package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public class ChestListener implements Listener {
    private final Map<String, Long> cooldowns = new HashMap<>();

    private boolean isBlockedItem(org.bukkit.inventory.ItemStack item) {
        return item != null && item.getType() == Material.BARRIER &&
                item.getItemMeta() != null && item.getItemMeta().getDisplayName().contains(
                ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("settings.chest.item-block.name")));
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        if (e.getView().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
            if (isBlockedItem(e.getCurrentItem())) {
                e.setCancelled(true);
                return;
            }
            if (!saveInventory(e.getInventory(), player)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent e) {
        Player player = (Player) e.getWhoClicked();
        if (e.getView().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
            for (int slot : e.getInventorySlots()) {
                if (isBlockedItem(e.getInventory().getItem(slot))) {
                    e.setCancelled(true);
                    return;
                }
            }
            if (!saveInventory(e.getInventory(), player)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        Player player = e.getPlayer();
        if (player.getOpenInventory().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
            if (isBlockedItem(e.getItemDrop().getItemStack())) {
                e.setCancelled(true);
                return;
            }
            if (!saveInventory(player.getOpenInventory().getTopInventory(), player)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryMoveItem(InventoryMoveItemEvent e) {
        if (e.getDestination().getHolder() instanceof Player) {
            Player player = (Player) e.getDestination().getHolder();
            if (player.getOpenInventory().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
                if (isBlockedItem(e.getItem())) {
                    e.setCancelled(true);
                    return;
                }
                if (!saveInventory(player.getOpenInventory().getTopInventory(), player)) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent e) {
        Player player = e.getPlayer();
        if (player.getOpenInventory().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
            if (isBlockedItem(player.getInventory().getItem(e.getNewSlot()))) {
                e.setCancelled(true);
                return;
            }
            if (!saveInventory(player.getOpenInventory().getTopInventory(), player)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onSwapHandItems(PlayerSwapHandItemsEvent e) {
        Player player = e.getPlayer();
        if (player.getOpenInventory().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
            if ((isBlockedItem(e.getMainHandItem()) || isBlockedItem(e.getOffHandItem()))) {
                e.setCancelled(true);
                return;
            }
            if (!saveInventory(player.getOpenInventory().getTopInventory(), player)) {
                e.setCancelled(true);
            }
        }
    }

    // На всякий случай вдруг я забыл обработать какое либо событие
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        if (e.getView().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
            saveInventory(e.getInventory(), (Player) e.getPlayer());
        }
    }

    private boolean saveInventory(Inventory inventory, Player player) {
        String playerName = player.getName();
        String clanName = PowerClans.getInstance().getDatabase().getUserClan(playerName);

        if (clanName == null) {
            return false;
        }

        synchronized (clanName.intern()) {
            try {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        try {
                            PowerClans.getInstance().getDatabaseManager().saveClanChest(clanName, inventory);

                            new BukkitRunnable() {
                                @Override
                                public void run() {
                                    updateInventory(clanName);
                                }
                            }.runTask(PowerClans.getInstance());

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }.runTaskAsynchronously(PowerClans.getInstance());

                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
    }

    private void updateInventory(String clanName) {
        synchronized (clanName.intern()) {
            Inventory inventory = PowerClans.getInstance().getDatabase().getClanChest(clanName);

            for (Player player : PowerClans.getInstance().getServer().getOnlinePlayers()) {
                if (player.getOpenInventory().getTitle().equals(PowerClans.getInstance().getConfig().getString("settings.chest.title"))) {
                    String playerClanName = PowerClans.getInstance().getDatabase().getUserClan(player.getName());
                    if (playerClanName != null && playerClanName.equals(clanName)) {
                        player.getOpenInventory().getTopInventory().setContents(inventory.getContents());
                        player.updateInventory();
                    }
                }
            }
        }
    }
}
