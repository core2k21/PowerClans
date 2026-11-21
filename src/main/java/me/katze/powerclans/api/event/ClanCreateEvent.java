package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

public class ClanCreateEvent extends ClanEvent {
    
    private final Player owner;
    
    public ClanCreateEvent(String clanName, Player owner) {
        super(clanName);
        this.owner = owner;
    }
    
    public Player getOwner() {
        return owner;
    }
}
