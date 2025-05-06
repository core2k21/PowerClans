package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.List;

public class LevelListener implements Listener {

    @EventHandler
    public void on(PlayerDeathEvent event) {

        Player target = event.getEntity().getPlayer();

        Player killer = event.getEntity().getKiller();

        if (target instanceof Player && killer instanceof Player) {
            for (String worldName : PowerClans.getInstance().DISABLED_WORLDS) {
                if (event.getEntity().getWorld().getName().equalsIgnoreCase(worldName)) {
                    return;
                }
            }

            if (PowerClans.getInstance().getDatabase().getUserClan(target.getName()) != null) {
                PowerClans.getInstance().getDatabase().addUserDeath(target.getName());
            }

            if (PowerClans.getInstance().getDatabase().getUserClan(killer.getName()) != null) {
                handleLevelUP(killer, event);
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (player.getGameMode() != GameMode.SURVIVAL) {
            return;
        }

        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
            handleLevelUP(player, event);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (player.getGameMode() != GameMode.SURVIVAL) {
            return;
        }

        if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
            handleLevelUP(player, event);
        }
    }

    @EventHandler
    public void onEntityKill(EntityDeathEvent event) {
        if (event.getEntity().getKiller() != null) {
            Player player = event.getEntity().getKiller();

            if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
                handleLevelUP(player, event);
            }
        }
    }

    private void handleLevelUP(Player player, Event event) {
        String clanName = PowerClans.getInstance().getDatabase().getUserClan(player.getName());
        int before_level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        if (event instanceof EntityDeathEvent) {
            PowerClans.getInstance().getDatabase().addMobKill(player.getName());
        } else if (event instanceof BlockPlaceEvent) {
            PowerClans.getInstance().getDatabase().addBlockPlace(player.getName());
        } else if (event instanceof BlockBreakEvent) {
            PowerClans.getInstance().getDatabase().addBlockBreak(player.getName());
        } else if (event instanceof PlayerDeathEvent) {
            PowerClans.getInstance().getDatabase().addUserKill(player.getName());
        }

        int after_level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        if (after_level > before_level) {
            if (after_level == 25) {
                String string = PowerClans.getInstance().getConfig().getString("messages.level-up-max");
                String replacedString = StringUtility.getMessage(string).replace("{level}",
                        String.valueOf(after_level));

                List<String> clanMembers = PowerClans.getInstance().getDatabase().getClanMembers(clanName);
                for (String member : clanMembers) {
                    Bukkit.getPlayer(member)
                            .sendMessage(replacedString);
                }
            } else {
                String string = PowerClans.getInstance().getConfig().getString("messages.level-up");
                String replacedString = StringUtility.getMessage(string).replace("{level}",
                        String.valueOf(after_level));

                List<String> clanMembers = PowerClans.getInstance().getDatabase().getClanMembers(clanName);
                for (String member : clanMembers) {
                    Player player2 = Bukkit.getPlayer(member);
                    if (player2 != null) {
                        player2.sendMessage(replacedString);
                    }
                }
            }

            List<String> commands = PowerClans.getInstance().getLevelManager().getLevelRewards(clanName);

            for (String string : commands) {
                Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), string
                        .replace("{owner}", PowerClans.getInstance().getDatabaseManager().getClanOwner(clanName))
                        .replace("{clan}", clanName)
                        .replace("{level}", String.valueOf(after_level)));
            }
        }
    }
}
