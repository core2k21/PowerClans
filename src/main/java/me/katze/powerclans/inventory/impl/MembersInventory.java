package me.katze.powerclans.inventory.impl;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MembersInventory extends AbstractInventory {
    public static Map<String, Integer> pageMap = new HashMap<>();

    public MembersInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("menus.members.title")),
                PowerClans.getInstance().getConfig().getInt("menus.members.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {
        String userClan = PowerClans.getInstance().getDatabase().getUserClan(player.getName());
        int maxMembersPerPage = getClanSlots();
        openPage(player, userClan, 0, maxMembersPerPage);
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (!event.getView().getTitle().equals(
                StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("menus.members.title")))) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();

        if (event.getCurrentItem() == null) {
            return;
        }

        String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
        FileConfiguration config = PowerClans.getInstance().getConfig();

        if (displayName == null) {
            return;
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

        String userClan = PowerClans.getInstance().getDatabase().getUserClan(player.getName());
        List<String> members = PowerClans.getInstance().getDatabase().getClanMembers(userClan);
        int maxMembersPerPage = getClanSlots();

        if (displayName.contains(StringUtility.getMessage(config.getString("menus.members.items.back.title")))) {
            YouClanInventory youClanInventory = new YouClanInventory();
            youClanInventory.open(player);
            return;
        }

        if (displayName.contains(StringUtility.getMessage(config.getString("menus.members.items.arrow-left.title")))) {
            int currentPage = pageMap.getOrDefault(player.getName(), 0);
            if (currentPage > 0) {
                pageMap.put(player.getName(), currentPage - 1);
                openPage(player, userClan, currentPage - 1, maxMembersPerPage);
            } else {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
            }
            return;
        }

        if (displayName.contains(StringUtility.getMessage(config.getString("menus.members.items.arrow-right.title")))) {
            int currentPage = pageMap.getOrDefault(player.getName(), 0);
            if ((currentPage + 1) * maxMembersPerPage < members.size()) {
                pageMap.put(player.getName(), currentPage + 1);
                openPage(player, userClan, currentPage + 1, maxMembersPerPage);
            } else {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
            }
            return;
        }
    }

    private void openPage(Player player, String userClan, int page, int maxMembersPerPage) {
        new BukkitRunnable() {
            @Override
            public void run() {
                List<String> members = PowerClans.getInstance().getDatabase().getClanMembers(userClan);
                int startIndex = page * maxMembersPerPage;
                int endIndex = Math.min((page + 1) * maxMembersPerPage, members.size());
                int playerIndex = 0;

                inventory.clear();
                updateItems(player, page, members.size(), maxMembersPerPage);

                // Заполнение слотов
                FileConfiguration config = PowerClans.getInstance().getConfig();
                for (String string : config.getStringList("menus.members.items.player.slots")) {
                    String[] parts = string.split("-");
                    int num1 = Integer.parseInt(parts[0]);
                    int num2 = Integer.parseInt(parts[1]);

                    if (num1 == 0 && num2 == 0) {
                        continue;
                    }

                    for (int i = num1; i <= num2; i++) {
                        if (playerIndex >= members.size() || startIndex + playerIndex >= endIndex) {
                            break;
                        }
                        String currentPlayerName = members.get(startIndex + playerIndex);

                        // Логика создания предмета
                        String rank = StringUtility.getMessage(PowerClans.getInstance().RANK_PLAYER_PREFIX);
                        if (PowerClans.getInstance().getDatabase().getClanOwner(userClan).equals(currentPlayerName)) {
                            rank = StringUtility.getMessage(PowerClans.getInstance().RANK_OWNER_PREFIX);
                        }

                        String clanZam = PowerClans.getInstance().getDatabase().getClanZam(userClan);
                        if (clanZam != null && clanZam.equals(currentPlayerName)) {
                            rank = StringUtility.getMessage(PowerClans.getInstance().RANK_ZAM_PREFIX);
                        }

                        String finalRank = rank;
                        long kills = PowerClans.getInstance().getDatabase().getUserKills(currentPlayerName);
                        long deaths = PowerClans.getInstance().getDatabase().getUserDeaths(currentPlayerName);
                        long block_breaks = PowerClans.getInstance().getDatabase().getUserBlockBreaks(currentPlayerName);
                        long block_placed = PowerClans.getInstance().getDatabase().getUserBlockPlaced(currentPlayerName);
                        long mob_kills = PowerClans.getInstance().getDatabase().getUserMobKills(currentPlayerName);

                        ItemStack pInfoItemStack = new ItemStack(Material.valueOf(config.getString("menus.members.items.player.type").toUpperCase()));
                        ItemMeta pInfoItemMeta = pInfoItemStack.getItemMeta();
                        pInfoItemMeta.setDisplayName(StringUtility.getMessage(config.getString("menus.members.items.player.title")).replace("{player_name}", currentPlayerName));
                        pInfoItemMeta.setLore(config.getStringList("menus.members.items.player.lore")
                                .stream()
                                .map(s -> StringUtility.getMessage(s)
                                        .replace("{rank}", finalRank)
                                        .replace("{kills}", String.valueOf(kills))
                                        .replace("{breaks_blocks}", String.valueOf(block_breaks))
                                        .replace("{placed_blocks}", String.valueOf(block_placed))
                                        .replace("{mob_kills}", String.valueOf(mob_kills))
                                        .replace("{death}", String.valueOf(deaths)))
                                .collect(Collectors.toList()));
                        pInfoItemStack.setItemMeta(pInfoItemMeta);

                        inventory.setItem(i, pInfoItemStack);
                        playerIndex++;
                    }
                }

                Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> player.openInventory(inventory));
            }
        }.runTaskAsynchronously(PowerClans.getInstance());
    }

    private void updateItems(Player player, int page, int totalMembers, int maxMembersPerPage) {
        new BukkitRunnable() {
            @Override
            public void run() {
                FileConfiguration config = PowerClans.getInstance().getConfig();

                // Стрелка влево
                if (page > 0) {
                    ItemStack arrowLeftItemStack = new ItemStack(Material.valueOf(config.getString("menus.members.items.arrow-left.type").toUpperCase()));
                    ItemMeta arrowLeftItemMeta = arrowLeftItemStack.getItemMeta();
                    arrowLeftItemMeta.setDisplayName(StringUtility.getMessage(config.getString("menus.members.items.arrow-left.title")));
                    arrowLeftItemMeta.setLore(config.getStringList("menus.members.items.arrow-left.lore").stream().map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
                    arrowLeftItemStack.setItemMeta(arrowLeftItemMeta);
                    inventory.setItem(config.getInt("menus.members.items.arrow-left.slot"), arrowLeftItemStack);
                } else {
                    inventory.clear(config.getInt("menus.members.items.arrow-left.slot"));
                }

                // Стрелка вправо
                if ((page + 1) * maxMembersPerPage < totalMembers) {
                    ItemStack arrowRightItemStack = new ItemStack(Material.valueOf(config.getString("menus.members.items.arrow-right.type").toUpperCase()));
                    ItemMeta arrowRightItemMeta = arrowRightItemStack.getItemMeta();
                    arrowRightItemMeta.setDisplayName(StringUtility.getMessage(config.getString("menus.members.items.arrow-right.title")));
                    arrowRightItemMeta.setLore(config.getStringList("menus.members.items.arrow-right.lore").stream().map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
                    arrowRightItemStack.setItemMeta(arrowRightItemMeta);
                    inventory.setItem(config.getInt("menus.members.items.arrow-right.slot"), arrowRightItemStack);
                } else {
                    inventory.clear(config.getInt("menus.members.items.arrow-right.slot"));
                }

                // back
                ItemStack backItemStack = new ItemStack(Material.valueOf(config.getString("menus.members.items.back.type").toUpperCase()));
                ItemMeta backItemMeta = backItemStack.getItemMeta();
                backItemMeta.setDisplayName(StringUtility.getMessage(config.getString("menus.members.items.back.title")));
                backItemMeta.setLore(config.getStringList("menus.members.items.back.lore")
                        .stream()
                        .map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
                backItemStack.setItemMeta(backItemMeta);

                if (config.getInt("menus.members.items.back.slot") != -1) {
                    inventory.setItem(config.getInt("menus.members.items.back.slot"), backItemStack);
                }

                // Заполнители
                ItemStack fillItemStack = new ItemStack(Material.valueOf(config.getString("menus.members.items.fill.type").toUpperCase()));
                ItemMeta fillItemMeta = fillItemStack.getItemMeta();
                fillItemMeta.setDisplayName("");
                fillItemStack.setItemMeta(fillItemMeta);

                for (String string : config.getStringList("menus.members.items.fill.slots")) {
                    String[] parts = string.split("-");
                    int num1 = Integer.parseInt(parts[0]);
                    int num2 = Integer.parseInt(parts[1]);

                    if (num1 == 0 && num2 == 0) {
                        continue;
                    }

                    for (int i = num1; i <= num2; i++) {
                        inventory.setItem(i, fillItemStack);
                    }
                }
            }
        }.runTaskAsynchronously(PowerClans.getInstance());
    }

    private int getClanSlots() {
        FileConfiguration config = PowerClans.getInstance().getConfig();
        int count = 0;
        for (String string : config.getStringList("menus.members.items.player.slots")) {
            String[] parts = string.split("-");
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);
            count += (end - start);
        }
        return count;
    }
}
