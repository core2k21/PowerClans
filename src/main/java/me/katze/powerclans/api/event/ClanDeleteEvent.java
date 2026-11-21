package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

public class ClanDeleteEvent extends ClanEvent {
    
    private final Player deleter;
    
    public ClanDeleteEvent(String clanName, Player deleter) {
        super(clanName);
        this.deleter = deleter;
    }
    
    public Player getDeleter() {
        return deleter;
    }
}
