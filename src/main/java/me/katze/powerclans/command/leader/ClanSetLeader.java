package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanSetLeader extends BaseCommand {

    @CommandCompletion("@players")
    @Subcommand("setLeader|setOwner")
    @CommandPermission("powerclans.setLeader")
    public void onSetLeader(CommandSender sender, String nOwner) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        if (!PowerClans.getInstance().getDatabase().isClanOwner(player.getName())) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (nOwner == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("set-leader-arg")));
            return;
        }

        if (nOwner.equals(player.getName())) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("player-myself")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());
        String argClan = PowerClans.getInstance().getDatabase().getForceUserClan(nOwner);

        if (argClan == null || !argClan.equalsIgnoreCase(clanName)) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("set-leader-in-clan")));
            return;
        }

        PowerClans.getInstance().getDatabase().setClanOwner(clanName, nOwner);

        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("set-leader-set")
                .replace("{player}", nOwner)));

    }
}
