package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.StringUtility;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanPvP extends BaseCommand {

    @Subcommand("pvp")
    @CommandPermission("powerclans.pvp")
    public void onPvP(CommandSender sender) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))
                && !PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())
                && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.pvp-change")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getPvp(clanName)) {
            PowerClans.getInstance().getDatabase().setPvp(clanName, false);
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("pvp-false")));

            PowerClans.getInstance().getLogManager()
                    .addLog("Игрок " + player.getName() + " выключил PvP в клане " + clanName);
        } else {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("pvp-true")));
            PowerClans.getInstance().getDatabase().setPvp(clanName, true);

            PowerClans.getInstance().getLogManager()
                    .addLog("Игрок " + player.getName() + " включил PvP в клане " + clanName);
        }
    }
}
