package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.holder.ProtectionKillHolder;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LevelListener implements Listener {
    public Map<UUID, ProtectionKillHolder> protectionKillMap = new ConcurrentHashMap<>();
    private static final Map<String, Long> lastLevelUpNotifyMap = new HashMap<>();

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player target = event.getEntity();
        Player killer = event.getEntity().getKiller();

        if (killer != null) {
            for (String worldName : PowerClans.getInstance().DISABLED_WORLDS) {
                if (target.getWorld().getName().equalsIgnoreCase(worldName)) return;
            }

            Bukkit.getScheduler().runTaskAsynchronously(PowerClans.getInstance(), () -> {
                String targetClan = PowerClans.getInstance().getDatabase().getUserClan(target.getName());
                if (targetClan != null) {
                    PowerClans.getInstance().getDatabase().addUserDeath(target.getName());
                }

                String killerClan = PowerClans.getInstance().getDatabase().getUserClan(killer.getName());
                if (killerClan != null) {
                    int cooldown = PowerClans.getInstance().PROTECTION_KILL_COOLDOWN;
                    boolean enabled = PowerClans.getInstance().PROTECTION_KILL_ENABLED;
                    LocalTime now = LocalTime.now();

                    ProtectionKillHolder holder = protectionKillMap.computeIfAbsent(target.getUniqueId(), k -> new ProtectionKillHolder(new HashMap<>()));
                    LocalTime lastKillTime = holder.map.get(killerClan);

                    if (enabled && lastKillTime != null && lastKillTime.plusSeconds(cooldown).isAfter(now)) {
                        return;
                    }

                    holder.map.put(killerClan, now);
                    handleLevelUP(killer, ActionType.PLAYER_KILL);
                }
            });
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) {
            return;
        }

        if (PowerClans.getInstance().BLACK_LIST_BLOCKS.contains(
                event.getBlock().getType().name().toUpperCase()
        )) {
            return;
        }

        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL) return;

        Bukkit.getScheduler().runTaskAsynchronously(PowerClans.getInstance(), () -> {
            if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
                handleLevelUP(player, ActionType.BLOCK_BREAK);
            }
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) {
            return;
        }

        if (PowerClans.getInstance().BLACK_LIST_BLOCKS.contains(
                event.getBlock().getType().name().toUpperCase()
        )) {
            return;
        }

        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL) return;

        Bukkit.getScheduler().runTaskAsynchronously(PowerClans.getInstance(), () -> {
            if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
                handleLevelUP(player, ActionType.BLOCK_PLACE);
            }
        });
    }

    @EventHandler
    public void onEntityKill(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null) return;

        Bukkit.getScheduler().runTaskAsynchronously(PowerClans.getInstance(), () -> {
            if (PowerClans.getInstance().getDatabase().getUserClan(player.getName()) != null) {
                handleLevelUP(player, ActionType.MOB_KILL);
            }
        });
    }

    public static void handleLevelUP(Player player, ActionType type) {
        String clanName = PowerClans.getInstance().getDatabase().getUserClan(player.getName());
        int before_level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        switch (type) {
            case PLAYER_KILL:
                PowerClans.getInstance().getDatabase().addUserKill(player.getName());
                break;
            case MOB_KILL:
                PowerClans.getInstance().getDatabase().addMobKill(player.getName());
                break;
            case BLOCK_PLACE:
                PowerClans.getInstance().getDatabase().addBlockPlace(player.getName());
                break;
            case BLOCK_BREAK:
                PowerClans.getInstance().getDatabase().addBlockBreak(player.getName());
                break;
            case ADDITIONAL_POINTS:
                PowerClans.getInstance().getDatabase().setClanAdditionalPoints(clanName,
                        PowerClans.getInstance().getDatabase().getClanAdditionalPoints(clanName) + 1L);
                break;
        }

        int after_level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        if (after_level > before_level) {
            long cooldown = LevelListener.getNotifyCooldownMillis();
            if (cooldown <= 0 || System.currentTimeMillis() - lastLevelUpNotifyMap.getOrDefault(clanName, 0L) >= cooldown) {
                lastLevelUpNotifyMap.put(clanName, System.currentTimeMillis());

                Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                    String message = StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.level-up"))
                            .replace("{level}", String.valueOf(after_level));

                    List<String> clanMembers = PowerClans.getInstance().getDatabase().getClanMembers(clanName);
                    for (String member : clanMembers) {
                        Player online = Bukkit.getPlayer(member);
                        if (online != null) online.sendMessage(message);
                    }

                    List<String> commands = PowerClans.getInstance().getLevelManager().getLevelRewards(clanName);

                    if (!commands.isEmpty()) {
                        for (String command : commands) {
                            if (command.startsWith("[CUSTOM_ITEM]")) {
                                ItemStack itemStack = PowerClans.getInstance().getDatabase().getCustomItem(command.replace("[CUSTOM_ITEM] ", ""));

                                if (itemStack != null) {
                                    PowerClans.getInstance().getDatabaseManager().addItemToClanChest(clanName, itemStack);
                                }
                                continue;
                            }

                            String parsedCommand = command
                                    .replace("{owner}", PowerClans.getInstance().getDatabaseManager().getClanOwner(clanName))
                                    .replace("{clan}", clanName)
                                    .replace("{level}", String.valueOf(after_level));

                            if (!parsedCommand.trim().isEmpty()) {
                                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsedCommand);
                            }
                        }
                    }
                });
            }
        }
    }

    public static void handleLevelUP(String clanName, ActionType type, long count) {
        int before_level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        switch (type) {
            /*case PLAYER_KILL:
                PowerClans.getInstance().getDatabase().addUserKill(player.getName());
                break;
            case MOB_KILL:
                PowerClans.getInstance().getDatabase().addMobKill(player.getName());
                break;
            case BLOCK_PLACE:
                PowerClans.getInstance().getDatabase().addBlockPlace(player.getName());
                break;
            case BLOCK_BREAK:
                PowerClans.getInstance().getDatabase().addBlockBreak(player.getName());
                break;*/
            case ADDITIONAL_POINTS:
                PowerClans.getInstance().getDatabase().setClanAdditionalPoints(clanName,
                        PowerClans.getInstance().getDatabase().getClanAdditionalPoints(clanName) + count);
                break;
        }

        int after_level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        if (after_level > before_level) {
            long cooldown = LevelListener.getNotifyCooldownMillis();
            if (cooldown <= 0 || System.currentTimeMillis() - lastLevelUpNotifyMap.getOrDefault(clanName, 0L) >= cooldown) {
                lastLevelUpNotifyMap.put(clanName, System.currentTimeMillis());

                Bukkit.getScheduler().runTask(PowerClans.getInstance(), () -> {
                    String message = StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("messages.level-up"))
                            .replace("{level}", String.valueOf(after_level));

                    List<String> clanMembers = PowerClans.getInstance().getDatabase().getClanMembers(clanName);
                    for (String member : clanMembers) {
                        Player online = Bukkit.getPlayer(member);
                        if (online != null) online.sendMessage(message);
                    }

                    List<String> commands = PowerClans.getInstance().getLevelManager().getLevelRewards(clanName);

                    if (!commands.isEmpty()) {
                        for (String command : commands) {
                            if (command.startsWith("[CUSTOM_ITEM]")) {
                                ItemStack itemStack = PowerClans.getInstance().getDatabase().getCustomItem(command.replace("[CUSTOM_ITEM] ", ""));

                                if (itemStack != null) {
                                    PowerClans.getInstance().getDatabaseManager().addItemToClanChest(clanName, itemStack);
                                }
                                continue;
                            }

                            String parsedCommand = command
                                    .replace("{owner}", PowerClans.getInstance().getDatabaseManager().getClanOwner(clanName))
                                    .replace("{clan}", clanName)
                                    .replace("{level}", String.valueOf(after_level));

                            if (!parsedCommand.trim().isEmpty()) {
                                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsedCommand);
                            }
                        }
                    }
                });
            }
        }
    }

    public static long getNotifyCooldownMillis() {
        return PowerClans.getInstance().NOTIFY_COOLDOWN * 1000L;
    }

    public enum ActionType {
        PLAYER_KILL,
        MOB_KILL,
        BLOCK_PLACE,
        BLOCK_BREAK,
        ADDITIONAL_POINTS
    }
}
