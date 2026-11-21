package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

public class ClanLeaveEvent extends ClanEvent {
    
    private final Player player;
    
    public ClanLeaveEvent(String clanName, Player player) {
        super(clanName);
        this.player = player;
    }
    
    public Player getPlayer() {
        return player;
    }
}
