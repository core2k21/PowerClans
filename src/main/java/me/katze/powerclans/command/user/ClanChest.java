package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

@CommandAlias("clan|clans|powerclans")
public class ClanChest extends BaseCommand {

    @Subcommand("chest")
    @CommandPermission("powerclans.chest")
    public void onChest(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) != null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("chest-well")));

            String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

            Inventory inventory = PowerClans.getInstance().getDatabase().getClanChest(clanName);
            player.openInventory(inventory);

        } else {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
        }
    }
}
