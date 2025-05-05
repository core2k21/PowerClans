package me.katze.powerclans.inventory.impl;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.stream.Collectors;

public class YouClanInventory extends AbstractInventory {

    public YouClanInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("menus.you-clan.title")),
                PowerClans.getInstance().getConfig().getInt("menus.you-clan.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {
        FileConfiguration config = PowerClans.getInstance().getConfig();
        String userClan = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        // Заполнители
        ItemStack fillItemStack = new ItemStack(Material.valueOf(config.getString("menus.you-clan.items.fill.type").toUpperCase()));
        ItemMeta fillItemMeta = fillItemStack.getItemMeta();
        fillItemMeta.setDisplayName("");
        fillItemStack.setItemMeta(fillItemMeta);

        for (String string : config.getStringList("menus.you-clan.items.fill.slots")) {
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

        // info
        ItemStack infoItemStack = new ItemStack(Material.valueOf(config.getString("menus.you-clan.items.info.type").toUpperCase()));
        ItemMeta infoItemMeta = infoItemStack.getItemMeta();
        infoItemMeta.setDisplayName(
                StringUtility.getMessage(
                        config.getString("menus.you-clan.items.info.title")
                                .replace("{clan_name}", userClan)
                )
        );

        int level = PowerClans.getInstance().getLevelManager().getClanLevel(userClan);
        int max_balance = PowerClans.getInstance().getLevelManager().getMaxBalance(level);
        long block_breaks = PowerClans.getInstance().getDatabase().getClanBlocksBroken(userClan);
        long block_placed = PowerClans.getInstance().getDatabase().getClanBlocksPlaced(userClan);
        long mob_kills = PowerClans.getInstance().getDatabase().getClanMobKills(userClan);
        int chest_slots = PowerClans.getInstance().getLevelManager().getAvailableChestSlots(userClan);
        double balance_multiplying = PowerClans.getInstance().getLevelManager().getMultiplyingPercent(userClan);

        infoItemMeta.setLore(config.getStringList("menus.you-clan.items.info.lore")
                .stream()
                .map(s -> StringUtility.getMessage(s)
                        .replace("{clan_name}", userClan)
                        .replace("{clan_owner}", PowerClans.getInstance().getDatabase().getClanOwner(userClan))
                        .replace("{clan_members}", PowerClans.getInstance().getDatabase().getClanMembers(userClan).toString())
                        .replace("{clan_kills}", String.valueOf(PowerClans.getInstance().getDatabase().getClanKills(userClan)))
                        .replace("{clan_deaths}", String.valueOf(PowerClans.getInstance().getDatabase().getClanDeaths(userClan)))
                        .replace("{clan_balance}", String.valueOf(PowerClans.getInstance().getDatabase().getClanBalance(userClan)))
                        .replace("{clan_balance_max}", String.valueOf(max_balance))
                        .replace("{breaks_blocks}", String.valueOf(block_breaks))
                        .replace("{placed_blocks}", String.valueOf(block_placed))
                        .replace("{mob_kills}", String.valueOf(mob_kills))
                        .replace("{chest_slots}", String.valueOf(chest_slots))
                        .replace("{balance_multiplying}", String.valueOf(balance_multiplying))
                        .replace("{clan_level}", String.valueOf(level)))
                .collect(Collectors.toList()));
        infoItemStack.setItemMeta(infoItemMeta);

        if (config.getInt("menus.you-clan.items.info.slot") != -1) {
            inventory.setItem(config.getInt("menus.you-clan.items.info.slot"), infoItemStack);
        }

        // chest
        ItemStack chestItemStack = new ItemStack(Material.valueOf(config.getString("menus.you-clan.items.chest.type").toUpperCase()));
        ItemMeta chestItemMeta = chestItemStack.getItemMeta();
        chestItemMeta.setDisplayName(
                StringUtility.getMessage(
                        config.getString("menus.you-clan.items.chest.title"))
        );

        chestItemMeta.setLore(config.getStringList("menus.you-clan.items.chest.lore")
                .stream()
                .map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
        chestItemStack.setItemMeta(chestItemMeta);

        if (config.getInt("menus.you-clan.items.chest.slot") != -1) {
            inventory.setItem(config.getInt("menus.you-clan.items.chest.slot"), chestItemStack);
        }

        // members
        ItemStack membersItemStack = new ItemStack(Material.valueOf(config.getString("menus.you-clan.items.members.type").toUpperCase()));
        ItemMeta membersItemMeta = membersItemStack.getItemMeta();
        membersItemMeta.setDisplayName(
                StringUtility.getMessage(
                        config.getString("menus.you-clan.items.members.title"))
        );

        membersItemMeta.setLore(config.getStringList("menus.you-clan.items.members.lore")
                .stream()
                .map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
        membersItemStack.setItemMeta(membersItemMeta);

        if (config.getInt("menus.you-clan.items.members.slot") != -1) {
            inventory.setItem(config.getInt("menus.you-clan.items.members.slot"), membersItemStack);
        }

        // back
        ItemStack backItemStack = new ItemStack(Material.valueOf(config.getString("menus.you-clan.items.back.type").toUpperCase()));
        ItemMeta backItemMeta = backItemStack.getItemMeta();
        backItemMeta.setDisplayName(
                StringUtility.getMessage(
                        config.getString("menus.you-clan.items.back.title"))
        );

        backItemMeta.setLore(config.getStringList("menus.you-clan.items.back.lore")
                .stream()
                .map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
        backItemStack.setItemMeta(backItemMeta);

        if (config.getInt("menus.you-clan.items.back.slot") != -1) {
            inventory.setItem(config.getInt("menus.you-clan.items.back.slot"), backItemStack);
        }
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (!event.getView().getTitle().equals(
                StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("menus.you-clan.title")))) {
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

        if (displayName.contains(StringUtility.getMessage(
                config.getString("menus.you-clan.items.back.title")))) {
            MainInventory inventory1 = new MainInventory();

            inventory1.open(player);
        } else if (displayName.contains(StringUtility.getMessage(
                config.getString("menus.you-clan.items.members.title")))) {
            MembersInventory membersInventory = new MembersInventory();
            membersInventory.open(player);
        } else if (displayName.contains(StringUtility.getMessage(
                config.getString("menus.you-clan.items.chest.title")))) {
            String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

            Inventory inventory = PowerClans.getInstance().getDatabase().getClanChest(clanName);
            player.openInventory(inventory);
        }
    }
}