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
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.stream.Collectors;

public class MainInventory extends AbstractInventory {

    public MainInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("menus.main.title")),
                PowerClans.getInstance().getInventoryManager().getConfig().getInt("menus.main.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {
        FileConfiguration config = PowerClans.getInstance().getInventoryManager().getConfig();

        // fill
        String fillType = config.getString("menus.main.items.fill.type").toUpperCase();
        ItemStack fillItemStack = fillType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(fillType.substring(5))
                : new ItemStack(Material.valueOf(fillType.toUpperCase()));
        ItemMeta fillItemMeta = fillItemStack.getItemMeta();
        fillItemMeta.addItemFlags(ItemFlag.values());
        fillItemMeta.setDisplayName("");
        fillItemStack.setItemMeta(fillItemMeta);

        for (String string : config.getStringList("menus.main.items.fill.slots")) {
            String[] parts = string.split("-");
            int num1 = Integer.parseInt(parts[0]);
            int num2 = Integer.parseInt(parts[1]);

            if (num1 == 0 && num2 == 0) continue;

            for (int i = num1; i <= num2; i++) {
                inventory.setItem(i, fillItemStack);
            }
        }

        // you-clan
        String youClanType = config.getString("menus.main.items.you-clan.type").toUpperCase();
        ItemStack youClanItemStack = youClanType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(youClanType.substring(5))
                : new ItemStack(Material.valueOf(youClanType.toUpperCase()));
        ItemMeta youClanItemMeta = youClanItemStack.getItemMeta();
        youClanItemMeta.addItemFlags(ItemFlag.values());

        youClanItemMeta.setDisplayName(StringUtility.getMessage(config.getString("menus.main.items.you-clan.title")));
        youClanItemMeta.setLore(config.getStringList("menus.main.items.you-clan.lore").stream()
                .map(StringUtility::getMessage).collect(Collectors.toList()));
        youClanItemStack.setItemMeta(youClanItemMeta);

        if (config.getInt("menus.main.items.you-clan.slot") != -1) {
            inventory.setItem(config.getInt("menus.main.items.you-clan.slot"), youClanItemStack);
        }

        // clan-top
        String clanTopType = config.getString("menus.main.items.clan-top.type").toUpperCase();
        ItemStack clanTopItemStack = clanTopType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(clanTopType.substring(5))
                : new ItemStack(Material.valueOf(clanTopType.toUpperCase()));
        ItemMeta clanTopItemMeta = clanTopItemStack.getItemMeta();
        clanTopItemMeta.setDisplayName(StringUtility.getMessage(config.getString("menus.main.items.clan-top.title")));
        clanTopItemMeta.setLore(config.getStringList("menus.main.items.clan-top.lore").stream()
                .map(StringUtility::getMessage).collect(Collectors.toList()));
        clanTopItemStack.setItemMeta(clanTopItemMeta);

        if (config.getInt("menus.main.items.clan-top.slot") != -1) {
            inventory.setItem(config.getInt("menus.main.items.clan-top.slot"), clanTopItemStack);
        }

        // close
        String closeType = config.getString("menus.main.items.close.type").toUpperCase();
        ItemStack closeItemStack = closeType.toLowerCase().startsWith("head:")
                ? HeadUtility.getCustomSkull(closeType.substring(5))
                : new ItemStack(Material.valueOf(closeType.toUpperCase()));
        ItemMeta closeItemMeta = closeItemStack.getItemMeta();
        closeItemMeta.setDisplayName(StringUtility.getMessage(config.getString("menus.main.items.close.title")));
        closeItemMeta.setLore(config.getStringList("menus.main.items.close.lore").stream()
                .map(StringUtility::getMessage).collect(Collectors.toList()));
        closeItemStack.setItemMeta(closeItemMeta);

        if (config.getInt("menus.main.items.close.slot") != -1) {
            inventory.setItem(config.getInt("menus.main.items.close.slot"), closeItemStack);
        }
    }


    @Override
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (!event.getView().getTitle().equals(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("menus.main.title")))) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();

        if (event.getCurrentItem() == null) {
            return;
        }

        String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
        FileConfiguration mainConfig = PowerClans.getInstance().getConfig();
        FileConfiguration menusConfig = PowerClans.getInstance().getInventoryManager().getConfig();
        int slot = event.getSlot();

        if (displayName == null) {
            return;
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

        if (slot == menusConfig.getInt("menus.main.items.clan-top.slot")) {
            ClanTopInventory clanTopInventory = new ClanTopInventory();

            clanTopInventory.open(player);
        } else if (slot == menusConfig.getInt("menus.main.items.you-clan.slot")) {
            if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) != null) {
                YouClanInventory youClanInventory = new YouClanInventory();
                youClanInventory.open(player);
            } else {
                player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
                player.closeInventory();
            }
        } else if (slot == menusConfig.getInt("menus.main.items.close.slot")) {
            player.closeInventory();
        }
    }
}
