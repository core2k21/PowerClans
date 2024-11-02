package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class DamageListener implements Listener {

    @EventHandler
    public void on(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player) {
            Player player = (Player) e.getEntity();

            if (e.getDamager() instanceof Player) {
                Player damager = (Player) e.getDamager();

                String playerClan = PowerClans.getInstance().getDatabase().getUserClan(player.getName());
                if (playerClan == null) return;

                String damagerClan = PowerClans.getInstance().getDatabase().getUserClan(damager.getName());
                if (damagerClan == null) return;

                if (playerClan.equals(damagerClan)) {
                    boolean pvp = PowerClans.getInstance().getDatabase().getPvp(damagerClan);

                    if (!pvp) {
                        e.setCancelled(true);
                    }
                }
            }
        }
    }
}
