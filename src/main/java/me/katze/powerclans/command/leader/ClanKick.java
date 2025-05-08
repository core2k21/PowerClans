package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.StringUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanKick extends BaseCommand {

    @Subcommand("kick")
    @CommandCompletion("@players")
    @CommandPermission("powerclans.kick")
    public void onKick(CommandSender sender, String member) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))
                && !PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())
                && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.kick")) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-have-zam-perm")));
            return;
        }

        if (player.getName().equalsIgnoreCase(member)) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.player-myself")));
            return;
        }

        String userClan = PowerClans.getInstance().getDatabaseManager().getForceUserClan(member);

        if (userClan == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.kick-not-member").replace("{player}", member)));
            return;
        }

        if (userClan.equalsIgnoreCase(clanName)) {
            PowerClans.getInstance().getDatabaseManager().leaveUser(member);

            Player bukkitMember = Bukkit.getPlayer(member);

            if (bukkitMember != null) {
                bukkitMember.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.kick-notify").replace("{clan}", clanName)));
            }

            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.kick-well").replace("{player}", member)));

            PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " кикнул игрока " + member + " из клана " + clanName);
        } else {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.kick-not-member").replace("{player}", member)));
        }
    }
}
