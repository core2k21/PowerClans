package me.katze.powerclans.inventory.impl;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.utility.HeadUtility;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.stream.Collectors;

public class YouClanInventory extends AbstractInventory {

    public YouClanInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("menus.you-clan.title")),
                PowerClans.getInstance().getInventoryManager().getConfig().getInt("menus.you-clan.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {
        FileConfiguration mainConfig = PowerClans.getInstance().getConfig();
        FileConfiguration menusConfig = PowerClans.getInstance().getInventoryManager().getConfig();
        String userClan = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        // fill
        String fillType = menusConfig.getString("menus.you-clan.items.fill.type").toUpperCase();
        ItemStack fillItemStack = fillType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(fillType.substring(5))
                : new ItemStack(Material.valueOf(fillType.toUpperCase()));
        ItemMeta fillItemMeta = fillItemStack.getItemMeta();
        fillItemMeta.setDisplayName("");
        fillItemStack.setItemMeta(fillItemMeta);

        for (String string : menusConfig.getStringList("menus.you-clan.items.fill.slots")) {
            String[] parts = string.split("-");
            int num1 = Integer.parseInt(parts[0]);
            int num2 = Integer.parseInt(parts[1]);
            if (num1 == 0 && num2 == 0) continue;
            for (int i = num1; i <= num2; i++) {
                inventory.setItem(i, fillItemStack);
            }
        }

        // info
        String infoType = menusConfig.getString("menus.you-clan.items.info.type").toUpperCase();
        ItemStack infoItemStack = infoType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(infoType.substring(5))
                : new ItemStack(Material.valueOf(infoType.toUpperCase()));
        ItemMeta infoItemMeta = infoItemStack.getItemMeta();
        infoItemMeta.addItemFlags(ItemFlag.values());
        infoItemMeta.setDisplayName(StringUtility.getMessage(menusConfig.getString("menus.you-clan.items.info.title").replace("{clan_name}", userClan)));

        int level = PowerClans.getInstance().getLevelManager().getClanLevel(userClan);
        long max_balance = PowerClans.getInstance().getLevelManager().getMaxBalance(level);
        long block_breaks = PowerClans.getInstance().getDatabase().getClanBlocksBroken(userClan);
        long block_placed = PowerClans.getInstance().getDatabase().getClanBlocksPlaced(userClan);
        long mob_kills = PowerClans.getInstance().getDatabase().getClanMobKills(userClan);
        int chest_slots = PowerClans.getInstance().getLevelManager().getAvailableChestSlots(userClan);
        double balance_multiplying = PowerClans.getInstance().getLevelManager().getMultiplyingPercent(userClan);
        int member_count = PowerClans.getInstance().getDatabase().getClanMembers(userClan).toArray().length;
        int max_member_count = PowerClans.getInstance().getLevelManager().getMaxMembers(
                PowerClans.getInstance().getLevelManager().getClanLevel(userClan)
        );

        infoItemMeta.setLore(menusConfig.getStringList("menus.you-clan.items.info.lore").stream()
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
                        .replace("{member_count}", String.valueOf(member_count))
                        .replace("{max_member_count}", String.valueOf(max_member_count))
                        .replace("{balance_multiplying}", String.valueOf(balance_multiplying))
                        .replace("{clan_level}", String.valueOf(level)))
                .collect(Collectors.toList()));
        infoItemStack.setItemMeta(infoItemMeta);
        if (menusConfig.getInt("menus.you-clan.items.info.slot") != -1) {
            inventory.setItem(menusConfig.getInt("menus.you-clan.items.info.slot"), infoItemStack);
        }

        // chest
        String chestType = menusConfig.getString("menus.you-clan.items.chest.type").toUpperCase();
        ItemStack chestItemStack = chestType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(chestType.substring(5))
                : new ItemStack(Material.valueOf(chestType.toUpperCase()));
        ItemMeta chestItemMeta = chestItemStack.getItemMeta();
        chestItemMeta.setDisplayName(StringUtility.getMessage(menusConfig.getString("menus.you-clan.items.chest.title")));
        chestItemMeta.setLore(menusConfig.getStringList("menus.you-clan.items.chest.lore").stream().map(StringUtility::getMessage).collect(Collectors.toList()));
        chestItemStack.setItemMeta(chestItemMeta);
        if (menusConfig.getInt("menus.you-clan.items.chest.slot") != -1) {
            inventory.setItem(menusConfig.getInt("menus.you-clan.items.chest.slot"), chestItemStack);
        }

        // members
        String membersType = menusConfig.getString("menus.you-clan.items.members.type").toUpperCase();
        ItemStack membersItemStack = membersType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(membersType.substring(5))
                : new ItemStack(Material.valueOf(membersType.toUpperCase()));
        ItemMeta membersItemMeta = membersItemStack.getItemMeta();
        membersItemMeta.setDisplayName(StringUtility.getMessage(menusConfig.getString("menus.you-clan.items.members.title")));
        membersItemMeta.setLore(menusConfig.getStringList("menus.you-clan.items.members.lore").stream().map(StringUtility::getMessage).collect(Collectors.toList()));
        membersItemStack.setItemMeta(membersItemMeta);
        if (menusConfig.getInt("menus.you-clan.items.members.slot") != -1) {
            inventory.setItem(menusConfig.getInt("menus.you-clan.items.members.slot"), membersItemStack);
        }

        // back
        String backType = menusConfig.getString("menus.you-clan.items.back.type").toUpperCase();
        ItemStack backItemStack = backType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(backType.substring(5))
                : new ItemStack(Material.valueOf(backType.toUpperCase()));
        ItemMeta backItemMeta = backItemStack.getItemMeta();
        backItemMeta.setDisplayName(StringUtility.getMessage(menusConfig.getString("menus.you-clan.items.back.title")));
        backItemMeta.setLore(menusConfig.getStringList("menus.you-clan.items.back.lore").stream().map(StringUtility::getMessage).collect(Collectors.toList()));
        backItemStack.setItemMeta(backItemMeta);
        if (menusConfig.getInt("menus.you-clan.items.back.slot") != -1) {
            inventory.setItem(menusConfig.getInt("menus.you-clan.items.back.slot"), backItemStack);
        }
    }


    @Override
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (!event.getView().getTitle().equals(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("menus.you-clan.title")))) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();

        if (event.getCurrentItem() == null) {
            return;
        }

        String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
        int slot = event.getSlot();
        FileConfiguration mainConfig = PowerClans.getInstance().getConfig();
        FileConfiguration menusConfig = PowerClans.getInstance().getInventoryManager().getConfig();

        if (displayName == null) {
            return;
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

        if (slot == menusConfig.getInt("menus.you-clan.items.back.slot")) {
            MainInventory inventory1 = new MainInventory();

            inventory1.open(player);
        } else if (slot == menusConfig.getInt("menus.you-clan.items.members.slot")) {
            MembersInventory membersInventory = new MembersInventory();
            membersInventory.open(player);
        } else if (slot == menusConfig.getInt("menus.you-clan.items.chest.slot")) {
            if (!player.hasPermission("powerclans.chest")) {
                return;
            }

            String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

            Inventory inventory = PowerClans.getInstance().getDatabase().getClanChest(clanName);
            player.openInventory(inventory);
        }
    }
}