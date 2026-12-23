package me.katze.powerclans.command.leader;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.api.event.ClanCreateEvent;
import me.katze.powerclans.utility.StringUtility;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("clan|clans|powerclans")
public class ClanCreate extends BaseCommand {

    @Subcommand("create")
    @CommandPermission("powerclans.create")
    public void onCreate(CommandSender sender, String clanName) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        int cost = PowerClans.getInstance().getConfig().getInt("settings.clan-cost");

        boolean allowCyrillic = PowerClans.getInstance().getConfig().getBoolean("settings.clan-name.allow-cyrillic");
        String clanNamePattern = allowCyrillic ? "^[a-zA-Z0-9_\\p{IsCyrillic}]+$" : "^[a-zA-Z0-9_]+$";
        if (!clanName.matches(clanNamePattern)) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("name-not-valid")));
            return;
        }

        for (String string : PowerClans.getInstance().NAME_BAD_WORDS) {
            if (clanName.equalsIgnoreCase(string)) {
                player.sendMessage(StringUtility
                        .getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("create-name-bad-words"))
                        .replace("{word}", string));
                return;
            }
        }

        if (PowerClans.getInstance().getDatabase().getForceUserClan(player.getName()) != null) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("already-clan")));
            return;
        }

        if (PowerClans.getInstance().getDatabase().clanExists(clanName)) {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("clan-exists")
                            .replace("{clan}", clanName)));
            return;
        }

        if (clanName.length() > PowerClans.getInstance().getConfig().getInt("settings.clan-name.max")
                || clanName.length() < PowerClans.getInstance().getConfig().getInt("settings.clan-name.min")) {
            player.sendMessage(StringUtility
                    .getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("create-name-length"))
                    .replace("{max}",
                            String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-name.max")))
                    .replace("{min}",
                            String.valueOf(PowerClans.getInstance().getConfig().getInt("settings.clan-name.min"))));
            return;
        }

        if (PowerClans.getInstance().getEconomy().getBalance(player) >= cost) {
            PowerClans.getInstance().getEconomy().withdrawPlayer(player, cost);
        } else {
            player.sendMessage(
                    StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("not-enough-money"))
                            .replace("{money}", String.valueOf(cost)));
            return;
        }

        PowerClans.getInstance().getDatabase().createClan(player.getName(), clanName);
        
        // Вызываем событие после создания клана
        ClanCreateEvent event = new ClanCreateEvent(clanName, player);
        Bukkit.getPluginManager().callEvent(event);
        
        player.sendMessage(StringUtility.getMessage(PowerClans.getInstance().getLanguageManager().getMessagesConfig().getString("create-well"))
                .replace("{clan}", clanName));

        PowerClans.getInstance().getLogManager().addLog("Игрок " + player.getName() + " создал клан " + clanName);

        if (PowerClans.getInstance().getConfig().getBoolean("settings.broadcast.create")) {
            for (String string : PowerClans.getInstance().getLanguageManager().getMessagesConfig().getStringList("create-broadcast")) {
                String replacedString = StringUtility.getMessage(string).replace("{player}", player.getName())
                        .replace("{clan}", clanName);
                Bukkit.getServer().broadcastMessage(replacedString);
            }
        }
    }
}
