package me.katze.powerclans.api.event;

import org.bukkit.entity.Player;

/**
 * Событие удаления клана
 * Вызывается когда клан удаляется
 */
public class ClanDeleteEvent extends ClanEvent {
    
    private final Player deleter;
    
    public ClanDeleteEvent(String clanName, Player deleter) {
        super(clanName);
        this.deleter = deleter;
    }
    
    /**
     * Получить игрока, который удалил клан
     * @return игрок, удаливший клан
     */
    public Player getDeleter() {
        return deleter;
    }
}
