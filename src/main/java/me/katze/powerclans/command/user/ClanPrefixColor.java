package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.PreCommand;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.inventory.impl.GlowInventory;
import me.katze.powerclans.inventory.impl.PrefixInventory;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanPrefixColor extends BaseCommand {

    @Subcommand("prefixColor")
    @CommandPermission("powerclans.prefixColor")
    public void onPrefixColor(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return;
        }
        Player player = (Player) sender;

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (clanName == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))
                && !PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName())
                && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.clan-prefix")) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
            return;
        }

        new PrefixInventory().open(player);
    }
}