package me.katze.powerclans.holder;

import org.bukkit.Color;
import org.bukkit.entity.Player;

public class EquipmentPacketHolder {
    private final String clan;
    private final Color color;
    private final Player player;

    public EquipmentPacketHolder(String clan, Color color, Player player) {
        this.clan = clan;
        this.color = color;
        this.player = player;
    }

    public String getClan() {
        return clan;
    }

    public Color getColor() {
        return color;
    }

    public Player getPlayer() {
        return player;
    }
}