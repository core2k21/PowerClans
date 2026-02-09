package me.katze.powerclans.api.event;

import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Базовый класс для всех событий PowerClans
 */
public abstract class ClanEvent extends Event implements Cancellable {
    
    private static final HandlerList handlers = new HandlerList();
    private final String clanName;
    private boolean cancelled = false;
    
    public ClanEvent(String clanName) {
        this.clanName = clanName;
    }
    
    /**
     * Получить название клана, связанного с этим событием
     * @return название клана
     */
    public String getClanName() {
        return clanName;
    }
    
    @Override
    public boolean isCancelled() {
        return cancelled;
    }
    
    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return handlers;
    }
    
    public static HandlerList getHandlerList() {
        return handlers;
    }
}
