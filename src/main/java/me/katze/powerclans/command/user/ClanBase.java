package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

@CommandAlias("clan|clans|powerclans")
public class ClanBase extends BaseCommand {
    public static Map<String, Long> cooldownMap = new HashMap<>();

    @Subcommand("base")
    @CommandPermission("powerclans.base")
    public void onBase(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getUserClan(player.getName());

        if (PowerClans.getInstance().getDatabase().getClanBase(clanName) == null) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.base-not-found")));
            return;
        }

        player.teleport(PowerClans.getInstance().getDatabase().getClanBase(clanName));
        player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.base-teleport")));
    }
}