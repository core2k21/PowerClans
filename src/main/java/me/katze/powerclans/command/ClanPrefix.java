package me.katze.powerclans.command;
import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collections;
import java.util.List;

@CommandAlias("clan|clans|powerclans")
public class ClanPrefix extends BaseCommand {

    // TODO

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
            openMenu(player, clanName);
        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.prefix-usage"))
                    .replace("{prefix}", PowerClans.getInstance().getDatabase().getPrefix(clanName)));
        }
    }
    // TODO:
    public void openMenu(Player player, String clanName) {
        Inventory inventory = Bukkit.createInventory(null, 54, (ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.prefix-title"))));

        player.openInventory(inventory);
    }
}
