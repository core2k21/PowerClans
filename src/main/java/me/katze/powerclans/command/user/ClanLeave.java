package me.katze.powerclans.command.user;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.api.event.ClanLeaveEvent;
import me.katze.powerclans.utility.StringUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanLeave extends BaseCommand {

    @Subcommand("leave")
    @CommandPermission("powerclans.leave")
    public void onLeave(CommandSender sender) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) == null) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        String clanName = PowerClans.getInstance().getDatabaseManager().getForceUserClan(player.getName());

        if (PowerClans.getInstance().getDatabase().isClanOwner(player.getName())) {
            player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("you-owner")));
            return;
        }

        PowerClans.getInstance().getDatabase().leaveUser(player.getName());
        
        // Вызываем событие после выхода из клана
        ClanLeaveEvent event = new ClanLeaveEvent(clanName, player);
        Bukkit.getPluginManager().callEvent(event);
        
        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("leave-well").replace("{clan}", clanName)));

        PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " покинул клан " + clanName);
    }
}
