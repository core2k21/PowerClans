package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

public class ClanJoinEvent extends ClanEvent {
    
    private final Player player;
    
    public ClanJoinEvent(String clanName, Player player) {
        super(clanName);
        this.player = player;
    }
    
    public Player getPlayer() {
        return player;
    }
}
