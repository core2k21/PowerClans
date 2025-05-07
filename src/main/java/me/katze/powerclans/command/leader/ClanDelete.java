package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.StringUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanDelete extends BaseCommand {

    @Subcommand("delete|disband")
    @CommandPermission("powerclans.delete")
    @CommandCompletion("accept")
    public void onDelete(CommandSender sender, @Optional String arg) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (!PowerClans.getInstance().getDatabase().isClanOwner(player.getName())) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        if (arg == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.delete-usage")));
            return;
        }

        if (!arg.equalsIgnoreCase("accept")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.delete-usage")));
            return;
        }

        PowerClans.getInstance().getDatabase().deleteClan(clanName);
        player.sendMessage(StringUtility.getMessage(
                PowerClans.getInstance().getConfig().getString("messages.delete-well").replace("{clan}", clanName)));

        PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " удалил клан " + clanName);

        if (PowerClans.getInstance().getConfig().getBoolean("settings.broadcast.delete") == true) {
            for (String string : PowerClans.getInstance().getConfig().getStringList("messages.delete-broadcast")) {
                String replacedString = StringUtility.getMessage(string).replace("{player}", player.getName())
                        .replace("{clan}", clanName);
                Bukkit.getServer().broadcastMessage(replacedString);
            }
        }
    }
}
