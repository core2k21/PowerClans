package me.katze.powerclans.command.balance;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanWithdraw extends BaseCommand {

    @Subcommand("withdraw")
    @CommandPermission("powerclans.withdraw")
    public void onDeposit(CommandSender sender, int count) {
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        long balance = PowerClans.getInstance().getDatabase().getClanBalance(clanName);

        if (count > PowerClans.getInstance().getConfig().getInt("settings.bank.max-action") ||
                count < PowerClans.getInstance().getConfig().getInt("settings.bank.min-action")) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("bank-max-min-action")
                    .replace("{max}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.bank.max-action")))
                    .replace("{min}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.bank.min-action")))));
            return;
        }

        boolean isOwner = PowerClans.getInstance().getDatabase().isClanOwner(player.getName());
        boolean isZam = PowerClans.getInstance().getDatabase().getClanZam(clanName).equals(player.getName());

        if (!isOwner && !isZam) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (isZam && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.withdraw")) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-have-zam-perm")));
            return;
        }

        if (balance < count) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("bank-not-enough-money")));
        } else {
            PowerClans.getInstance().getDatabase().withdrawClan(clanName, count);
            PowerClans.getInstance().getEconomy().depositPlayer(player, count);
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("withdraw").replace("{money}", String.valueOf(count))));

            PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " вывел " + count + " из клана " + clanName);
        }
    }
}
