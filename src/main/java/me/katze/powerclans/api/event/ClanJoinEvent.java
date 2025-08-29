package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

/**
 * Событие вступления игрока в клан
 * Вызывается когда игрок присоединяется к клану
 */
public class ClanJoinEvent extends ClanEvent {
    
    private final Player player;
    
    public ClanJoinEvent(String clanName, Player player) {
        super(clanName);
        this.player = player;
    }
    
    /**
     * Получить игрока, который вступил в клан
     * @return игрок, вступивший в клан
     */
    public Player getPlayer() {
        return player;
    }
}
