package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanChest extends BaseCommand {

    @Subcommand("chest")
    @CommandPermission("powerclans.chest")
    public void onChest(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.chest-well")));
        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
        }
    }
}
