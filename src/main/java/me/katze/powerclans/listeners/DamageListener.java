package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class DamageListener implements Listener {

    @EventHandler
    public void on(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player) || !(e.getDamager() instanceof Player)) return;

        for (String worldName : PowerClans.getInstance().DISABLED_WORLDS) {
            if (e.getDamager().getWorld().getName().equalsIgnoreCase(worldName)) {
                return;
            }
        }

        Player player = (Player) e.getEntity();
        Player damager = (Player) e.getDamager();

        PowerClans powerClans = PowerClans.getInstance();

        String playerClan = powerClans.getDatabase().getUserClan(player.getName());
        String damagerClan = powerClans.getDatabase().getUserClan(damager.getName());

        if (playerClan == null || damagerClan == null) return;

        if (playerClan.equals(damagerClan)) {
            if (!powerClans.getDatabase().getPvp(damagerClan)) {
                e.setCancelled(true);
            }
        }
    }
}
