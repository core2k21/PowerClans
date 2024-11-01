package me.katze.powerclans.manager;


import lombok.SneakyThrows;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import me.katze.powerclans.utility.InventoryUtility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.sql.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger("PowerClans");

    private Connection connection;

    @SneakyThrows
    public void connect() {
        Class.forName("org.sqlite.JDBC");
        this.connection = DriverManager.getConnection("jdbc:sqlite:plugins/PowerClans/database.db");
        LOGGER.info("Database connection successful!");
    }


    @SneakyThrows
    public void disconnect() {
        if (connection != null) {
            connection.close();
            LOGGER.info("Database connection closed.");
        }
    }

    @SneakyThrows
    public void createClan(String owner, String clanName) {
        String sqlClan = "INSERT INTO clans (name, owner, balance) VALUES (?, ?, 0);";

        PreparedStatement stmt = connection.prepareStatement(sqlClan, Statement.RETURN_GENERATED_KEYS);
        stmt.setString(1, clanName);
        stmt.setString(2, owner);
        stmt.executeUpdate();

        ResultSet generatedKeys = stmt.getGeneratedKeys();
        if (generatedKeys.next()) {
            int clanId = generatedKeys.getInt(1);

            String sqlPlayer = "INSERT INTO players (name, kills, deaths, ranks, clan_id) VALUES (?, ?, ?, ?, ?);";
            PreparedStatement stmtPlayer = connection.prepareStatement(sqlPlayer);
            stmtPlayer.setString(1, owner);
            stmtPlayer.setInt(2, 0);
            stmtPlayer.setInt(3, 0);
            stmtPlayer.setString(4, "Owner");
            stmtPlayer.setInt(5, clanId);
            stmtPlayer.executeUpdate();
        }
    }


    @SneakyThrows
    public void createTable() {
        String sqlClans = "CREATE TABLE IF NOT EXISTS clans ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "owner TEXT NOT NULL, "
                + "base TEXT, "
                + "chest TEXT, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "pvp BOOLEAN NOT NULL DEFAULT 1, "
                + "balance INTEGER NOT NULL DEFAULT 0"
                + ");";

        String sqlPlayers = "CREATE TABLE IF NOT EXISTS players ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "ranks TEXT NOT NULL, "
                + "clan_id INTEGER, "
                + "FOREIGN KEY (clan_id) REFERENCES clans(id)"
                + ");";

        String sqlTriggerUpdateKills = "CREATE TRIGGER IF NOT EXISTS update_kills AFTER INSERT ON players "
                + "BEGIN "
                + "UPDATE clans SET kills = kills + NEW.kills WHERE id = NEW.clan_id; "
                + "END;";

        String sqlTriggerUpdateDeaths = "CREATE TRIGGER IF NOT EXISTS update_deaths AFTER INSERT ON players "
                + "BEGIN "
                + "UPDATE clans SET deaths = deaths + NEW.deaths WHERE id = NEW.clan_id; "
                + "END;";

        Statement stmt = connection.createStatement();
        stmt.execute(sqlClans);
        stmt.execute(sqlPlayers);
        stmt.execute(sqlTriggerUpdateKills);
        stmt.execute(sqlTriggerUpdateDeaths);
    }

    // Users
    @SneakyThrows
    public void addUserKill(String playerName) {
        String sql = "UPDATE players SET kills = kills + 1 WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, playerName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public void addUserDeath(String playerName) {
        String sql = "UPDATE players SET deaths = deaths + 1 WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, playerName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public int getUserKills(String playerName) {
        String sql = "SELECT kills FROM players WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, playerName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getInt("kills");
        } else {
            return 0;
        }
    }

    @SneakyThrows
    public int getUserDeaths(String playerName) {
        String sql = "SELECT deaths FROM players WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, playerName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getInt("deaths");
        } else {
            return 0;
        }
    }


    @SneakyThrows
    public String getUserClan(String playerName) {
        String sql = "SELECT clans.name FROM clans INNER JOIN players ON clans.id = players.clan_id WHERE players.name = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, playerName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getString("name");
        } else {
            return null;
        }
    }

    @SneakyThrows
    public boolean isClanOwner(String playerName) {
        String sql = "SELECT COUNT(*) FROM clans WHERE owner = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, playerName);

        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }

        return false;
    }

    @SneakyThrows
    public void leaveUser(String playerName) {
        String deletePlayerSql = "DELETE FROM players WHERE name = ?;";
        PreparedStatement deletePlayerStmt = connection.prepareStatement(deletePlayerSql);
        deletePlayerStmt.setString(1, playerName);
        deletePlayerStmt.executeUpdate();
    }

    @SneakyThrows
    public void inviteUser(String playerName, String clanName) {
        String getClanIdSql = "SELECT id FROM clans WHERE name = ?;";
        PreparedStatement getClanIdStmt = connection.prepareStatement(getClanIdSql);
        getClanIdStmt.setString(1, clanName);
        ResultSet rs = getClanIdStmt.executeQuery();

        if (rs.next()) {
            int clanId = rs.getInt("id");

            String insertPlayerSql = "INSERT INTO players (name, kills, deaths, ranks, clan_id) VALUES (?, ?, ?, ?, ?);";
            PreparedStatement insertPlayerStmt = connection.prepareStatement(insertPlayerSql);
            insertPlayerStmt.setString(1, playerName);
            insertPlayerStmt.setInt(2, 0);
            insertPlayerStmt.setInt(3, 0);
            insertPlayerStmt.setString(4, "Member");
            insertPlayerStmt.setInt(5, clanId);
            insertPlayerStmt.executeUpdate();
        }
    }

    // Clan
    @SneakyThrows
    public List<String> getClanMembers(String clanName) {
        String sql = "SELECT name FROM players WHERE clan_id = (SELECT id FROM clans WHERE name = ?)";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        List<String> users = new ArrayList<>();
        while (rs.next()) {
            users.add(rs.getString("name"));
        }
        return users;
    }

    @SneakyThrows
    public int getClanKills(String clanName) {
        String sql = "SELECT SUM(kills) FROM clans WHERE name = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();
        return rs.next() ? rs.getInt(1) : 0;
    }

    @SneakyThrows
    public int getClanDeaths(String clanName) {
        String sql = "SELECT SUM(deaths) FROM clans WHERE name = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();
        return rs.next() ? rs.getInt(1) : 0;
    }

    @SneakyThrows
    public int getClanMembersCount(String clanName) {
        String sql = "SELECT COUNT(*) FROM players WHERE clan_id = (SELECT id FROM clans WHERE name = ?)";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();
        return rs.next() ? rs.getInt(1) : 0;
    }

    @SneakyThrows
    public void deleteClan(String clanName) {
        String getClanIdSql = "SELECT id FROM clans WHERE name = ?;";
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
    }
    @SneakyThrows
    public boolean clanExists(String clanName) {
        String sql = "SELECT COUNT(*) FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getInt(1) > 0;
        }

        return false;
    }

    @SneakyThrows
    public boolean getPvp(String clanName) {
        String sql = "SELECT pvp FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getBoolean("pvp");
        } else {
            return false;
        }
    }

    @SneakyThrows
    public void setPvp(String clanName, boolean status) {
        String sql = "UPDATE clans SET pvp = ? WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setBoolean(1, status);
        stmt.setString(2, clanName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public void saveClanChest(String clanName, Inventory inventory) {

        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack item = inventory.getItem(i);

            if (item != null && item.getType() == Material.BARRIER) {
                ItemMeta meta = item.getItemMeta();

                if (meta != null && meta.hasDisplayName() && meta.getDisplayName().equals(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("settings.chest.item-block.name")))) {
                    inventory.setItem(i, null);
                }
            }
        }

        String string = InventoryUtility.serializer(inventory);

        String sql = "UPDATE clans SET chest = ? WHERE name = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            connection.setAutoCommit(false);

            stmt.setString(1, string);
            stmt.setString(2, clanName);
            stmt.executeUpdate();

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }


    @SneakyThrows
    public Inventory getClanChest(String clanName) {
        Inventory inventory = Bukkit.createInventory(null, PowerClans.getInstance().getConfig().getInt("settings.chest.size"), (ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("settings.chest.title"))));
        String sql = "SELECT chest FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        String string = rs.getString("chest");

        InventoryUtility.deserialize(inventory, string);

        if (PowerClans.getInstance().getConfig().getBoolean("settings.chest.levels.enabled")) {
            int clanLevel = PowerClans.getInstance().levelManager.getClanLevel(clanName);

            int level1 = PowerClans.getInstance().getConfig().getInt("settings.chest.levels.rows.level-1");
            int level5 = PowerClans.getInstance().getConfig().getInt("settings.chest.levels.rows.level-5");
            int level10 = PowerClans.getInstance().getConfig().getInt("settings.chest.levels.rows.level-10");
            int level15 = PowerClans.getInstance().getConfig().getInt("settings.chest.levels.rows.level-15");
            int level20 = PowerClans.getInstance().getConfig().getInt("settings.chest.levels.rows.level-20");
            int level25 = PowerClans.getInstance().getConfig().getInt("settings.chest.levels.rows.level-25");

            int rowsToKeep = 0;
            if (clanLevel >= 25) {
                rowsToKeep = level25;
            } else if (clanLevel >= 20) {
                rowsToKeep = level20;
            } else if (clanLevel >= 15) {
                rowsToKeep = level15;
            } else if (clanLevel >= 10) {
                rowsToKeep = level10;
            } else if (clanLevel >= 5) {
                rowsToKeep = level5;
            } else {
                rowsToKeep = level1;
            }

            int rowSize = 9;

            ItemStack barrierItem = new ItemStack(Material.BARRIER);
            ItemMeta barrierMeta = barrierItem.getItemMeta();

            barrierMeta.setDisplayName(ColorUtility.getMsg(PowerClans.getInstance().getConfig().getString("settings.chest.item-block.name")));
            barrierItem.setItemMeta(barrierMeta);

            for (int i = rowsToKeep * rowSize; i < inventory.getSize(); i++) {
                inventory.setItem(i, barrierItem);
            }
        }

        return inventory;
    }

    @SneakyThrows
    public void setClanBase(String clanName, Location location) {
        String sql = "UPDATE clans SET base = ? WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);

        String baseLocation = location.getWorld().getName() + "," + location.getX() + "," + location.getY() + "," + location.getZ();
        stmt.setString(1, baseLocation);
        stmt.setString(2, clanName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public Location getClanBase(String clanName) {
        String sql = "SELECT base FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            String baseLocation = rs.getString("base");
            String[] parts = baseLocation.split(",");
            String worldName = parts[0];
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);

            return new Location(Bukkit.getWorld(worldName), x, y, z);
        } else {
            return null;
        }
    }

    @SneakyThrows
    public void withdrawClan(String clanName, int amount) {
        String sql = "UPDATE clans SET balance = balance - ? WHERE name = ? AND balance >= ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, amount);
        stmt.setString(2, clanName);
        stmt.setInt(3, amount);

        stmt.executeUpdate();
    }

    @SneakyThrows
    public void setClanBalance(String clanName, int newBalance) {
        String sql = "UPDATE clans SET balance = ? WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, newBalance);
        stmt.setString(2, clanName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public void depositClan(String clanName, int amount) {
        String sql = "UPDATE clans SET balance = balance + ? WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, amount);
        stmt.setString(2, clanName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public int getClanBalance(String clanName) {
        String sql = "SELECT balance FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getInt("balance");
        } else {
            return 0;
        }
    }

    @SneakyThrows
    public String getClanOwner(String clanName) {
        String sql = "SELECT owner FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getString("owner");
        } else {
            return null;
        }
    }

    @SneakyThrows
    public List<String> getClans() {
        String sql = "SELECT name FROM clans;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        List<String> clanNames = new ArrayList<>();

        while (rs.next()) {
            clanNames.add(rs.getString("name"));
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