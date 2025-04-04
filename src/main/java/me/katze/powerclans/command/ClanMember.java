package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.StringUtility;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanMember extends BaseCommand {

    @Subcommand("member")
    @CommandCompletion("@players")
    @CommandPermission("powerclans.member")
    public void onMember(CommandSender sender, String user) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String userClan = PowerClans.getInstance().getDatabase().getForceUserClan(user);

        if (userClan == null || userClan.isEmpty()) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.player-not-found").replace("{player}", user)));
            return;
        }

        int userDeaths = PowerClans.getInstance().getDatabase().getUserDeaths(user);
        int userKills = PowerClans.getInstance().getDatabase().getUserKills(user);

        for (String string : PowerClans.getInstance().getConfig().getStringList("messages.member")) {
            String replacedString = StringUtility.getMessage(string)
                    .replace("{clan}", userClan)
                    .replace("{player}", user)
                    .replace("{kills}", String.valueOf(userKills))
                    .replace("{deaths}", String.valueOf(userDeaths));
            player.sendMessage(replacedString);
        }
    }
}
