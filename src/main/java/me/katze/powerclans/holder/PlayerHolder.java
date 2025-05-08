package me.katze.powerclans.holder;

public class PlayerHolder {
    private String clan;
    private int kills;
    private int deaths;
    private int mob_kills;
    private int block_breaks;
    private int block_placed;
    private String glowColor;

    public PlayerHolder(String clan, int kills, int deaths, int mob_kills, int block_breaks, int block_placed, String glowColor) {
        this.clan = clan;
        this.kills = kills;
        this.deaths = deaths;
        this.mob_kills = mob_kills;
        this.block_breaks = block_breaks;
        this.block_placed = block_placed;
        this.glowColor = glowColor;
    }

    public void setClan(String clan) {
        this.clan = clan;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

    public void setMobKills(int mob_kills) {
        this.mob_kills = mob_kills;
    }

    public void setBlockBreaks(int block_breaks) {
        this.block_breaks = block_breaks;
    }

    public void setBlockPlaced(int block_placed) {
        this.block_placed = block_placed;
    }

    public String getClan() {
        return clan;
    }

    public int getKills() {
        return kills;
    }

    public int getDeaths() {
        return deaths;
    }

    public int getMobKills() {
        return mob_kills;
    }

    public int getBlockBreaks() {
        return block_breaks;
    }

    public int getBlockPlaced() {
        return block_placed;
    }

    public void setGlowColor(String glowColor) {
        this.glowColor = glowColor;
    }

    public String getGlowColor() {
        return glowColor;
    }
}
