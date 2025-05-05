package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import me.katze.powerclans.utility.InventoryUtility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.concurrent.Executors;

import java.sql.*;

import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger("PowerClans");
    private Connection connection;

    public Map<String, Boolean> pvpCacheMap = new HashMap<>();
    public Map<String, String> clanCacheMap = new HashMap<>();
    public Map<String, String> glowColorCacheMap = new HashMap<>();

    public void connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection("jdbc:sqlite:plugins/PowerClans/database.db");
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        LOGGER.info("Database connection successful!");
    }

    public void disconnect() {
        if (connection != null) {
            try {
                connection.setNetworkTimeout(Executors.newSingleThreadExecutor(), 5000);
                connection.close();
                LOGGER.info("Database connection closed.");
            } catch (SQLException e) {
                LOGGER.severe(e.getMessage());
            }
        }
    }

    public void createClan(String owner, String clanName) {
        String sqlClan = "INSERT INTO clans (name, owner, balance) VALUES (?, ?, 0);";

        try {
            PreparedStatement stmt = null;
            stmt = connection.prepareStatement(sqlClan, Statement.RETURN_GENERATED_KEYS);

            stmt.setString(1, clanName);
            stmt.setString(2, owner);
            stmt.executeUpdate();

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int clanId = generatedKeys.getInt(1);

                String sqlPlayer = "INSERT INTO players (name, kills, deaths, clan_id) VALUES (?, ?, ?, ?);";
                PreparedStatement stmtPlayer = connection.prepareStatement(sqlPlayer);
                stmtPlayer.setString(1, owner);
                stmtPlayer.setInt(2, 0);
                stmtPlayer.setInt(3, 0);
                stmtPlayer.setInt(4, clanId);
                stmtPlayer.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // Стандартные значения
        setPvp(clanName, PowerClans.getInstance().getConfig().getBoolean(
                "settings.default.pvp", false
        ));
    }

    public void createTable() {
        String sqlClans = "CREATE TABLE IF NOT EXISTS clans ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "owner TEXT NOT NULL, "
                + "zam TEXT, "
                + "base TEXT, "
                + "chest TEXT, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "pvp BOOLEAN NOT NULL DEFAULT 1, "
                + "glow_color TEXT, "
                + "balance INTEGER NOT NULL DEFAULT 0"
                + ");";

        String sqlPlayers = "CREATE TABLE IF NOT EXISTS players ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "mob_kills INTEGER NOT NULL DEFAULT 0, "
                + "block_breaks INTEGER NOT NULL DEFAULT 0, "
                + "block_placed INTEGER NOT NULL DEFAULT 0, "
                + "clan_id INTEGER, "
                + "FOREIGN KEY (clan_id) REFERENCES clans(id)"
                + ");";


        String sqlTriggerUpdateKillsInsert = "CREATE TRIGGER IF NOT EXISTS update_kills_insert AFTER INSERT ON players "
                + "BEGIN "
                + "UPDATE clans SET kills = kills + NEW.kills WHERE id = NEW.clan_id; "
                + "END;";

        String sqlTriggerUpdateDeathsInsert = "CREATE TRIGGER IF NOT EXISTS update_deaths_insert AFTER INSERT ON players "
                + "BEGIN "
                + "UPDATE clans SET deaths = deaths + NEW.deaths WHERE id = NEW.clan_id; "
                + "END;";

        String sqlTriggerUpdateKillsUpdate = "CREATE TRIGGER IF NOT EXISTS update_kills_update AFTER UPDATE OF kills ON players "
                + "BEGIN "
                + "UPDATE clans SET kills = kills + (NEW.kills - OLD.kills) WHERE id = NEW.clan_id; "
                + "END;";

        String sqlTriggerUpdateDeathsUpdate = "CREATE TRIGGER IF NOT EXISTS update_deaths_update AFTER UPDATE OF deaths ON players "
                + "BEGIN "
                + "UPDATE clans SET deaths = deaths + (NEW.deaths - OLD.deaths) WHERE id = NEW.clan_id; "
                + "END;";
        try {
            Statement stmt = connection.createStatement();
            stmt.execute(sqlClans);
            stmt.execute(sqlPlayers);
            stmt.execute(sqlTriggerUpdateKillsInsert);
            stmt.execute(sqlTriggerUpdateDeathsInsert);
            stmt.execute(sqlTriggerUpdateKillsUpdate);
            stmt.execute(sqlTriggerUpdateDeathsUpdate);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateColumns() {
        try (Statement stmt = connection.createStatement()) {
            // Проверка таблицы players
            ResultSet rsPlayers = stmt.executeQuery("PRAGMA table_info(players);");
            Set<String> existingPlayerColumns = new HashSet<>();
            while (rsPlayers.next()) {
                existingPlayerColumns.add(rsPlayers.getString("name"));
            }

            if (!existingPlayerColumns.contains("mob_kills")) {
                stmt.executeUpdate("ALTER TABLE players ADD COLUMN mob_kills INTEGER NOT NULL DEFAULT 0;");
            }

            if (!existingPlayerColumns.contains("block_breaks")) {
                stmt.executeUpdate("ALTER TABLE players ADD COLUMN block_breaks INTEGER NOT NULL DEFAULT 0;");
            }

            if (!existingPlayerColumns.contains("block_placed")) {
                stmt.executeUpdate("ALTER TABLE players ADD COLUMN block_placed INTEGER NOT NULL DEFAULT 0;");
            }

            // Проверка таблицы clans
            ResultSet rsClans = stmt.executeQuery("PRAGMA table_info(clans);");
            Set<String> existingClanColumns = new HashSet<>();
            while (rsClans.next()) {
                existingClanColumns.add(rsClans.getString("name"));
            }

            if (!existingClanColumns.contains("glow_color")) {
                stmt.executeUpdate("ALTER TABLE clans ADD COLUMN glow_color TEXT;");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при проверке или добавлении столбцов в таблицы: " + e.getMessage(), e);
        }
    }


    // Users
    public void addUserKill(String playerName) {
        String sql = "UPDATE players SET kills = kills + 1 WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, playerName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void addUserKill(String playerName, int count) {
        String sql = "UPDATE players SET kills = kills + " + count + " WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, playerName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void addUserDeath(String playerName) {
        String sql = "UPDATE players SET deaths = deaths + 1 WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, playerName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void addUserDeath(String playerName, int count) {
        String sql = "UPDATE players SET deaths = deaths + " + count + " WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, playerName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void addMobKill(String playerName) {
        String sql = "UPDATE players SET mob_kills = mob_kills + 1 WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void addBlockBreak(String playerName) {
        String sql = "UPDATE players SET block_breaks = block_breaks + 1 WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void addBlockPlace(String playerName) {
        String sql = "UPDATE players SET block_placed = block_placed + 1 WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getClanMobKills(String clanName) {
        String sql = "SELECT SUM(mob_kills) FROM players WHERE clan_id = (SELECT id FROM clans WHERE name = ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getClanBlocksBroken(String clanName) {
        String sql = "SELECT SUM(block_breaks) FROM players WHERE clan_id = (SELECT id FROM clans WHERE name = ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getClanBlocksPlaced(String clanName) {
        String sql = "SELECT SUM(block_placed) FROM players WHERE clan_id = (SELECT id FROM clans WHERE name = ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public int getUserKills(String playerName) {
        String sql = "SELECT kills FROM players WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, playerName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("kills");
            } else {
                return 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getUserDeaths(String playerName) {
        String sql = "SELECT deaths FROM players WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, playerName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("deaths");
            } else {
                return 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getUserClan(String playerName) {
        String sql = "SELECT clans.name FROM clans INNER JOIN players ON clans.id = players.clan_id WHERE players.name = ?";

        if (clanCacheMap.containsKey(playerName)) {
            return clanCacheMap.get(playerName);
        } else {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, playerName);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    return rs.getString("name");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return null;
    }

    public String getForceUserClan(String playerName) {
        String sql = "SELECT clans.name FROM clans INNER JOIN players ON clans.id = players.clan_id WHERE players.name = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public boolean isClanOwner(String playerName) {
        String clanName = getForceUserClan(playerName);
        String owner = getClanOwner(clanName);

        return owner != null && owner.equals(playerName);
    }

    public void leaveUser(String playerName) {
        String deletePlayerSql = "DELETE FROM players WHERE name = ?;";

        try {
            PreparedStatement deletePlayerStmt = connection.prepareStatement(deletePlayerSql);
            deletePlayerStmt.setString(1, playerName);
            deletePlayerStmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void inviteUser(String playerName, String clanName) {
        String getClanIdSql = "SELECT id FROM clans WHERE name = ?;";

        try {
            PreparedStatement getClanIdStmt = connection.prepareStatement(getClanIdSql);
            getClanIdStmt.setString(1, clanName);
            ResultSet rs = getClanIdStmt.executeQuery();

            if (rs.next()) {
                int clanId = rs.getInt("id");

                String insertPlayerSql = "INSERT INTO players (name, kills, deaths, clan_id) VALUES (?, ?, ?, ?);";
                PreparedStatement insertPlayerStmt = connection.prepareStatement(insertPlayerSql);
                insertPlayerStmt.setString(1, playerName);
                insertPlayerStmt.setInt(2, 0);
                insertPlayerStmt.setInt(3, 0);
                insertPlayerStmt.setInt(4, clanId);
                insertPlayerStmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Clan
    public List<String> getClanMembers(String clanName) {
        String sql = "SELECT name FROM players WHERE clan_id = (SELECT id FROM clans WHERE name = ?)";
        List<String> users = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return users;
    }

    public int getClanKills(String clanName) {
        String sql = "SELECT SUM(kills) FROM clans WHERE name = ?";
        int result = 0;

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            result = rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public int getClanDeaths(String clanName) {
        String sql = "SELECT SUM(deaths) FROM clans WHERE name = ?";
        int result = 0;

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            result = rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public int getClanMembersCount(String clanName) {
        String sql = "SELECT COUNT(*) FROM players WHERE clan_id = (SELECT id FROM clans WHERE name = ?)";
        int result = 0;

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();
            result = rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void deleteClan(String clanName) {
        String getClanIdSql = "SELECT id FROM clans WHERE name = ?;";

        try {
            PreparedStatement getClanIdStmt = connection.prepareStatement(getClanIdSql);
            getClanIdStmt.setString(1, clanName);

            ResultSet rs = getClanIdStmt.executeQuery();
            if (rs.next()) {
                int clanId = rs.getInt("id");

                String deletePlayersSql = "DELETE FROM players WHERE clan_id = ?;";
                PreparedStatement deletePlayersStmt = connection.prepareStatement(deletePlayersSql);
                deletePlayersStmt.setInt(1, clanId);
                deletePlayersStmt.executeUpdate();

                String deleteClanSql = "DELETE FROM clans WHERE id = ?;";
                PreparedStatement deleteClanStmt = connection.prepareStatement(deleteClanSql);
                deleteClanStmt.setInt(1, clanId);
                deleteClanStmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean clanExists(String clanName) {
        String sql = "SELECT COUNT(*) FROM clans WHERE name = ?;";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return false;
    }

    public int getUserMobKills(String playerName) {
        String sql = "SELECT mob_kills FROM players WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("mob_kills") : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void setGlowColor(String clanName, String color) {
        String sql = "UPDATE clans SET glow_color = ? WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, color);
            stmt.setString(2, clanName);
            stmt.executeUpdate();
            glowColorCacheMap.put(clanName, color);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getGlowColor(String clanName) {
        if (glowColorCacheMap.containsKey(clanName)) {
            return glowColorCacheMap.get(clanName);
        }

        String sql = "SELECT glow_color FROM clans WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String color = rs.getString("glow_color");
                glowColorCacheMap.put(clanName, color);
                return color;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public String getForceGlowColor(String clanName) {
        String sql = "SELECT glow_color FROM clans WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("glow_color");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }


    public int getUserBlockBreaks(String playerName) {
        String sql = "SELECT block_breaks FROM players WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("block_breaks") : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getUserBlockPlaced(String playerName) {
        String sql = "SELECT block_placed FROM players WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("block_placed") : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean getPvp(String clanName) {
        String sql = "SELECT pvp FROM clans WHERE name = ?";

        if (pvpCacheMap.containsKey(clanName)) {
            return pvpCacheMap.get(clanName);
        } else {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, clanName);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    return rs.getBoolean("pvp");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return false;
    }

    public boolean getForcePvp(String clanName) {
        String sql = "SELECT pvp FROM clans WHERE name = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getBoolean("pvp");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return false;
    }

    public void setPvp(String clanName, boolean status) {
        String sql = "UPDATE clans SET pvp = ? WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setBoolean(1, status);
            stmt.setString(2, clanName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveClanChest(String clanName, Inventory inventory) {
        try {
            String blockItemName = StringUtility.getMessage(PowerClans.getInstance().CHEST_BLOCKED_ITEM);
            Map<Integer, ? extends ItemStack> barriers = inventory.all(Material.BARRIER);

            for (Map.Entry<Integer, ? extends ItemStack> entry : barriers.entrySet()) {
                ItemStack item = entry.getValue();
                if (item != null && item.hasItemMeta()) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta.hasDisplayName() && blockItemName.equals(meta.getDisplayName())) {
                        inventory.setItem(entry.getKey(), null);
                    }
                }
            }

            String serializedInventory = InventoryUtility.serializer(inventory);
            String sql = "UPDATE clans SET chest = ? WHERE name = ?;";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                connection.setAutoCommit(false);
                stmt.setString(1, serializedInventory);
                stmt.setString(2, clanName);
                stmt.executeUpdate();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw new RuntimeException("Ошибка выполнения SQL-запроса: " + e.getMessage(), e);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка сохранения сундука клана: " + e.getMessage(), e);
        }
    }

    private Map<String, Inventory> chestInventories = new HashMap<>();

    public Inventory getClanChest(String clanName) {
        if (chestInventories.containsKey(clanName)) {
            Inventory inventory = chestInventories.get(clanName);
            PowerClans.getInstance().getLevelManager().handlingClanChest(inventory, clanName);

            return inventory;
        }

        Inventory inventory = Bukkit.createInventory(null,
                PowerClans.getInstance().CHEST_SIZE,
                StringUtility.getMessage(PowerClans.getInstance().CHEST_TITLE));

        String sql = "SELECT chest FROM clans WHERE name = ?;";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, clanName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String string = rs.getString("chest");
                    InventoryUtility.deserialize(inventory, string);
                    PowerClans.getInstance().getLevelManager().handlingClanChest(inventory, clanName);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        chestInventories.put(clanName, inventory);

        return inventory;
    }

    public void setClanBase(String clanName, Location location) {
        String sql = "UPDATE clans SET base = ? WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            String baseLocation = location.getWorld().getName() + "," + location.getX() + "," + location.getY() + ","
                    + location.getZ();
            stmt.setString(1, baseLocation);
            stmt.setString(2, clanName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delClanBase(String clanName) {
        String sql = "UPDATE clans SET base = NULL WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Location getClanBase(String clanName) {
        String sql = "SELECT base FROM clans WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String baseLocation = rs.getString("base");

                if (baseLocation == null) {
                    return null;
                }

                String[] parts = baseLocation.split(",");
                String worldName = parts[0];
                double x = Double.parseDouble(parts[1]);
                double y = Double.parseDouble(parts[2]);
                double z = Double.parseDouble(parts[3]);

                return new Location(Bukkit.getWorld(worldName), x, y, z);
            } else {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void withdrawClan(String clanName, int amount) {
        String sql = "UPDATE clans SET balance = balance - ? WHERE name = ? AND balance >= ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, amount);
            stmt.setString(2, clanName);
            stmt.setInt(3, amount);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void setClanBalance(String clanName, int newBalance) {
        String sql = "UPDATE clans SET balance = ? WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, newBalance);
            stmt.setString(2, clanName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void depositClan(String clanName, int amount) {
        String sql = "UPDATE clans SET balance = balance + ? WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, amount);
            stmt.setString(2, clanName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getClanBalance(String clanName) {
        String sql = "SELECT balance FROM clans WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("balance");
            } else {
                return 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getClanOwner(String clanName) {
        String sql = "SELECT owner FROM clans WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("owner");
            } else {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getClanZam(String clanName) {
        String sql = "SELECT zam FROM clans WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("zam");
            } else {
                return "-";
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void setClanZam(String clanName, String zam) {
        String sql = "UPDATE clans SET zam = ? WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, zam);
            stmt.setString(2, clanName);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void setClanOwner(String clanName, String newOwner) {
        String sql = "UPDATE clans SET owner = ? WHERE name = ?;";
        String currentOwner = getClanOwner(clanName);
        String clanZam = getClanZam(clanName);

        if (clanZam != null && clanZam.equals(newOwner)) {
            setClanZam(clanName, null);
        }

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, newOwner);
            stmt.setString(2, clanName);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        if (currentOwner != null && !currentOwner.equals(newOwner)) {
            setClanZam(clanName, currentOwner);
        }
    }

    public void removeZam(String clanName) {
        String sql = "UPDATE clans SET zam = NULL WHERE name = ?;";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, clanName);
            int rowsUpdated = stmt.executeUpdate();

            if (rowsUpdated == 0) {
                throw new RuntimeException("Clan not found: " + clanName);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> getClans() {
        String sql = "SELECT name FROM clans;";
        List<String> clanNames = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                clanNames.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return clanNames;
    }

    public List<String> getClansKills() {
        List<String> clans = getClans();

        Map<String, Integer> clanKillsMap = new HashMap<>();
        for (String clan : clans) {
            clanKillsMap.put(clan, getClanKills(clan));
        }

        clans.sort((clan1, clan2) -> Integer.compare(clanKillsMap.get(clan2), clanKillsMap.get(clan1)));

        return clans;
    }
}