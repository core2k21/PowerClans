package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

/**
 * Событие выхода игрока из клана
 * Вызывается когда игрок покидает клан
 */
public class ClanLeaveEvent extends ClanEvent {
    
    private final Player player;
    
    public ClanLeaveEvent(String clanName, Player player) {
        super(clanName);
        this.player = player;
    }
    
    /**
     * Получить игрока, который покинул клан
     * @return игрок, покинувший клан
     */
    public Player getPlayer() {
        return player;
    }
}
