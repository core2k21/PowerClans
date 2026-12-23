package me.katze.powerclans.command.balance;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanBalance extends BaseCommand {

    @Subcommand("balance|money")
    @CommandPermission("powerclans.balance")
    public void onBalance(CommandSender sender) {
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());
        long balance = PowerClans.getInstance().getDatabase().getClanBalance(clanName);

        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("balance"))
                .replace("{money}", String.valueOf(balance))
                .replace("{percent}", String.valueOf(PowerClans.getInstance().getLevelManager().getMultiplying(PowerClans.getInstance().getLevelManager().getClanLevel(clanName)))));
    }
}