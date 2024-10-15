package me.katze.powerclans.manager;


import lombok.SneakyThrows;
import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.ColorUtility;
import me.katze.powerclans.utility.InventoryUtility;
import me.katze.powerclans.utility.PrefixUtility;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;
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
    public void createClan(String owner, String clanName, String clanPrefix) {
        String sqlClan = "INSERT INTO clans (name, prefix, owner, color) VALUES (?, ?, ?, ?);";

        PreparedStatement stmt = connection.prepareStatement(sqlClan, Statement.RETURN_GENERATED_KEYS);
        stmt.setString(1, clanName);
        stmt.setString(2, clanPrefix);
        stmt.setString(3, owner);
        stmt.setString(4, "default");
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
                + "prefix TEXT NOT NULL, "
                + "color TEXT NOT NULL DEFAULT 'default', "
                + "owner TEXT NOT NULL, "
                + "chest TEXT, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "pvp BOOLEAN NOT NULL DEFAULT 1"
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
        String string = InventoryUtility.serializer(inventory);
        String sql = "UPDATE clans SET chest = ? WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, string);
        stmt.setString(2, clanName);
        stmt.executeUpdate();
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

        return inventory;
    }

    @SneakyThrows
    public void setPrefix(String clanName, String newPrefix) {
        String sql = "UPDATE clans SET prefix = ? WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, newPrefix);
        stmt.setString(2, clanName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public void resetPrefix(String clanName) {
        String sql = "UPDATE clans SET prefix = name WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public String getPrefix(String clanName) {
        String sql = "SELECT prefix FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getString("prefix");
        } else {
            return clanName;
        }
    }

    @SneakyThrows
    public void setColor(String clanName, String colorName) {
        String sql = "UPDATE clans SET color = ? WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, colorName);
        stmt.setString(2, clanName);
        stmt.executeUpdate();
    }

    @SneakyThrows
    public String getColor(String clanName) {
        String sql = "SELECT color FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            String colorName = rs.getString("color");
            return PrefixUtility.getColor(colorName);
        } else {
            return PrefixUtility.getColor("default");
        }
    }

    @SneakyThrows
    public String getPrefixColor(String clanName) {
        String sql = "SELECT prefix, color FROM clans WHERE name = ?;";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, clanName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            String prefix = rs.getString("prefix");
            String colorName = rs.getString("color");
            String colorCode = PrefixUtility.getColor(colorName);
            return colorCode + prefix;
        } else {
            return null;
        }
    }
}