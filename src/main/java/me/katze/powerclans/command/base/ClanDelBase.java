package me.katze.powerclans.command.base;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanDelBase extends BaseCommand {

    @Subcommand("delbase|delhome")
    @CommandPermission("powerclans.delbase")
    public void onDelBase(CommandSender sender) {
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

        if (isZam && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.delbase")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanBase(clanName) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("base-not-found")));
            return;
        }

        PowerClans.getInstance().getDatabase().delClanBase(clanName);
        player.sendMessage(
                StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("delbase-well")));

        PowerClans.getInstance().getLogManager()
                .addLog("Игрок " + player.getName() + " удалил базу для клана " + clanName);
    }
}
