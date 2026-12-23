package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.api.event.ClanDeleteEvent;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanDelete extends BaseCommand {

    @Subcommand("delete|disband")
    @CommandPermission("powerclans.delete")
    @CommandCompletion("accept")
    public void onDelete(CommandSender sender, @Optional String arg) {
        if (!(sender instanceof Player)) return;
        Player player = (Player) sender;
        final PowerClans plugin = PowerClans.getInstance();

        String clanName = plugin.getDatabase().getForceUserClan(player.getName());
        if (clanName == null) {
            player.sendMessage(StringUtility.getMessage(plugin.getLanguageManager().getMessagesConfig().getString("not-clan")));
            return;
        }

        if (!plugin.getDatabase().isClanOwner(player.getName())) {
            player.sendMessage(StringUtility.getMessage(plugin.getLanguageManager().getMessagesConfig().getString("not-leader")));
            return;
        }

        if (!"accept".equalsIgnoreCase(arg)) {
            player.sendMessage(StringUtility.getMessage(plugin.getLanguageManager().getMessagesConfig().getString("delete-usage")));
            return;
        }

        // Вызываем событие перед удалением клана
        ClanDeleteEvent event = new ClanDeleteEvent(clanName, player);
        Bukkit.getPluginManager().callEvent(event);
        
        // Если событие не отменено, продолжаем удаление
        if (event.isCancelled()) {
            return;
        }

        plugin.getDatabase().deleteClan(clanName);
        player.sendMessage(StringUtility.getMessage(
                plugin.getLanguageManager().getMessagesConfig().getString("delete-well").replace("{clan}", clanName)));

        plugin.getLogManager().addLog("Игрок " + player.getName() + " удалил клан " + clanName);

        if (plugin.getConfig().getBoolean("settings.broadcast.delete")) {
            for (String line : plugin.getLanguageManager().getMessagesConfig().getStringList("delete-broadcast")) {
                Bukkit.getServer().broadcastMessage(
                        StringUtility.getMessage(line).replace("{player}", player.getName()).replace("{clan}", clanName));
            }
        }
    }
}
