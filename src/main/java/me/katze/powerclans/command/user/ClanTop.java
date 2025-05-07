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
    @CommandCompletion("kills|level")
    public void onTop(CommandSender sender, @Optional String type) {
        if (!(sender instanceof Player))
            return;
        Player player = (Player) sender;

        if (PowerClans.getInstance().getConfig().getBoolean("menus.use-menus")) {
            ClanTopInventory clanTopInventory = new ClanTopInventory();

            clanTopInventory.open(player);
            return;
        }

        if (type == null || type.isEmpty()) {
            player.sendMessage(
                    StringUtility.getMessage(
                            PowerClans.getInstance().getConfig().getString("messages.top-usage"))
            );
            return;
        }

        if (type.equalsIgnoreCase("kills")) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    List<String> killsList = PowerClans.getInstance().getDatabase().getClansKills();
                    String notFound = PowerClans.getInstance().getConfig().getString("messages.top-kills-not-found");

                    for (int i = 0; i < 5; i++) {
                        int top = i + 1;

                        if (i >= killsList.size()) {
                            Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                                player.sendMessage(
                                        StringUtility.getMessage(notFound.replace("{clan_top}", String.valueOf(top))));
                            });
                            continue;
                        }

                        String clan = killsList.get(i);
                        String owner = PowerClans.getInstance().getDatabase().getClanOwner(clan);
                        int kills = PowerClans.getInstance().getDatabase().getClanKills(clan);
                        int deaths = PowerClans.getInstance().getDatabase().getClanDeaths(clan);
                        int level = PowerClans.getInstance().getLevelManager().getClanLevel(clan);

                        String formattedMessage = PowerClans.getInstance().getConfig()
                                .getString("messages.top-kills-format")
                                .replace("{clan_top}", String.valueOf(top))
                                .replace("{clan_name}", StringUtility
                                        .getMessage(PowerClans.getInstance().getLevelManager().getClanColor(clan) + clan))
                                .replace("{clan_owner}", owner)
                                .replace("{clan_level}", String.valueOf(level))
                                .replace("{clan_kills}", String.valueOf(kills))
                                .replace("{clan_deaths}", String.valueOf(deaths));

                        Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                            player.sendMessage(StringUtility.getMessage(formattedMessage));
                        });
                    }
                }
            }.runTaskAsynchronously(PowerClans.getInstance());
        } else if (type.equalsIgnoreCase("level")) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    List<String> levelList = PowerClans.getInstance().getLevelManager().getClansLevel();
                    String notFound = PowerClans.getInstance().getConfig().getString("messages.top-level-not-found");

                    for (int i = 0; i < 5; i++) {
                        int top = i + 1;

                        if (i >= levelList.size()) {
                            Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                                player.sendMessage(
                                        StringUtility.getMessage(notFound.replace("{clan_top}", String.valueOf(top))));
                            });
                            continue;
                        }

                        String clan = levelList.get(i);
                        String owner = PowerClans.getInstance().getDatabase().getClanOwner(clan);
                        int kills = PowerClans.getInstance().getDatabase().getClanKills(clan);
                        int deaths = PowerClans.getInstance().getDatabase().getClanDeaths(clan);
                        int level = PowerClans.getInstance().getLevelManager().getClanLevel(clan);

                        String formattedMessage = PowerClans.getInstance().getConfig()
                                .getString("messages.top-level-format")
                                .replace("{clan_top}", String.valueOf(top))
                                .replace("{clan_name}", StringUtility
                                        .getMessage(PowerClans.getInstance().getLevelManager().getClanColor(clan) + clan))
                                .replace("{clan_owner}", owner)
                                .replace("{clan_level}", String.valueOf(level))
                                .replace("{clan_kills}", String.valueOf(kills))
                                .replace("{clan_deaths}", String.valueOf(deaths));

                        Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                            player.sendMessage(StringUtility.getMessage(formattedMessage));
                        });
                    }
                }
            }.runTaskAsynchronously(PowerClans.getInstance());
        } else {
            player.sendMessage(
                    StringUtility.getMessage(
                            PowerClans.getInstance().getConfig().getString("messages.top-usage"))
            );
        }

        // Мне лень делать другие топы
    }
}
