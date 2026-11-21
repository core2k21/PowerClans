package me.katze.powerclans.api;

import me.katze.powerclans.PowerClans;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class PowerClansAPI {
    
    private static PowerClansAPI instance;
    private final PowerClans plugin;
    
    private PowerClansAPI() {
        this.plugin = PowerClans.getInstance();
    }
    
    public static PowerClansAPI getInstance() {
        if (instance == null) {
            instance = new PowerClansAPI();
        }
        return instance;
    }
    
    public List<String> getClanMembers(String playerName) {
        if (playerName == null) return null;
        
        String clanName = plugin.getDatabase().getForceUserClan(playerName);
        if (clanName == null) return null;
        
        return plugin.getDatabase().getClanMembers(clanName);
    }
    
    public List<String> getClanMembers(UUID playerUUID) {
        if (playerUUID == null) return null;
        
        Player player = plugin.getServer().getPlayer(playerUUID);
        if (player == null) return null;
        
        return getClanMembers(player.getName());
    }
    
    public List<String> getClanMembers(Player player) {
        if (player == null) return null;
        
        return getClanMembers(player.getName());
    }
    
    public String getPlayerClan(String playerName) {
        if (playerName == null) return null;
        
        return plugin.getDatabase().getForceUserClan(playerName);
    }
    
    public String getPlayerClan(UUID playerUUID) {
        if (playerUUID == null) return null;
        
        Player player = plugin.getServer().getPlayer(playerUUID);
        if (player == null) return null;
        
        return getPlayerClan(player.getName());
    }
    
    public String getPlayerClan(Player player) {
        if (player == null) return null;
        
        return getPlayerClan(player.getName());
    }
    
    public boolean isPlayerInClan(String playerName) {
        return getPlayerClan(playerName) != null;
    }
    
    public boolean isPlayerInClan(UUID playerUUID) {
        return getPlayerClan(playerUUID) != null;
    }
    
    public boolean isPlayerInClan(Player player) {
        return getPlayerClan(player) != null;
    }
    
    public boolean isClanOwner(String playerName) {
        if (playerName == null) return false;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return false;
        
        return plugin.getDatabase().isClanOwner(playerName);
    }
    
    public boolean isClanOwner(UUID playerUUID) {
        if (playerUUID == null) return false;
        
        Player player = plugin.getServer().getPlayer(playerUUID);
        if (player == null) return false;
        
        return isClanOwner(player.getName());
    }
    
    public boolean isClanOwner(Player player) {
        if (player == null) return false;
        
        return isClanOwner(player.getName());
    }
    
    public int getClanLevel(String clanName) {
        if (clanName == null) return 1;
        
        return plugin.getLevelManager().getClanLevel(clanName);
    }
    
    public int getClanLevelByPlayer(String playerName) {
        if (playerName == null) return 1;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return 1;
        
        return getClanLevel(clanName);
    }
    
    public long getClanBalance(String clanName) {
        if (clanName == null) return 0;
        
        return plugin.getDatabase().getClanBalance(clanName);
    }
    
    public long getClanBalanceByPlayer(String playerName) {
        if (playerName == null) return 0;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return 0;
        
        return getClanBalance(clanName);
    }
    
    public int getClanMemberCount(String clanName) {
        if (clanName == null) return 0;
        
        List<String> members = plugin.getDatabase().getClanMembers(clanName);
        return members != null ? members.size() : 0;
    }
    
    public int getClanMemberCountByPlayer(String playerName) {
        if (playerName == null) return 0;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return 0;
        
        return getClanMemberCount(clanName);
    }
    
    public String getClanOwner(String clanName) {
        if (clanName == null) return null;
        
        return plugin.getDatabase().getClanOwner(clanName);
    }
    
    public String getClanOwnerByPlayer(String playerName) {
        if (playerName == null) return null;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return null;
        
        return getClanOwner(clanName);
    }
    
    public boolean arePlayersInSameClan(String player1Name, String player2Name) {
        if (player1Name == null || player2Name == null) return false;
        
        String clan1 = getPlayerClan(player1Name);
        String clan2 = getPlayerClan(player2Name);
        
        return clan1 != null && clan2 != null && clan1.equals(clan2);
    }
    
    public List<String> getAllClans() {
        return plugin.getDatabase().getClans();
    }
    
    public int getTotalClansCount() {
        List<String> clans = getAllClans();
        return clans != null ? clans.size() : 0;
    }
}
