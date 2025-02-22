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
public class ClanBalance extends BaseCommand {

    @Subcommand("balance")
    @CommandPermission("powerclans.balance")
    public void onBalance(CommandSender sender) {
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());
        int balance = PowerClans.getInstance().getDatabase().getClanBalance(clanName);

        player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.balance"))
                .replace("{money}", String.valueOf(balance))
                .replace("{percent}", String.valueOf(PowerClans.getInstance().getLevelManager().getMultiplying(PowerClans.getInstance().getLevelManager().getClanLevel(clanName)))));
    }
}