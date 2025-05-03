package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanBase extends BaseCommand {

    @Subcommand("base|home")
    @CommandPermission("powerclans.base")
    public void onBase(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (PowerClans.getInstance().getDatabase().getClanBase(clanName) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.base-not-found")));
            return;
        }

        player.teleport(PowerClans.getInstance().getDatabase().getClanBase(clanName));
        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.base-teleport")));
    }
}