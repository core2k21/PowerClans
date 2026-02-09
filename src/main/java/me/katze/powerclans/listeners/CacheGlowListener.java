package me.katze.powerclans.listeners;

import me.katze.powerclans.packet.EntityEquipmentPacket;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class CacheGlowListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        EntityEquipmentPacket.entityIDCache.put(player.getEntityId(), player.getName());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player player = e.getPlayer();
        EntityEquipmentPacket.entityIDCache.remove(player.getEntityId());
    }
}
