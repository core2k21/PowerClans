package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@CommandAlias("clan|clans|powerclans")
public class ClanMember extends BaseCommand {

    @Subcommand("member")
    @CommandPermission("powerclans.member")
    @CommandCompletion("@players")
    public void onMember(CommandSender sender, String user) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String userClan = PowerClans.getInstance().getDatabase().getUserClan(user);

        if (userClan == null || userClan.isEmpty()) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.player-not-found").replace("{player}", user)));
            return;
        }

        int userDeaths = PowerClans.getInstance().getDatabase().getUserDeaths(user);
        int userKills = PowerClans.getInstance().getDatabase().getUserKills(user);

        for (String string : PowerClans.getInstance().getConfig().getStringList("messages.member")) {
            String replacedString = ColorUtility.getMsg(string)
                    .replace("{clan}", userClan)
                    .replace("{player}", user)
                    .replace("{kills}", String.valueOf(userKills))
                    .replace("{deaths}", String.valueOf(userDeaths));
            player.sendMessage(replacedString);
        }
    }
}
