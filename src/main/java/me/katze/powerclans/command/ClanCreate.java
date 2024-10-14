package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanCreate extends BaseCommand {

    @Subcommand("create")
    @CommandPermission("powerclans.create")
    public void onCreate(CommandSender sender, @Optional String clanName, @Optional String clanPrefix) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        int cost = PowerClans.getInstance().getConfig().getInt("settings.clan-cost");

        if (clanName == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-usage")));
            return;
        }

        if (clanPrefix == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-usage")));
            return;
        }

        for (String string : PowerClans.getInstance().getConfig().getStringList("settings.clan-name.bad-words")) {
            if (clanName == string) {
                player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-name-bad-words"))
                        .replace("{word}", string));
                return;
            }
        }

        for (String string : PowerClans.getInstance().getConfig().getStringList("settings.clan-prefix.bad-words")) {
            if (clanPrefix == string) {
                player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-prefix-bad-words"))
                        .replace("{word}", string));
                return;
            }
        }


        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-already")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().clanExists(clanName)) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.clan-exists")
                    .replace("{clan}", clanName)));
            return;
        }
        
        if (clanName.length() > PowerClans.getInstance().getConfig().getInt("settings.clan-name.max")
        || clanName.length() < PowerClans.getInstance().getConfig().getInt("settings.clan-name.min")) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-name-length"))
                    .replace("{max}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-name.max")))
                    .replace("{min}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-name.min"))));
            return;
        }


        if (clanPrefix.length() > PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.max")
                || clanPrefix.length() < PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.min")) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-prefix-length"))
                    .replace("{max}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.max")))
                    .replace("{min}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-prefix.min"))));
            return;
        }

        if (PowerClans.getEconomy().getBalance(player) >= cost) {
            PowerClans.getEconomy().withdrawPlayer(player, cost);
        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-money"))
                    .replace("{money}", String.valueOf(cost)));
            return;
        }

        PowerClans.getInstance().getDatabase().createClan(player.getName(), clanName, clanPrefix);
        player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-well"))
                .replace("{clan}", clanName));

        if (PowerClans.getInstance().getConfig().getBoolean("settings.broadcast.create")) {
            for (String string : PowerClans.getInstance().getConfig().getStringList("messages.create-broadcast")) {
                String replacedString = ColorUtility.getMsg(string).replace("{player}", player.getName())
                        .replace("{clan}", clanName);
                Bukkit.getServer().broadcastMessage(replacedString);
            }
        }
    }
}
