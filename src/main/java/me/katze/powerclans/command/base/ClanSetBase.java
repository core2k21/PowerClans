package me.katze.powerclans.command.base;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanSetBase extends BaseCommand {

    @Subcommand("setbase|sethome")
    @CommandPermission("powerclans.setbase")
    public void onSetBase(CommandSender sender) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        boolean isOwner = PowerClans.getInstance().getDatabase().isClanOwner(player.getName());
        boolean isZam = PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName());

        if (!isOwner && !isZam) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (isZam && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.setbase")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanBase(clanName) != null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager()
                    .getMessagesConfig().getString("setbase-found")));
            return;
        }

        Location location = new Location(player.getWorld(), player.getLocation().getX(), player.getLocation().getY(),
                player.getLocation().getZ());

        PowerClans.getInstance().getDatabase().setClanBase(clanName, location);
        player.sendMessage(
                StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("setbase-well")));

        PowerClans.getInstance().getLogManager()
                .addLog("Игрок " + player.getName() + " установил базу для клана " + clanName);
    }
}
