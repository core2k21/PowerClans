package me.katze.powerclans.command;
import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.manager.MenuManager;
import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.data.Powerable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.List;

@CommandAlias("clan|clans|powerclans")
public class ClanPrefix extends BaseCommand {

    @Subcommand("prefix")
    @CommandPermission("powerclans.prefix")
    public void onPrefix(CommandSender sender, String subCommand, String text) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (subCommand.isEmpty() || subCommand == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.prefix-usage")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getUserClan(player.getName());

        if (PowerClans.getInstance().getDatabase().isClanOwner(player.getName()) != true) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        text = ColorUtility.removeColor(text);

        if (subCommand.contains("set")) {
            if (text == null) {
                player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.prefix-usage"))
                        .replace("{prefix}", PowerClans.getInstance().getDatabase().getPrefix(clanName)));
                return;
            }

            if (text.length() > PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.max")
                    || text.length() < PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.min")) {
                player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-prefix-length"))
                        .replace("{max}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.max")))
                        .replace("{min}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.min"))));
                return;
            }

            for (String string : PowerClans.getInstance().getConfig().getStringList("settings.clan-prefix.bad-words")) {
                if (text == string) {
                    player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-prefix-bad-words"))
                            .replace("{word}", string));
                    return;
                }
            }

            PowerClans.getInstance().getDatabase().setPrefix(clanName, text);
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.prefix-set"))
                    .replace("{prefix}", text));
        } else if (subCommand.contains("reset")) {
            PowerClans.getInstance().getDatabase().resetPrefix(clanName);
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.prefix-reset"))
                    .replace("{prefix}", PowerClans.getInstance().getDatabase().getPrefix(clanName)));
        } else if (subCommand.contains("color")) {
            String white = PowerClans.getInstance().getConfig().getString("settings.colors.color.white");
            String gray = PowerClans.getInstance().getConfig().getString("settings.colors.color.gray");
            String orange = PowerClans.getInstance().getConfig().getString("settings.colors.color.orange");
            String yellow = PowerClans.getInstance().getConfig().getString("settings.colors.color.yellow");
            String red = PowerClans.getInstance().getConfig().getString("settings.colors.color.red");
            String purple = PowerClans.getInstance().getConfig().getString("settings.colors.color.purple");
            String aqua = PowerClans.getInstance().getConfig().getString("settings.colors.color.aqua");
            String green = PowerClans.getInstance().getConfig().getString("settings.colors.color.green");
            String blue = PowerClans.getInstance().getConfig().getString("settings.colors.color.blue");

            String lore = PowerClans.getInstance().getConfig().getString("settings.colors.lore");

            MenuManager menu = new MenuManager(PowerClans.getInstance().getConfig().getString("settings.colors.title"), 8, new MenuManager.OptionClickEventHandler() {
                @Override
                public void onOptionClick(MenuManager.OptionClickEvent e) {
                    String itemName = e.getName();

                    if (itemName.contains(white)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&f");
                    } else if (itemName.contains(orange)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&6");
                    } else if (itemName.contains(yellow)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&e");
                    } else if (itemName.contains(red)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&c");
                    } else if (itemName.contains(purple)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&d");
                    } else if (itemName.contains(aqua)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&b");
                    } else if (itemName.contains(green)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&a");
                    } else if (itemName.contains(blue)) {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&9");
                    } else {
                        PowerClans.getInstance().getDatabase().setPrefix(clanName, "&7");

                    }
                }
            }, PowerClans.getInstance())
                    .setOption(8, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(white), ColorUtility.getMsg(lore))
                    .setOption(0, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(gray), ColorUtility.getMsg(lore))
                    .setOption(6, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(orange), ColorUtility.getMsg(lore))
                    .setOption(5, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(yellow), ColorUtility.getMsg(lore))
                    .setOption(4, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(red), ColorUtility.getMsg(lore))
                    .setOption(3, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(purple), ColorUtility.getMsg(lore))
                    .setOption(2, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(aqua), ColorUtility.getMsg(lore))
                    .setOption(1, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(green), ColorUtility.getMsg(lore))
                    .setOption(7, new ItemStack(Material.PAPER, 1), ColorUtility.getMsg(blue), ColorUtility.getMsg(lore));
            menu.open(player);

        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.prefix-usage"))
                    .replace("{prefix}", PowerClans.getInstance().getDatabase().getPrefix(clanName)));
        }
    }
}
