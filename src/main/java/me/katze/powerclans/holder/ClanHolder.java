package me.katze.powerclans.holder;

public class ClanHolder {
    private String owner;
    private String zam;
    private String base;
    private String chest;
    private int kills;
    private int deaths;
    private boolean pvp;
    private long balance;
    private long additionalPoints;
    private String clanColor;

    public ClanHolder(String owner, String zam, String base, String chest, int kills, int deaths, boolean pvp, long balance, long additionalPoints, String clanColor) {
        this.owner = owner;
        this.zam = zam;
        this.base = base;
        this.chest = chest;
        this.kills = kills;
        this.deaths = deaths;
        this.pvp = pvp;
        this.balance = balance;
        this.additionalPoints = additionalPoints;
        this.clanColor = clanColor;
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

    public void setBalance(long balance) {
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

    public long getBalance() {
        return this.balance;
    }

    public void setAdditionalPoints(long additionalPoints) {
        this.additionalPoints = additionalPoints;
    }

    public long getAdditionalPoints() {
        return additionalPoints;
    }

    public String getPrefixColor() {
        return clanColor;
    }

    public void setPrefixColor(String clanColor) {
        this.clanColor = clanColor;
    }
}
