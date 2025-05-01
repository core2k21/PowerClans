package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.List;

public class KillListener implements Listener {

    @EventHandler
    public void on(PlayerDeathEvent e) {

        Player target = e.getEntity().getPlayer();

        Player killer = e.getEntity().getKiller();

        if (target instanceof Player && killer instanceof Player) {
            for (String worldName : PowerClans.getInstance().DISABLED_WORLDS) {
                if (e.getEntity().getWorld().getName().equalsIgnoreCase(worldName)) {
                    return;
                }
            }

            if (PowerClans.getInstance().getDatabase().getUserClan(target.getName()) != null) {
                PowerClans.getInstance().getDatabase().addUserDeath(target.getName());
            }

            if (PowerClans.getInstance().getDatabase().getUserClan(killer.getName()) != null) {
                String clanName = PowerClans.getInstance().getDatabase().getUserClan(killer.getName());
                int before_level = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

                PowerClans.getInstance().getDatabase().addUserKill(killer.getName());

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
                            Player player = Bukkit.getPlayer(member);
                            if (player != null) {
                                player.sendMessage(replacedString);
                            }
                        }
                    }
                }
            }
        }
    }
}
