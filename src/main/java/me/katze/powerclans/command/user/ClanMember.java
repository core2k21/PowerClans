package me.katze.powerclans.command.user;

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
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String userClan = PowerClans.getInstance().getDatabase().getForceUserClan(user);

        if (userClan == null || userClan.isEmpty()) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("player-not-found").replace("{player}", user)));
            return;
        }

        int userDeaths = PowerClans.getInstance().getDatabase().getUserDeaths(user);
        int userKills = PowerClans.getInstance().getDatabase().getUserKills(user);
        long block_breaks = PowerClans.getInstance().getDatabase().getUserBlockBreaks(user);
        long block_placed = PowerClans.getInstance().getDatabase().getUserBlockPlaced(user);
        long mob_kills = PowerClans.getInstance().getDatabase().getUserMobKills(user);

        for (String string : PowerClans.getInstance().getLanguageManager().getMessagesConfig().getStringList("member")) {
            String replacedString = StringUtility.getMessage(string)
                    .replace("{clan}", userClan)
                    .replace("{player}", user)
                    .replace("{breaks_blocks}", String.valueOf(block_breaks))
                    .replace("{placed_blocks}", String.valueOf(block_placed))
                    .replace("{mob_kills}", String.valueOf(mob_kills))
                    .replace("{kills}", String.valueOf(userKills))
                    .replace("{deaths}", String.valueOf(userDeaths));
            player.sendMessage(replacedString);
        }
    }
}
