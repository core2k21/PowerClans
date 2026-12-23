package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.inventory.impl.YouClanInventory;
import me.katze.powerclans.utility.StringUtility;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@CommandAlias("clan|clans|powerclans")
public class ClanInfo extends BaseCommand {

    @Subcommand("info")
    @CommandPermission("powerclans.info")
    public void onInfo(CommandSender sender, @Optional String clanName) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (clanName == null || clanName.isEmpty()) {
            clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());
        }

        if (clanName == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        if (!PowerClans.getInstance().getDatabase().clanExists(clanName))  {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("clan-absent"))
                    .replace("{clan}", clanName));
            return;
        }

        YouClanInventory youClanInventory = new YouClanInventory();

        youClanInventory.open(player);
    }
}
