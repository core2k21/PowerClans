package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

@CommandAlias("clan|clans|powerclans")
public class ClanWithdraw extends BaseCommand {

    @Subcommand("withdraw")
    @CommandPermission("powerclans.withdraw")
    public void onDeposit(CommandSender sender, int count) {
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        int balance = PowerClans.getInstance().getDatabase().getClanBalance(clanName);

        if (count > PowerClans.getInstance().getConfig().getInt("settings.bank.max-action") ||
                count < PowerClans.getInstance().getConfig().getInt("settings.bank.min-action")) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.bank-max-min-action")
                    .replace("{max}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.bank.max-action")))
                    .replace("{min}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.bank.min-action")))));
            return;
        }

        if (PowerClans.getInstance().getDatabase().isClanOwner(player.getName()) != true) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        if (balance < count) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.bank-not-enough-money")));
        } else {
            PowerClans.getInstance().getDatabase().withdrawClan(clanName, count);
            PowerClans.getInstance().getEconomy().depositPlayer(player, count);
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.withdraw").replace("{money}", String.valueOf(count))));

            PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " вывел " + count + " из клана " + clanName);
        }
    }
}