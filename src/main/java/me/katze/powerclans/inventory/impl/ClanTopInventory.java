package me.katze.powerclans.inventory.impl;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.utility.HeadUtility;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ClanTopInventory extends AbstractInventory {
    public static Map<String, Integer> pageMap = new HashMap<>();
    public static Map<String, String> typeMap = new HashMap<>();

    public ClanTopInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("menus.clan-top.title")),
                PowerClans.getInstance().getInventoryManager().getConfig().getInt("menus.clan-top.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {
        String userClan = PowerClans.getInstance().getDatabase().getUserClan(player.getName());

        int maxClansPerPage = getClanSlots();
        openPage(player, userClan, pageMap.getOrDefault(player.getName(), 0), maxClansPerPage);
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (!event.getView().getTitle().equals(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("menus.clan-top.title")))) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();

        if (event.getCurrentItem() == null) {
            return;
        }

        String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
        int slot = event.getSlot();
        FileConfiguration config = PowerClans.getInstance().getInventoryManager().getConfig();

        if (displayName == null) {
            return;
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

        // Асинхронное выполнение запроса
        new BukkitRunnable() {
            @Override
            public void run() {
                List<String> topList = new ArrayList<>();

                // Получаем данные о кланах
                if (typeMap.get(player.getName()) == null) {
                    typeMap.put(player.getName(), "убийствам");
                    topList = PowerClans.getInstance().getDatabase().getClansKills();
                } else if (typeMap.get(player.getName()).equals("уровням")) {
                    topList = PowerClans.getInstance().getLevelManager().getClansLevel();
                } else if (typeMap.get(player.getName()).equals("убийствам")) {
                    topList = PowerClans.getInstance().getDatabase().getClansKills();
                } else {
                    topList = PowerClans.getInstance().getDatabase().getClansKills();
                }

                String userClan = PowerClans.getInstance().getDatabase().getUserClan(player.getName());
                int maxClansPerPage = getClanSlots();

                List<String> finalTopList = topList;
                Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                    if (slot == config.getInt("menus.clan-top.items.back.slot")) {
                        MainInventory mainInventory = new MainInventory();
                        mainInventory.open(player);
                        return;
                    }

                    if (slot == config.getInt("menus.clan-top.items.change-type.slot")) {
                        changeType(player);
                        new ClanTopInventory().open(player);
                        return;
                    }

                    if (slot == config.getInt("menus.clan-top.items.arrow-left.slot")) {
                        int currentPage = pageMap.getOrDefault(player.getName(), 0);
                        if (currentPage > 0) {
                            pageMap.put(player.getName(), currentPage - 1);
                            new ClanTopInventory().open(player);
                        } else {
                            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                        }
                        return;
                    }

                    if (slot == config.getInt("menus.clan-top.items.arrow-right.slot")) {
                        int currentPage = pageMap.getOrDefault(player.getName(), 0);
                        if ((currentPage + 1) * maxClansPerPage < finalTopList.size()) {
                            pageMap.put(player.getName(), currentPage + 1);
                            new ClanTopInventory().open(player);
                        } else {
                            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                        }
                        return;
                    }
                });
            }
        }.runTaskAsynchronously(PowerClans.getInstance());
    }

    private void openPage(Player player, String userClan, int page, int maxClansPerPage) {
        new BukkitRunnable() {
            @Override
            public void run() {
                List<String> topList;

                String type = typeMap.getOrDefault(player.getName(), "убийствам");
                typeMap.putIfAbsent(player.getName(), type);

                if (type.equals("уровням")) {
                    topList = PowerClans.getInstance().getLevelManager().getClansLevel();
                } else {
                    topList = PowerClans.getInstance().getDatabase().getClansKills();
                }

                int startIndex = page * maxClansPerPage;
                int endIndex = Math.min((page + 1) * maxClansPerPage, topList.size());
                int clanIndex = 0;

                inventory.clear();
                updateItems(player, page, topList.size(), maxClansPerPage);

                FileConfiguration configMain = PowerClans.getInstance().getConfig();
                FileConfiguration configMenus = PowerClans.getInstance().getInventoryManager().getConfig();
                String rawType = configMenus.getString("menus.clan-top.items.item.type").toUpperCase();

                for (String string : configMenus.getStringList("menus.clan-top.items.item.slots")) {
                    String[] parts = string.split("-");
                    int num1 = Integer.parseInt(parts[0]);
                    int num2 = Integer.parseInt(parts[1]);

                    if (num1 == 0 && num2 == 0) continue;

                    for (int i = num1; i <= num2; i++) {
                        if (clanIndex >= topList.size() || startIndex + clanIndex >= endIndex) break;

                        String currentClan = topList.get(startIndex + clanIndex);
                        int currentTopPosition = startIndex + clanIndex + 1;

                        int kills = PowerClans.getInstance().getDatabase().getClanKills(currentClan);
                        int deaths = PowerClans.getInstance().getDatabase().getClanDeaths(currentClan);
                        int level = PowerClans.getInstance().getLevelManager().getClanLevel(currentClan);
                        String owner = PowerClans.getInstance().getDatabase().getClanOwner(currentClan);

                        long block_breaks = PowerClans.getInstance().getDatabase().getClanBlocksBroken(currentClan);
                        long block_placed = PowerClans.getInstance().getDatabase().getClanBlocksPlaced(currentClan);
                        long mob_kills = PowerClans.getInstance().getDatabase().getClanMobKills(currentClan);
                        int chest_slots = PowerClans.getInstance().getLevelManager().getAvailableChestSlots(currentClan);
                        double balance_multiplying = PowerClans.getInstance().getLevelManager().getMultiplyingPercent(currentClan);
                        int member_count = PowerClans.getInstance().getDatabase().getClanMembers(currentClan).toArray().length;
                        int max_member_count = PowerClans.getInstance().getLevelManager().getMaxMembers(
                                PowerClans.getInstance().getLevelManager().getClanLevel(currentClan)
                        );

                        ItemStack pInfoItemStack;
                        if (rawType.toLowerCase().startsWith("head:")) {
                            String texture = rawType.substring(5);
                            pInfoItemStack = HeadUtility.getCustomSkull(texture);
                        } else {
                            if (rawType.equalsIgnoreCase("player_head")) {
                                pInfoItemStack = HeadUtility.getPlayerHead(owner);
                            } else {
                                Material mat = Material.matchMaterial(rawType.toUpperCase());
                                pInfoItemStack = new ItemStack(mat != null ? mat : Material.STONE);
                            }
                        }

                        ItemMeta meta = pInfoItemStack.getItemMeta();
                        if (meta != null) {
                            meta.addItemFlags(ItemFlag.values());
                            meta.setDisplayName(StringUtility.getMessage(configMenus.getString("menus.clan-top.items.item.title"))
                                    .replace("{clan_top}", String.valueOf(currentTopPosition))
                                    .replace("{clan_name}", currentClan)
                                    .replace("{clan_kills}", String.valueOf(kills))
                                    .replace("{clan_deaths}", String.valueOf(deaths))
                                    .replace("{clan_level}", String.valueOf(level))
                                    .replace("{breaks_blocks}", String.valueOf(block_breaks))
                                    .replace("{placed_blocks}", String.valueOf(block_placed))
                                    .replace("{mob_kills}", String.valueOf(mob_kills))
                                    .replace("{member_count}", String.valueOf(member_count))
                                    .replace("{max_member_count}", String.valueOf(max_member_count))
                                    .replace("{chest_slots}", String.valueOf(chest_slots))
                                    .replace("{balance_multiplying}", String.valueOf(balance_multiplying))
                                    .replace("{clan_owner}", owner)
                            );
                            List<String> lore = configMenus.getStringList("menus.clan-top.items.item.lore").stream()
                                    .map(s -> StringUtility.getMessage(s)
                                            .replace("{clan_top}", String.valueOf(currentTopPosition))
                                            .replace("{clan_name}", currentClan)
                                            .replace("{clan_kills}", String.valueOf(kills))
                                            .replace("{clan_deaths}", String.valueOf(deaths))
                                            .replace("{clan_level}", String.valueOf(level))
                                            .replace("{breaks_blocks}", String.valueOf(block_breaks))
                                            .replace("{member_count}", String.valueOf(member_count))
                                            .replace("{max_member_count}", String.valueOf(max_member_count))
                                            .replace("{placed_blocks}", String.valueOf(block_placed))
                                            .replace("{mob_kills}", String.valueOf(mob_kills))
                                            .replace("{chest_slots}", String.valueOf(chest_slots))
                                            .replace("{balance_multiplying}", String.valueOf(balance_multiplying))
                                            .replace("{clan_owner}", owner)
                                    ).collect(Collectors.toList());
                            meta.setLore(lore);
                            pInfoItemStack.setItemMeta(meta);
                        }

                        inventory.setItem(i, pInfoItemStack);
                        clanIndex++;
                    }
                }

                Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                    player.openInventory(inventory);
                });
            }
        }.runTaskAsynchronously(PowerClans.getInstance());
    }

    private void updateItems(Player player, int page, int totalClans, int maxClansPerPage) {
        FileConfiguration configMenus = PowerClans.getInstance().getInventoryManager().getConfig();
        FileConfiguration configMain = PowerClans.getInstance().getConfig();

        // arrow-left
        if (page > 0) {
            String rawType = configMenus.getString("menus.clan-top.items.arrow-left.type").toUpperCase();
            ItemStack arrowLeftItemStack;
            if (rawType.toLowerCase().startsWith("head:")) {
                arrowLeftItemStack = HeadUtility.getCustomSkull(rawType.substring(5));
            } else {
                arrowLeftItemStack = new ItemStack(Material.valueOf(rawType.toUpperCase()));
            }
            ItemMeta meta = arrowLeftItemStack.getItemMeta();
            meta.addItemFlags(ItemFlag.values());
            meta.setDisplayName(StringUtility.getMessage(configMenus.getString("menus.clan-top.items.arrow-left.title")));
            meta.setLore(configMenus.getStringList("menus.clan-top.items.arrow-left.lore").stream().map(StringUtility::getMessage).collect(Collectors.toList()));
            arrowLeftItemStack.setItemMeta(meta);
            inventory.setItem(configMenus.getInt("menus.clan-top.items.arrow-left.slot"), arrowLeftItemStack);
        } else {
            inventory.clear(configMenus.getInt("menus.clan-top.items.arrow-left.slot"));
        }

        String typeItemNewType;
        String currentType = typeMap.get(player.getName());

        if (currentType == null) {
            typeMap.put(player.getName(), "убийствам");
            typeItemNewType = "уровням";
        } else if (currentType.equals("уровням")) {
            typeItemNewType = "убийствам";
        } else {
            typeItemNewType = "уровням";
        }

        // back
        String backType = configMenus.getString("menus.clan-top.items.back.type").toUpperCase();
        ItemStack backItemStack;
        if (backType.toLowerCase().startsWith("head:")) {
            backItemStack = HeadUtility.getCustomSkull(backType.substring(5));
        } else {
            backItemStack = new ItemStack(Material.valueOf(backType.toUpperCase()));
        }
        ItemMeta backItemMeta = backItemStack.getItemMeta();
        backItemMeta.addItemFlags(ItemFlag.values());
        backItemMeta.setDisplayName(StringUtility.getMessage(configMenus.getString("menus.clan-top.items.back.title")));
        backItemMeta.setLore(configMenus.getStringList("menus.clan-top.items.back.lore").stream().map(StringUtility::getMessage).collect(Collectors.toList()));
        backItemStack.setItemMeta(backItemMeta);
        if (configMenus.getInt("menus.clan-top.items.back.slot") != -1) {
            inventory.setItem(configMenus.getInt("menus.clan-top.items.back.slot"), backItemStack);
        }

        // change-type
        String changeType = configMenus.getString("menus.clan-top.items.change-type.type").toUpperCase();
        ItemStack typeItemStack;
        if (changeType.toLowerCase().startsWith("head:")) {
            typeItemStack = HeadUtility.getCustomSkull(changeType.substring(5));
        } else {
            typeItemStack = new ItemStack(Material.valueOf(changeType.toUpperCase()));
        }
        ItemMeta typeItemMeta = typeItemStack.getItemMeta();
        typeItemMeta.setDisplayName(StringUtility.getMessage(configMenus.getString("menus.clan-top.items.change-type.title").replace("{type}", typeItemNewType)));
        typeItemMeta.setLore(configMenus.getStringList("menus.clan-top.items.change-type.lore").stream()
                .map(s -> StringUtility.getMessage(s.replace("{type}", typeItemNewType))).collect(Collectors.toList()));
        typeItemStack.setItemMeta(typeItemMeta);
        if (configMenus.getInt("menus.clan-top.items.change-type.slot") != -1) {
            inventory.setItem(configMenus.getInt("menus.clan-top.items.change-type.slot"), typeItemStack);
        }

        // arrow-right
        if ((page + 1) * maxClansPerPage < totalClans) {
            String rawType = configMenus.getString("menus.clan-top.items.arrow-right.type").toUpperCase();
            ItemStack arrowRightItemStack;
            if (rawType.toLowerCase().startsWith("head:")) {
                arrowRightItemStack = HeadUtility.getCustomSkull(rawType.substring(5));
            } else {
                arrowRightItemStack = new ItemStack(Material.valueOf(rawType.toUpperCase()));
            }
            ItemMeta meta = arrowRightItemStack.getItemMeta();
            meta.setDisplayName(StringUtility.getMessage(configMenus.getString("menus.clan-top.items.arrow-right.title")));
            meta.setLore(configMenus.getStringList("menus.clan-top.items.arrow-right.lore").stream().map(StringUtility::getMessage).collect(Collectors.toList()));
            arrowRightItemStack.setItemMeta(meta);
            inventory.setItem(configMenus.getInt("menus.clan-top.items.arrow-right.slot"), arrowRightItemStack);
        } else {
            inventory.clear(configMenus.getInt("menus.clan-top.items.arrow-right.slot"));
        }

        // fill
        String fillType = configMenus.getString("menus.clan-top.items.fill.type").toUpperCase();
        ItemStack fillItemStack;
        if (fillType.toLowerCase().startsWith("head:")) {
            fillItemStack = HeadUtility.getCustomSkull(fillType.substring(5));
        } else {
            fillItemStack = new ItemStack(Material.valueOf(fillType.toUpperCase()));
        }
        ItemMeta fillItemMeta = fillItemStack.getItemMeta();
        fillItemMeta.setDisplayName("");
        fillItemStack.setItemMeta(fillItemMeta);

        for (String string : configMenus.getStringList("menus.clan-top.items.fill.slots")) {
            String[] parts = string.split("-");
            int num1 = Integer.parseInt(parts[0]);
            int num2 = Integer.parseInt(parts[1]);
            if (num1 == 0 && num2 == 0) continue;
            for (int i = num1; i <= num2; i++) {
                inventory.setItem(i, fillItemStack);
            }
        }
    }

    private int getClanSlots() {
        FileConfiguration config = PowerClans.getInstance().getInventoryManager().getConfig();
        int count = 0;
        for (String string : config.getStringList("menus.clan-top.items.item.slots")) {
            String[] parts = string.split("-");
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);
            count += (end - start);
        }
        return count;
    }

    private void changeType(Player player) {
        if (typeMap.get(player.getName()) == null) {
            typeMap.put(player.getName(), "убийствам");
        } else if (typeMap.get(player.getName()).equals("уровням")) {
            typeMap.put(player.getName(), "убийствам");
        } else if (typeMap.get(player.getName()).equals("убийствам")) {
            typeMap.put(player.getName(), "уровням");
        } else {
            typeMap.put(player.getName(), "убийствам");
        }
    }
}
