package me.katze.powerclans.inventory.impl;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.holder.PlayerHolder;
import me.katze.powerclans.inventory.AbstractInventory;
import me.katze.powerclans.utility.ArmorUtility;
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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GlowInventory extends AbstractInventory {
    public GlowInventory() {
        super(
                StringUtility.getMessage(PowerClans.getInstance().getInventoryManager().getConfig().getString("glow.title")),
                PowerClans.getInstance().getInventoryManager().getConfig().getInt("glow.size"),
                InventoryType.CHEST
        );
    }

    @Override
    protected void setup(Player player) {
        FileConfiguration menusConfig = PowerClans.getInstance().getInventoryManager().getConfig();
        List<String> colorList = PowerClans.getInstance().getLanguageManager().getMessagesConfig()
                .getStringList("glow-color-options");
        String userClan = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        List<String> slotsList = menusConfig.getStringList("glow.items.color.slots");

        List<Integer> parsedSlots = new ArrayList<>();
        for (String slotStr : slotsList) {
            slotStr = slotStr.replace(" ", "");
            if (slotStr.contains("-")) {
                String[] range = slotStr.split("-");
                int start = Integer.parseInt(range[0]);
                int end = Integer.parseInt(range[1]);
                for (int i = start; i <= end; i++) {
                    parsedSlots.add(i);
                }
            } else if (slotStr.contains(",")) {
                String[] parts = slotStr.split(",");
                for (String part : parts) {
                    parsedSlots.add(Integer.parseInt(part));
                }
            } else {
                parsedSlots.add(Integer.parseInt(slotStr));
            }
        }

        int slotIndex = 0;
        for (String color : colorList) {
            if (slotIndex >= parsedSlots.size()) break;

            ItemStack colorItemStack = ArmorUtility.createColoredLeatherArmor(
                    ArmorUtility.getColorByName(color.substring(0, 2)),
                    EquipmentSlot.CHEST_PLATE
            );

            ItemMeta colorItemMeta = colorItemStack.getItemMeta();
            colorItemMeta.addItemFlags(ItemFlag.values());
            colorItemMeta.setDisplayName(StringUtility.getMessage(
                    menusConfig.getString("glow.items.color.title")
                            .replace("{color}", color))
            );
            colorItemMeta.setLore(menusConfig.getStringList("glow.items.color.lore")
                    .stream().map(StringUtility::getMessage).collect(Collectors.toList()));

            colorItemStack.setItemMeta(colorItemMeta);

            inventory.setItem(parsedSlots.get(slotIndex), colorItemStack);
            slotIndex++;
        }

        // close
        ItemStack closeItemStack = new ItemStack(Material.valueOf(menusConfig.getString("glow.items.close.type").toUpperCase()));
        ItemMeta closeItemMeta = closeItemStack.getItemMeta();
        closeItemMeta.addItemFlags(ItemFlag.values());
        closeItemMeta.setDisplayName(
                StringUtility.getMessage(
                        menusConfig.getString("glow.items.close.title"))
        );

        closeItemMeta.setLore(menusConfig.getStringList("glow.items.close.lore")
                .stream()
                .map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
        closeItemStack.setItemMeta(closeItemMeta);

        if (menusConfig.getInt("glow.items.close.slot") != -1) {
            inventory.setItem(menusConfig.getInt("glow.items.close.slot"), closeItemStack);
        }

        // reset
        ItemStack resetItemStack = new ItemStack(Material.valueOf(menusConfig.getString("glow.items.reset.type").toUpperCase()));
        ItemMeta resetItemMeta = resetItemStack.getItemMeta();
        resetItemMeta.setDisplayName(
                StringUtility.getMessage(
                        menusConfig.getString("glow.items.reset.title"))
        );

        resetItemMeta.setLore(menusConfig.getStringList("glow.items.reset.lore")
                .stream()
                .map(s -> StringUtility.getMessage(s)).collect(Collectors.toList()));
        resetItemStack.setItemMeta(resetItemMeta);

        if (menusConfig.getInt("glow.items.reset.slot") != -1) {
            inventory.setItem(menusConfig.getInt("glow.items.reset.slot"), resetItemStack);
        }

        // fill
        if (menusConfig.getString("glow.items.fill.type") != null) {
            String fillType = menusConfig.getString("glow.items.fill.type").toUpperCase();
            ItemStack fillItemStack = fillType.toLowerCase().startsWith("head:")
                    ? HeadUtility.getCustomSkull(fillType.substring(5))
                    : new ItemStack(Material.valueOf(fillType.toUpperCase()));
            ItemMeta fillItemMeta = fillItemStack.getItemMeta();
            fillItemMeta.setDisplayName("");
            fillItemStack.setItemMeta(fillItemMeta);

            for (String string : menusConfig.getStringList("glow.items.fill.slots")) {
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
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (!(event.getInventory().getHolder() instanceof GlowInventory)) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        PlayerHolder playerHolder = PowerClans.getInstance().getDatabase().getUserPlayerHolder(player.getName());
        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (event.getCurrentItem() == null) {
            return;
        }

        String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
        int slot = event.getSlot();
        FileConfiguration mainConfig = PowerClans.getInstance().getConfig();
        FileConfiguration menusConfig = PowerClans.getInstance().getInventoryManager().getConfig();
        List<String> colorList = PowerClans.getInstance().getLanguageManager().getMessagesConfig()
                .getStringList("glow-color-options");
        boolean clanGlow = mainConfig.getBoolean("settings.setglow.clan");

        if (displayName == null) {
            return;
        }

        if (clanGlow) {
            if (clanName == null) {
                return;
            }

            boolean isOwner = PowerClans.getInstance().getDatabase().isClanOwner(player.getName());
            boolean isZam = PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName());

            if (!isOwner && !isZam) {
                player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
                return;
            }

            if (isZam && !mainConfig.getBoolean("settings.ranks.zam.permissions.setglow")) {
                player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
                return;
            }
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

        if (slot == menusConfig.getInt("glow.items.close.slot")) {

            player.closeInventory();
        } else if (slot == menusConfig.getInt("glow.items.reset.slot")) {

            if (clanGlow) {
                setGlowForClan(clanName, "none");
            } else {
                playerHolder.setGlowColor("none");
                ArmorUtility.resetArmorPackets(player);
            }
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("glow-reset")));
        } else {
            for (String color : colorList) {
                if (displayName.toLowerCase().contains(color.substring(2).toLowerCase())) {
                    String glowColor = color.substring(0, 2).toLowerCase();
                    if (clanGlow) {
                        setGlowForClan(clanName, glowColor);
                    } else {
                        playerHolder.setGlowColor(glowColor);
                        ArmorUtility.refreshArmorPackets(player);
                    }
                    player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("glow-set")
                                    .replace("{color}", color)));
                    break;
                }
            }
        }
    }

    private void setGlowForClan(String clanName, String color) {
        List<String> members = PowerClans.getInstance().getDatabase().getClanMembers(clanName);
        if (members == null) {
            return;
        }

        for (String member : members) {
            PowerClans.getInstance().getDatabase().setGlowColor(member, color);
            Player onlineMember = Bukkit.getPlayerExact(member);
            if (onlineMember != null) {
                ArmorUtility.refreshArmorPackets(onlineMember);
            }
        }
    }
}
