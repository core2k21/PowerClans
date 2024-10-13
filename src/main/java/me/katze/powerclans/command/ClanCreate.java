package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanCreate extends BaseCommand {

    @Subcommand("create")
    @CommandPermission("powerclans.create")
    public void onCreate(CommandSender sender, @Optional String clanName) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        int cost = PowerClans.getInstance().getConfig().getInt("settings.clan-cost");

        if (clanName == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-name")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-already")));
            return;
        }

        if (PowerClans.getEconomy().getBalance(player) >= cost) {
            PowerClans.getEconomy().withdrawPlayer(player, cost);
        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-money")).replace("{money}", String.valueOf(cost)));
            return;
        }

        PowerClans.getInstance().getDatabase().createClan(player.getName(), clanName);
        player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.create-well")).replace("{clan}", clanName));

        if (PowerClans.getInstance().getConfig().getBoolean("settings.broadcast.create") == true) {
            for (String string : PowerClans.getInstance().getConfig().getStringList("messages.create-broadcast")) {
                String replacedString = ColorUtility.getMsg(string).replace("{player}", player.getName()).replace("{clan}", clanName);
                sender.sendMessage(replacedString);
            }
        }
    }
}
