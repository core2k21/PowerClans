package me.katze.powerclans.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanGlow extends BaseCommand {

    @Subcommand("glow")
    @CommandPermission("powerclans.glow")
    public void onGlow(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if ((!PowerClans.getInstance().getDatabase().isClanOwner(player.getName()))
                && !PowerClans.getInstance().getDatabase().getClanZam(player.getName()).equals(player.getName())) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-leader")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().getClanZam(player.getName()).equals(player.getName())
                && !PowerClans.getInstance().getConfig().getBoolean("settings.ranks.zam.permissions.glow-change")) {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.not-have-zam-perm")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabase().getForceUserClan(player.getName());

        if (PowerClans.getInstance().getDatabase().getGlow(clanName)) {
            PowerClans.getInstance().getDatabase().setGlow(clanName, false);
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.glow-false")));

            PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " выключил Glow в клане " + clanName);
        } else {
            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.glow-true")));
            PowerClans.getInstance().getDatabase().setGlow(clanName, true);

            PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " включил Glow в клане " + clanName);
        }
    }
}

