package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;

import me.katze.powerclans.utility.ColorUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@CommandAlias("clan|clans|powerclans")
public class ClanTop extends BaseCommand {

    @Subcommand("top")
    @CommandPermission("powerclans.top")
    @CommandCompletion("kills/level")
    public void onTop(CommandSender sender, String type) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        // TODO: Доделать
    }
}
