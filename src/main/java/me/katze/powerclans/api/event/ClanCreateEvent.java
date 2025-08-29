package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

/**
 * Событие создания клана
 * Вызывается когда игрок создает новый клан
 */
public class ClanCreateEvent extends ClanEvent {
    
    private final Player owner;
    
    public ClanCreateEvent(String clanName, Player owner) {
        super(clanName);
        this.owner = owner;
    }
    
    /**
     * Получить игрока, который создал клан
     * @return игрок-создатель клана
     */
    public Player getOwner() {
        return owner;
    }
}
