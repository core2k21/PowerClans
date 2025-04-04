package me.katze.powerclans.command;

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
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        if (!PowerClans.getInstance().getDatabase().clanExists(clanName))  {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.clan-absent"))
                    .replace("{clan}", clanName));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()).equals(clanName)
        && PowerClans.getInstance().getConfig().getBoolean("menus.use-menus")) {
            YouClanInventory youClanInventory = new YouClanInventory();

            youClanInventory.open(player);
            return;
        }

        int kills = PowerClans.getInstance().getDatabase().getClanKills(clanName);
        int deaths = PowerClans.getInstance().getDatabase().getClanDeaths(clanName);
        int level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);
        int max_balance = PowerClans.getInstance().getConfig().getInt("settings.bank.max-balance");
        boolean pvp = PowerClans.getInstance().getDatabase().getPvp(clanName);
        int balance = PowerClans.getInstance().getDatabase().getClanBalance(clanName);
        int member_count = PowerClans.getInstance().getDatabase().getClanMembers(clanName).toArray().length;
        int max_member_count = PowerClans.getInstance().getLevelManager().getMaxMembers(
                PowerClans.getInstance().getLevelManager().getClanLevel(clanName)
        );
        List members = PowerClans.getInstance().getDatabase().getClanMembers(clanName);
        String owner = PowerClans.getInstance().getDatabase().getClanOwner(clanName);

        for (String string : PowerClans.getInstance().getConfig().getStringList("messages.info")) {
            String replacedString = StringUtility.getMessage(string)
                    .replace("{clan}", clanName)
                    .replace("{level}", String.valueOf(level))
                    .replace("{pvp}", String.valueOf(pvp))
                    .replace("{balance}", String.valueOf(balance))
                    .replace("{max_balance}", String.valueOf(max_balance))
                    .replace("{member_count}", String.valueOf(member_count))
                    .replace("{max_member_count}", String.valueOf(max_member_count))
                    .replace("{members}", String.join(", ", members))
                    .replace("{kills}", String.valueOf(kills))
                    .replace("{deaths}", String.valueOf(deaths))
                    .replace("{owner}", owner);
            player.sendMessage(replacedString);
        }
    }
}
