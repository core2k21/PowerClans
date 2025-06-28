package me.katze.powerclans.inventory.impl;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.manager.LevelManager;
import me.katze.powerclans.utility.HeadUtility;
import me.katze.powerclans.utility.InventoryUtility;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.stream.Collectors;

public class PrefixInventory extends AbstractInventory {
    public PrefixInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("menus.prefix.title")),
                PowerClans.getInstance().getInventoryManager().getConfig().getInt("menus.prefix.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {
        PowerClans plugin = PowerClans.getInstance();
        FileConfiguration menusConfig = plugin.getInventoryManager().getConfig();
        String userClan = plugin.getDatabase().getForceUserClan(player.getName());

        List<String> slotsList = menusConfig.getStringList("menus.prefix.items.color.slots");
        List<Integer> parsedSlots = new ArrayList<>();
        for (String slotStr : slotsList) {
            slotStr = slotStr.replace(" ", "");
            if (slotStr.contains("-")) {
                String[] range = slotStr.split("-");
                int start = Integer.parseInt(range[0]);
                int end = Integer.parseInt(range[1]);
                for (int i = start; i <= end; i++) parsedSlots.add(i);
            } else if (slotStr.contains(",")) {
                String[] parts = slotStr.split(",");
                for (String part : parts) parsedSlots.add(Integer.parseInt(part));
            } else {
                parsedSlots.add(Integer.parseInt(slotStr));
            }
        }

        LevelManager levelManager = plugin.getLevelManager();
        int clanLevel = levelManager.getClanLevel(userClan);
        Map<String, Integer> colorToLevel = levelManager.getAllColorToRequiredLevel();
        NamespacedKey key = new NamespacedKey(plugin, "prefix_color");

        // Сортируем цвета по requiredLevel
        List<Map.Entry<String, Integer>> sortedColors = colorToLevel.entrySet().stream()
                .sorted(Comparator.comparingInt(Map.Entry::getValue))
                .collect(Collectors.toList());

        int slotIndex = 0;
        for (Map.Entry<String, Integer> entry : sortedColors) {
            if (slotIndex >= parsedSlots.size()) break;

            String color = entry.getKey();
            int requiredLevel = entry.getValue();
            boolean isAvailable = clanLevel >= requiredLevel;

            ItemStack colorItemStack = InventoryUtility.getWoolByColor(color);
            if (colorItemStack == null) {
                continue;
            }

            ItemMeta colorItemMeta = colorItemStack.getItemMeta();

            String titlePath = isAvailable ? "menus.prefix.items.color.available.title" : "menus.prefix.items.color.unavailable.title";
            String lorePath = isAvailable ? "menus.prefix.items.color.available.lore" : "menus.prefix.items.color.unavailable.lore";

            String title = menusConfig.getString(titlePath)
                    .replace("{color}", StringUtility.getHexCodeByName(color) + color);
            colorItemMeta.setDisplayName(StringUtility.getMessage(title));

            List<String> loreTemplate = menusConfig.getStringList(lorePath);
            List<String> lore = new ArrayList<>();
            for (String line : loreTemplate) {
                lore.add(StringUtility.getMessage(line
                        .replace("{color}", color)
                        .replace("{level}", String.valueOf(requiredLevel))
                ));
            }
            colorItemMeta.setLore(lore);
            for (ItemFlag flag : ItemFlag.values()) colorItemMeta.addItemFlags(flag);

            colorItemMeta.getPersistentDataContainer().set(key, PersistentDataType.STRING, color);
            colorItemStack.setItemMeta(colorItemMeta);
            inventory.setItem(parsedSlots.get(slotIndex), colorItemStack);
            slotIndex++;
        }

        ItemStack closeItemStack = new ItemStack(Material.valueOf(menusConfig.getString("menus.prefix.items.close.type").toUpperCase()));
        ItemMeta closeItemMeta = closeItemStack.getItemMeta();
        closeItemMeta.setDisplayName(StringUtility.getMessage(menusConfig.getString("menus.prefix.items.close.title")));
        closeItemMeta.setLore(menusConfig.getStringList("menus.prefix.items.close.lore")
                .stream().map(StringUtility::getMessage).collect(Collectors.toList()));
        closeItemStack.setItemMeta(closeItemMeta);

        int closeSlot = menusConfig.getInt("menus.prefix.items.close.slot");
        if (closeSlot != -1) inventory.setItem(closeSlot, closeItemStack);

        // fill
        if (menusConfig.getString("menus.prefix.items.fill.type") != null) {
            String fillType = menusConfig.getString("menus.prefix.items.fill.type").toUpperCase();
            ItemStack fillItemStack = fillType.toLowerCase().startsWith("head:")
                    ? HeadUtility.getCustomSkull(fillType.substring(5))
                    : new ItemStack(Material.valueOf(fillType.toUpperCase()));
            ItemMeta fillItemMeta = fillItemStack.getItemMeta();
            fillItemMeta.setDisplayName("");
            fillItemStack.setItemMeta(fillItemMeta);

            for (String string : menusConfig.getStringList("menus.prefix.items.fill.slots")) {
                String[] parts = string.split("-");
                int num1 = Integer.parseInt(parts[0]);
                int num2 = Integer.parseInt(parts[1]);

                if (num1 == 0 && num2 == 0) continue;

                for (int i = num1; i <= num2; i++) {
                    inventory.setItem(i, fillItemStack);
                }
            }
        }
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        FileConfiguration menusConfig = PowerClans.getInstance().getInventoryManager().getConfig();
        String menuTitle = StringUtility.getMessage(menusConfig.getString("menus.prefix.title"));
        if (!event.getView().getTitle().equals(menuTitle)) return;
        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta()) return;
        ItemMeta meta = clickedItem.getItemMeta();
        if (meta.getDisplayName() == null) return;

        int slot = event.getSlot();
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f);

        int closeSlot = menusConfig.getInt("menus.prefix.items.close.slot");
        if (slot == closeSlot) {
            player.closeInventory();
            return;
        }

        NamespacedKey key = new NamespacedKey(PowerClans.getInstance(), "prefix_color");
        String color = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (color == null) return;

        String userClan = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());
        if (userClan == null || userClan.isEmpty()) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        int clanLevel = PowerClans.getInstance().getLevelManager().getClanLevel(userClan);
        int requiredLevel = PowerClans.getInstance().getLevelManager().getAllColorToRequiredLevel()
                .getOrDefault(color.toUpperCase(), Integer.MAX_VALUE);
        if (clanLevel < requiredLevel) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.prefix-color-unavailable")));
            return;
        }

        PowerClans.getInstance().getDatabase().setClanColorPrefix(userClan, color);
        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.prefix-color-set")
                .replace("{color}", StringUtility.getHexCodeByName(color) + color)));
        new PrefixInventory().open(player);
    }
}