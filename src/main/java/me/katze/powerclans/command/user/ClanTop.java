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

        if (type.equalsIgnoreCase("kills")) {

            for (String string : PowerClans.getInstance().getConfig().getStringList("messages.top-kills")) {
                if (string.equalsIgnoreCase("{format}")) {
                    List<String> killsList = PowerClans.getInstance().getDatabase().getClansKills();

                    for (int i = 0; i < 5; i++) {
                        int top = i + 1;

                        if (i >= killsList.size()) {
                            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.top-kills-not-found")
                                    .replace("{top}", String.valueOf(top))));
                            continue;
                        }

                        String clan = killsList.get(i);
                        String owner = PowerClans.getInstance().getDatabase().getClanOwner(clan);
                        int kills = PowerClans.getInstance().getDatabase().getClanKills(clan);
                        int deaths = PowerClans.getInstance().getDatabase().getClanDeaths(clan);
                        int level = PowerClans.getInstance().levelManager.getClanLevel(clan);

                        player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.top-kills-format")
                                .replace("{top}", String.valueOf(top))
                                .replace("{clan_name}", String.valueOf(clan))
                                .replace("{clan_owner}", owner)
                                .replace("{clan_level}", String.valueOf(level))
                                .replace("{clan_kills}", String.valueOf(kills))
                                .replace("{clan_deaths}", String.valueOf(deaths))));
                    }
                }

                String replacedString = string
                        .replace("{format}", "");

                player.sendMessage(ColorUtility.getMsg(replacedString));
            }
        } else if (type.equalsIgnoreCase("level")) {
            for (String string : PowerClans.getInstance().getConfig().getStringList("messages.top-level")) {
                if (string.equalsIgnoreCase("{format}")) {
                    List<String> levelList = PowerClans.getInstance().levelManager.getClansLevel();

                    for (int i = 0; i < 5; i++) {
                        int top = i + 1;

                        if (i >= levelList.size()) {
                            player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.top-level-not-found")
                                    .replace("{clan_top}", String.valueOf(top))));
                            continue;
                        }

                        String clan = levelList.get(i);
                        String owner = PowerClans.getInstance().getDatabase().getClanOwner(clan);
                        int kills = PowerClans.getInstance().getDatabase().getClanKills(clan);
                        int deaths = PowerClans.getInstance().getDatabase().getClanDeaths(clan);
                        int level = PowerClans.getInstance().levelManager.getClanLevel(clan);

                        player.sendMessage(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("messages.top-level-format")
                                .replace("{clan_top}", String.valueOf(top))
                                .replace("{clan_name}", String.valueOf(clan))
                                .replace("{clan_owner}", owner)
                                .replace("{clan_level}", String.valueOf(level))
                                .replace("{clan_kills}", String.valueOf(kills))
                                .replace("{clan_deaths}", String.valueOf(deaths))));
                    }
                }

                String replacedString = string
                        .replace("{format}", "");

                player.sendMessage(ColorUtility.getMsg(replacedString));
            }
        }

        // Мне лень делать другие топы
    }
}
