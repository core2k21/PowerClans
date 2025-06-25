package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.inventory.impl.ClanTopInventory;
import me.katze.powerclans.utility.StringUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

@CommandAlias("clan|clans|powerclans")
public class ClanTop extends BaseCommand {

    @Subcommand("top")
    @CommandPermission("powerclans.top")
    public void onTop(CommandSender sender) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        ClanTopInventory clanTopInventory = new ClanTopInventory();

        clanTopInventory.open(player);
    }
}
