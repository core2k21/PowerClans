package me.katze.powerclans.listeners;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.command.user.ClanChat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String symbol = PowerClans.getInstance().getConfig().getString("settings.clan-chat.symbol");

        if (symbol == null || symbol.isEmpty()) {
            return;
        }

        char firstSymbol = event.getMessage().charAt(0);

        if (symbol.charAt(0) != firstSymbol) {
            return;
        }

        String message = event.getMessage().substring(1);

        ClanChat.handleChat(player, message);
    }
}
