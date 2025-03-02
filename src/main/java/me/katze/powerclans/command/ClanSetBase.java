package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

@CommandAlias("clan|clans|powerclans")
public class ClanSetBase extends BaseCommand {

    @Subcommand("setbase")
    @CommandPermission("powerclans.setbase")
    public void onSetBase(CommandSender sender) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(
                    ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (!PowerClans.getInstance().getDatabase().isClanOwner(player.getName())) {
            player.sendMessage(
                    ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        Location location = new Location(player.getWorld(), player.getLocation().getX(), player.getLocation().getY(),
                player.getLocation().getZ());

        PowerClans.getInstance().getDatabase().setClanBase(clanName, location);
        player.sendMessage(
                ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.setbase-well")));

        PowerClans.getInstance().getLogManager()
                .addLog("Игрок " + player.getName() + " установил базу для клана " + clanName);
    }
}