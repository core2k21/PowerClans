package me.katze.powerclans.holder;

public class ClanHolder {
    private String owner;
    private String zam;
    private String base;
    private String chest;
    private int kills;
    private int deaths;
    private boolean pvp;
    private String glow_color;
    private int balance;

    public ClanHolder(String owner, String zam, String base, String chest, int kills, int deaths, boolean pvp, String glow_color, int balance) {
        this.owner = owner;
        this.zam = zam;
        this.base = base;
        this.chest = chest;
        this.kills = kills;
        this.deaths = deaths;
        this.pvp = pvp;
        this.glow_color = glow_color;
        this.balance = balance;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public void setZam(String zam) {
        this.zam = zam;
    }

    public void setBase(String base) {
        this.base = base;
    }

    public void setChest(String chest) {
        this.chest = chest;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

    public void setPvp(boolean pvp) {
        this.pvp = pvp;
    }

    public void setGlowColor(String glow_color) {
        this.glow_color = glow_color;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    public String getOwner() {
        return owner;
    }

    public String getZam() {
        return zam;
    }

    public String getBase() {
        return base;
    }

    public String getChest() {
        return chest;
    }

    public int getKills() {
        return kills;
    }

    public int getDeaths() {
        return deaths;
    }

    public boolean isPvp() {
        return pvp;
    }

    public String getGlowColor() {
        return glow_color;
    }

    public int getBalance() {
        return balance;
    }
}
