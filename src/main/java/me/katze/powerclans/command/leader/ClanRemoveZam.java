package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanRemoveZam extends BaseCommand {

    @Subcommand("removeZam")
    @CommandPermission("powerclans.removeZam")
    public void onRemoveZam(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        PowerClans.getInstance().getDatabase().removeZam(clanName);

        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("zam-remove")));
    }
}
