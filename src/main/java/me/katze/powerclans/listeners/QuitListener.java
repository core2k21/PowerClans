package me.katze.powerclans.listeners;

import me.katze.powerclans.command.base.ClanBase;
import me.katze.powerclans.command.user.ClanChat;
import me.katze.powerclans.packet.EntityEquipmentPacket;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class QuitListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        ClanBase.cooldownMap.remove(player.getUniqueId());
        ClanChat.cooldownMap.remove(player.getName());
        EntityEquipmentPacket.entityIDCache.remove(player.getEntityId());
    }

    @EventHandler
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();

        ClanBase.cooldownMap.remove(player.getUniqueId());
        ClanChat.cooldownMap.remove(player.getName());
        EntityEquipmentPacket.entityIDCache.remove(player.getEntityId());
    }
}
