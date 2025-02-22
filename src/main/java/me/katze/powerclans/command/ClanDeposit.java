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
public class ClanDeposit extends BaseCommand {

    @Subcommand("deposit")
    @CommandPermission("powerclans.deposit")
    public void onDeposit(CommandSender sender, int count) {
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (count > PowerClans.getInstance().getConfig().getInt("settings.bank.max-action") ||
                count < PowerClans.getInstance().getConfig().getInt("settings.bank.min-action")) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.bank-max-min-action")
                    .replace("{max}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.bank.max-action")))
                    .replace("{min}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.bank.min-action")))));
            return;
        }

        int balance = PowerClans.getInstance().getDatabase().getClanBalance(clanName);
        int general = balance + count;

        if (general > PowerClans.getInstance().getLevelManager().getMaxBalance(PowerClans.getInstance().getLevelManager().getClanLevel(clanName))) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.bank-max-balance"))
                    .replace("{max}", String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.bank.max-balance"))));
            return;
        }

        if (PowerClans.getInstance().getEconomy().getBalance(player) >= count) {
            PowerClans.getInstance().getDatabase().depositClan(clanName, count);
            PowerClans.getInstance().getEconomy().withdrawPlayer(player, count);
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.deposit").replace("{money}", String.valueOf(count))));

            PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " положил " + count + " в клан " + clanName);
        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-enough-money"))
                    .replace("{money}", String.valueOf(count)));
        }
    }
}