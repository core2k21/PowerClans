package me.katze.powerclans.api;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.holder.ClanHolder;
import me.katze.powerclans.holder.PlayerHolder;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

/**
 * PowerClans API - основной класс для интеграции с другими плагинами
 * 
 * ⚠️ ВАЖНО: API методы работают "тихо" - они не выводят никакой информации в консоль сервера.
 * Это сделано специально, так как API предназначено для использования другими плагинами,
 * и логирование должно происходить на стороне плагина-потребителя.
 * 
 * Пример использования:
 * <pre>
 * PowerClansAPI api = PowerClansAPI.getInstance();
 * List<String> clanMembers = api.getClanMembers("PlayerName");
 * </pre>
 */
public class PowerClansAPI {
    
    private static PowerClansAPI instance;
    private final PowerClans plugin;
    
    private PowerClansAPI() {
        this.plugin = PowerClans.getInstance();
    }
    
    /**
     * Получить экземпляр API
     * @return экземпляр PowerClansAPI
     */
    public static PowerClansAPI getInstance() {
        if (instance == null) {
            instance = new PowerClansAPI();
        }
        return instance;
    }
    
    /**
     * Получить список всех участников клана по имени игрока
     * @param playerName имя игрока
     * @return список ников участников клана, или null если игрок не в клане
     */
    public List<String> getClanMembers(String playerName) {
        if (playerName == null) return null;
        
        String clanName = plugin.getDatabase().getForceUserClan(playerName);
        if (clanName == null) return null;
        
        return plugin.getDatabase().getClanMembers(clanName);
    }
    
    /**
     * Получить список всех участников клана по UUID игрока
     * @param playerUUID UUID игрока
     * @return список ников участников клана, или null если игрок не в клане
     */
    public List<String> getClanMembers(UUID playerUUID) {
        if (playerUUID == null) return null;
        
        Player player = plugin.getServer().getPlayer(playerUUID);
        if (player == null) return null;
        
        return getClanMembers(player.getName());
    }
    
    /**
     * Получить список всех участников клана по объекту Player
     * @param player объект Player
     * @return список ников участников клана, или null если игрок не в клане
     */
    public List<String> getClanMembers(Player player) {
        if (player == null) return null;
        
        return getClanMembers(player.getName());
    }
    
    /**
     * Получить название клана игрока
     * @param playerName имя игрока
     * @return название клана, или null если игрок не в клане
     */
    public String getPlayerClan(String playerName) {
        if (playerName == null) return null;
        
        return plugin.getDatabase().getForceUserClan(playerName);
    }
    
    /**
     * Получить название клана игрока по UUID
     * @param playerUUID UUID игрока
     * @return название клана, или null если игрок не в клане
     */
    public String getPlayerClan(UUID playerUUID) {
        if (playerUUID == null) return null;
        
        Player player = plugin.getServer().getPlayer(playerUUID);
        if (player == null) return null;
        
        return getPlayerClan(player.getName());
    }
    
    /**
     * Получить название клана игрока по объекту Player
     * @param player объект Player
     * @return название клана, или null если игрок не в клане
     */
    public String getPlayerClan(Player player) {
        if (player == null) return null;
        
        return getPlayerClan(player.getName());
    }
    
    /**
     * Проверить, состоит ли игрок в клане
     * @param playerName имя игрока
     * @return true если игрок в клане, false если нет
     */
    public boolean isPlayerInClan(String playerName) {
        return getPlayerClan(playerName) != null;
    }
    
    /**
     * Проверить, состоит ли игрок в клане по UUID
     * @param playerUUID UUID игрока
     * @return true если игрок в клане, false если нет
     */
    public boolean isPlayerInClan(UUID playerUUID) {
        return getPlayerClan(playerUUID) != null;
    }
    
    /**
     * Проверить, состоит ли игрок в клане по объекту Player
     * @param player объект Player
     * @return true если игрок в клане, false если нет
     */
    public boolean isPlayerInClan(Player player) {
        return getPlayerClan(player) != null;
    }
    
    /**
     * Проверить, является ли игрок владельцем клана
     * @param playerName имя игрока
     * @return true если игрок владелец клана, false если нет
     */
    public boolean isClanOwner(String playerName) {
        if (playerName == null) return false;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return false;
        
        return plugin.getDatabase().isClanOwner(playerName);
    }
    
    /**
     * Проверить, является ли игрок владельцем клана по UUID
     * @param playerUUID UUID игрока
     * @return true если игрок владелец клана, false если нет
     */
    public boolean isClanOwner(UUID playerUUID) {
        if (playerUUID == null) return false;
        
        Player player = plugin.getServer().getPlayer(playerUUID);
        if (player == null) return false;
        
        return isClanOwner(player.getName());
    }
    
    /**
     * Проверить, является ли игрок владельцем клана по объекту Player
     * @param player объект Player
     * @return true если игрок владелец клана, false если нет
     */
    public boolean isClanOwner(Player player) {
        if (player == null) return false;
        
        return isClanOwner(player.getName());
    }
    
    /**
     * Получить уровень клана
     * @param clanName название клана
     * @return уровень клана, или 1 если клан не найден
     */
    public int getClanLevel(String clanName) {
        if (clanName == null) return 1;
        
        return plugin.getLevelManager().getClanLevel(clanName);
    }
    
    /**
     * Получить уровень клана по имени игрока
     * @param playerName имя игрока
     * @return уровень клана, или 1 если игрок не в клане
     */
    public int getClanLevelByPlayer(String playerName) {
        if (playerName == null) return 1;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return 1;
        
        return getClanLevel(clanName);
    }
    
    /**
     * Получить баланс клана
     * @param clanName название клана
     * @return баланс клана, или 0 если клан не найден
     */
    public long getClanBalance(String clanName) {
        if (clanName == null) return 0;
        
        return plugin.getDatabase().getClanBalance(clanName);
    }
    
    /**
     * Получить баланс клана по имени игрока
     * @param playerName имя игрока
     * @return баланс клана, или 0 если игрок не в клане
     */
    public long getClanBalanceByPlayer(String playerName) {
        if (playerName == null) return 0;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return 0;
        
        return getClanBalance(clanName);
    }
    
    /**
     * Получить количество участников клана
     * @param clanName название клана
     * @return количество участников, или 0 если клан не найден
     */
    public int getClanMemberCount(String clanName) {
        if (clanName == null) return 0;
        
        List<String> members = plugin.getDatabase().getClanMembers(clanName);
        return members != null ? members.size() : 0;
    }
    
    /**
     * Получить количество участников клана по имени игрока
     * @param playerName имя игрока
     * @return количество участников, или 0 если игрок не в клане
     */
    public int getClanMemberCountByPlayer(String playerName) {
        if (playerName == null) return 0;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return 0;
        
        return getClanMemberCount(clanName);
    }
    
    /**
     * Получить владельца клана
     * @param clanName название клана
     * @return имя владельца клана, или null если клан не найден
     */
    public String getClanOwner(String clanName) {
        if (clanName == null) return null;
        
        return plugin.getDatabase().getClanOwner(clanName);
    }
    
    /**
     * Получить владельца клана по имени игрока
     * @param playerName имя игрока
     * @return имя владельца клана, или null если игрок не в клане
     */
    public String getClanOwnerByPlayer(String playerName) {
        if (playerName == null) return null;
        
        String clanName = getPlayerClan(playerName);
        if (clanName == null) return null;
        
        return getClanOwner(clanName);
    }
    
    /**
     * Проверить, существуют ли два игрока в одном клане
     * @param player1Name имя первого игрока
     * @param player2Name имя второго игрока
     * @return true если игроки в одном клане, false если нет
     */
    public boolean arePlayersInSameClan(String player1Name, String player2Name) {
        if (player1Name == null || player2Name == null) return false;
        
        String clan1 = getPlayerClan(player1Name);
        String clan2 = getPlayerClan(player2Name);
        
        return clan1 != null && clan2 != null && clan1.equals(clan2);
    }
    
    /**
     * Получить все кланы на сервере
     * @return список названий всех кланов
     */
    public List<String> getAllClans() {
        return plugin.getDatabase().getClans();
    }
    
    /**
     * Получить количество кланов на сервере
     * @return количество кланов
     */
    public int getTotalClansCount() {
        List<String> clans = getAllClans();
        return clans != null ? clans.size() : 0;
    }
}
