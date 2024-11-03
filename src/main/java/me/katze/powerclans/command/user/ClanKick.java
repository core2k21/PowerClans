package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanKick extends BaseCommand {

    @Subcommand("kick")
    @CommandCompletion("@players")
    @CommandPermission("powerclans.kick")
    public void onKick(CommandSender sender, String clanMember) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().isClanOwner(player.getName()) == false) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getUserClan(player.getName());

        if (player.getName() == clanMember) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.player-myself")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getUserClan(clanMember) == clanName) {
            PowerClans.getInstance().getDatabase().leaveUser(clanMember);
            Bukkit.getPlayer(clanMember).sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.kick-notify").replace("{clan}", clanName)));
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.kick-well").replace("{player}", clanMember)));
        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.kick-not-member").replace("{player}", clanMember)));

        }
    }
}
