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
public class ClanSetZam extends BaseCommand {

    @CommandCompletion("@players")
    @Subcommand("setZam")
    @CommandPermission("powerclans.setZam")
    public void onSetZam(CommandSender sender, String zam) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (zam == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("zam-arg")));
            return;
        }

        if (zam.equals(player.getName())) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("player-myself")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        PowerClans.getInstance().getDatabase().setClanZam(clanName, zam);

        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("zam-set")
                .replace("{player}", zam)));

    }
}
