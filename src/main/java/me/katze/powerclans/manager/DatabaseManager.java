package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.holder.ClanHolder;
import me.katze.powerclans.holder.PlayerHolder;
import me.katze.powerclans.utility.StringUtility;
import me.katze.powerclans.utility.InventoryUtility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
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
    private boolean mysql;

    private Map<String, ClanHolder> clanList = new HashMap<>();
    private Map<String, PlayerHolder> playerList = new HashMap<>();
    private Map<String, Inventory> chestInventories = new HashMap<>();
    private Map<String, ItemStack> customItems = new HashMap<>();

    public void connect() {
        FileConfiguration config = PowerClans.getInstance().getConfig();
        String type = config.getString("settings.database.type", "SQLite");

        try {
            mysql = type.equalsIgnoreCase("MySQL");
            if (!mysql && !type.equalsIgnoreCase("SQLite")) {
                throw new IllegalArgumentException("Unknown database type: " + type);
            }

            if (!mysql) {
                Class.forName("org.sqlite.JDBC");
                String path = "jdbc:sqlite:plugins/PowerClans/database.db";
                this.connection = DriverManager.getConnection(path);
            } else {
                loadMysqlDriver();

                String address = config.getString("settings.database.address", "localhost");
                String database = config.getString("settings.database.database", "my_database");
                String user = config.getString("settings.database.user", "root");
                String password = config.getString("settings.database.password", "");

                String[] hostParts = address.split(":");
                String host = hostParts[0];
                String port = hostParts.length > 1 ? hostParts[1] : "3306";

                String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&allowPublicKeyRetrieval=true&autoReconnect=true";
                this.connection = DriverManager.getConnection(url, user, password);
            }

            LOGGER.info("Database connection successful!");
        } catch (Exception e) {
            throw new RuntimeException("Database connection failed: " + e.getMessage(), e);
        }
    }

    private void loadMysqlDriver() throws ClassNotFoundException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            Class.forName("com.mysql.jdbc.Driver");
        }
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

    public void load() {
        clanList.clear();
        playerList.clear();
        customItems.clear();

        try {
            String sql = "SELECT * FROM clans;";
            try (PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("name");
                    String owner = rs.getString("owner");
                    String zam = rs.getString("zam");
                    String base = rs.getString("base");
                    String chest = rs.getString("chest");
                    int kills = rs.getInt("kills");
                    int deaths = rs.getInt("deaths");
                    boolean pvp = rs.getBoolean("pvp");
                    long balance = rs.getLong("balance");
                    long additionalPoints = rs.getLong("additional_points");
                    String prefixColor = rs.getString("prefix_color");
                    if (prefixColor == null || prefixColor.isEmpty()) {
                        prefixColor = "GRAY";
                    }


                    ClanHolder clanHolder = new ClanHolder(
                            owner, zam, base, chest,
                            kills, deaths, pvp, balance,
                            additionalPoints, prefixColor
                    );
                    clanList.put(name, clanHolder);
                }
            }
            LOGGER.info("Successfully loaded clans data");

            String sqlPlayers = "SELECT players.name AS player_name, clans.name AS clan_name, players.kills, players.deaths, players.mob_kills, players.block_breaks, players.block_placed, players.glow_color " +
                    "FROM players LEFT JOIN clans ON players.clan_id = clans.id;";
            try (PreparedStatement stmt = connection.prepareStatement(sqlPlayers)) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String name = rs.getString("player_name");
                    String clan = rs.getString("clan_name");
                    int kills = rs.getInt("kills");
                    int deaths = rs.getInt("deaths");
                    int mobKills = rs.getInt("mob_kills");
                    int blockBreaks = rs.getInt("block_breaks");
                    int blockPlaced = rs.getInt("block_placed");
                    String glowColor = rs.getString("glow_color");

                    PlayerHolder holder = new PlayerHolder(clan, kills, deaths, mobKills, blockBreaks, blockPlaced, glowColor);
                    playerList.put(name, holder);
                }
            }
            LOGGER.info("Successfully loaded players data");

            String sqlItems = "SELECT name, item FROM items;";
            try (PreparedStatement stmt = connection.prepareStatement(sqlItems)) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String name = rs.getString("name");
                    String serializedItem = rs.getString("item");
                    ItemStack itemStack = InventoryUtility.deserializeItemStack(serializedItem);
                    if (itemStack != null) {
                        customItems.put(name, itemStack);
                    } else {
                        LOGGER.warning("Could not deserialize item: " + name);
                    }
                }
            }
            LOGGER.info("Successfully loaded custom items data");

        } catch (SQLException e) {
            throw new RuntimeException("Error: " + e.getMessage(), e);
        }
    }

    public void save() {
        try {
            Statement stmt = connection.createStatement();
            stmt.executeUpdate("DELETE FROM players;");
            stmt.executeUpdate("DELETE FROM clans;");
            stmt.executeUpdate("DELETE FROM items;");

            for (Map.Entry<String, ClanHolder> entry : clanList.entrySet()) {
                String sql = "REPLACE INTO clans (name, owner, zam, base, chest, kills, deaths, pvp, balance, additional_points, prefix_color) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    ClanHolder h = entry.getValue();
                    ps.setString(1, entry.getKey());
                    ps.setString(2, h.getOwner());
                    ps.setString(3, h.getZam());
                    ps.setString(4, h.getBase());
                    ps.setString(5, h.getChest());
                    ps.setInt(6, h.getKills());
                    ps.setInt(7, h.getDeaths());
                    ps.setBoolean(8, h.isPvp());
                    ps.setLong(9, h.getBalance());
                    ps.setLong(10, h.getAdditionalPoints());
                    ps.setString(11, h.getPrefixColor());

                    ps.executeUpdate();
                }
            }

            Map<String, Integer> clanIds = new HashMap<>();
            ResultSet rs = stmt.executeQuery("SELECT id, name FROM clans;");
            while (rs.next()) {
                clanIds.put(rs.getString("name"), rs.getInt("id"));
            }

            for (Map.Entry<String, PlayerHolder> entry : playerList.entrySet()) {
                PlayerHolder h = entry.getValue();
                Integer clanId = clanIds.get(h.getClan());
                if (clanId == null) continue;

                String sql = "INSERT INTO players (name, kills, deaths, mob_kills, block_breaks, block_placed, clan_id, glow_color) VALUES (?, ?, ?, ?, ?, ?, ?, ?);";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    ps.setString(1, entry.getKey());
                    ps.setInt(2, h.getKills());
                    ps.setInt(3, h.getDeaths());
                    ps.setInt(4, h.getMobKills());
                    ps.setInt(5, h.getBlockBreaks());
                    ps.setInt(6, h.getBlockPlaced());
                    ps.setInt(7, clanId);
                    ps.setString(8, h.getGlowColor());
                    ps.executeUpdate();
                }
            }

            for (Map.Entry<String, ItemStack> entry : customItems.entrySet()) {
                String sql = "INSERT INTO items (name, item) VALUES (?, ?);";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    String serializedItem = InventoryUtility.serializerItemStack(entry.getValue());
                    if (serializedItem != null && !serializedItem.isEmpty()) {
                        ps.setString(1, entry.getKey());
                        ps.setString(2, serializedItem);
                        ps.executeUpdate();
                    } else {
                        LOGGER.warning("Could not serialize item for saving: " + entry.getKey());
                    }
                }
            }

            //LOGGER.info("Successfully saving players, clans, items data!");
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void createClan(String owner, String clanName) {
        ClanHolder clanHolder = new ClanHolder(
                owner,
                null,
                null,
                null,
                0,
                0,
                PowerClans.getInstance().getConfig().getBoolean("settings.default.pvp", false),
                0L,
                0L,
                PowerClans.getInstance().getLevelManager().getPrefixColorsForLevel(1).get(0)
        );

        clanList.put(clanName, clanHolder);
        playerList.put(owner, new PlayerHolder(clanName, 0, 0, 0, 0, 0, "none"));
    }

    public void createTable() {
        String pkClause = mysql
                ? "id INT PRIMARY KEY AUTO_INCREMENT, "
                : "id INTEGER PRIMARY KEY AUTOINCREMENT, ";

        String sqlClans = "CREATE TABLE IF NOT EXISTS clans ("
                + pkClause
                + "name TEXT NOT NULL, "
                + "owner TEXT NOT NULL, "
                + "zam TEXT, "
                + "base TEXT, "
                + "chest TEXT, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "pvp BOOLEAN NOT NULL DEFAULT 1, "
                + "balance BIGINT NOT NULL DEFAULT 0, "
                + "additional_points INTEGER NOT NULL DEFAULT 0, "
                + "prefix_color TEXT DEFAULT 'GRAY'"
                + ");";

        String sqlPlayers = "CREATE TABLE IF NOT EXISTS players ("
                + pkClause
                + "name TEXT NOT NULL, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "mob_kills INTEGER NOT NULL DEFAULT 0, "
                + "block_breaks INTEGER NOT NULL DEFAULT 0, "
                + "block_placed INTEGER NOT NULL DEFAULT 0, "
                + "glow_color TEXT, "
                + "clan_id INTEGER, "
                + "FOREIGN KEY (clan_id) REFERENCES clans(id)"
                + ");";

        String sqlCustomItems = "CREATE TABLE IF NOT EXISTS items ("
                + "name TEXT PRIMARY KEY NOT NULL, "
                + "item TEXT NOT NULL"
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
            stmt.execute(sqlCustomItems);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        if (mysql) {
            createMysqlTriggers();
        } else {
            try {
                Statement stmt = connection.createStatement();
                stmt.execute(sqlTriggerUpdateKillsInsert);
                stmt.execute(sqlTriggerUpdateDeathsInsert);
                stmt.execute(sqlTriggerUpdateKillsUpdate);
                stmt.execute(sqlTriggerUpdateDeathsUpdate);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void createMysqlTriggers() {
        // MySQL does not support CREATE TRIGGER IF NOT EXISTS, so check information_schema first.
        String[][] triggers = {
                {"update_kills_insert", "CREATE TRIGGER update_kills_insert AFTER INSERT ON players FOR EACH ROW UPDATE clans SET kills = kills + NEW.kills WHERE id = NEW.clan_id"},
                {"update_deaths_insert", "CREATE TRIGGER update_deaths_insert AFTER INSERT ON players FOR EACH ROW UPDATE clans SET deaths = deaths + NEW.deaths WHERE id = NEW.clan_id"},
                {"update_kills_update", "CREATE TRIGGER update_kills_update AFTER UPDATE ON players FOR EACH ROW UPDATE clans SET kills = kills + (NEW.kills - OLD.kills) WHERE id = NEW.clan_id"},
                {"update_deaths_update", "CREATE TRIGGER update_deaths_update AFTER UPDATE ON players FOR EACH ROW UPDATE clans SET deaths = deaths + (NEW.deaths - OLD.deaths) WHERE id = NEW.clan_id"}
        };

        try (Statement stmt = connection.createStatement()) {
            for (String[] trigger : triggers) {
                try (PreparedStatement check = connection.prepareStatement(
                        "SELECT 1 FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA = DATABASE() AND TRIGGER_NAME = ?")) {
                    check.setString(1, trigger[0]);
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) {
                            continue;
                        }
                    }
                }
                stmt.execute(trigger[1]);
            }
        } catch (SQLException e) {
            LOGGER.warning("Could not create MySQL triggers: " + e.getMessage());
        }
    }

    public void updateColumns() {
        if (!mysql) {
            return; // SQLite is dynamically typed, no ALTER needed
        }
        try {
            try (Statement stmt = connection.createStatement()) {
                // Пытаемся выполнить ALTER TABLE для изменения типа поля balance
                stmt.executeUpdate("ALTER TABLE clans MODIFY COLUMN balance BIGINT NOT NULL DEFAULT 0;");
                LOGGER.info("Successfully updated balance column to BIGINT");
            } catch (SQLException e) {
                // Если ошибка, возможно поле уже BIGINT или таблица не существует
                LOGGER.info("Balance column update not needed or already BIGINT: " + e.getMessage());
            }
        } catch (Exception e) {
            LOGGER.warning("Could not update balance column: " + e.getMessage());
        }
    }

    public void addCustomItem(String name, ItemStack itemStack) {
        if (name == null || name.trim().isEmpty() || itemStack == null) {
            return;
        }
        customItems.put(name, itemStack);
    }

    public ItemStack getCustomItem(String name) {
        return customItems.get(name);
    }

    public void deleteCustomItem(String name) {
        if (customItems.containsKey(name)) {
            customItems.remove(name);
        }
    }

    public Map<String, ItemStack> getCustomItems() {
        return customItems;
    }

    public boolean addItemToClanChest(String clanName, ItemStack itemToAdd) {
        if (itemToAdd == null || itemToAdd.getType() == Material.AIR) {
            return false;
        }

        if (!clanExists(clanName)) {
            return false;
        }

        Inventory clanChest = getClanChest(clanName);
        if (clanChest == null) {
            return false;
        }

        ItemStack itemToAddClone = itemToAdd.clone();
        HashMap<Integer, ItemStack> remainingItems = clanChest.addItem(itemToAddClone);

        if (remainingItems.isEmpty()) {
            saveClanChest(clanName, clanChest);
            return true;
        } else {
            return false;
        }
    }

    public PlayerHolder getUserPlayerHolder(String playerName) {
        for (String string : playerList.keySet()) {
            if (string.equals(playerName)) {
                return playerList.get(string);
            }
        }

        return null;
    }

    public ClanHolder getUserClanHolder(String playerName) {
        for (String string : playerList.keySet()) {
            if (string.equals(playerName)) {
                PlayerHolder playerHolder = playerList.get(string);

                for (String clanName : clanList.keySet()) {
                    if (clanName.equals(playerHolder.getClan())) {
                        return clanList.get(clanName);
                    }
                }
            }
        }

        return null;
    }

    // Users
    public void addUserKill(String playerName) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        playerHolder.setKills(
                playerHolder.getKills() + 1
        );
    }

    public void addUserKill(String playerName, int count) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        playerHolder.setKills(
                playerHolder.getKills() + count
        );
    }

    public void addUserDeath(String playerName) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        playerHolder.setDeaths(
                playerHolder.getDeaths() + 1
        );
    }

    public void addUserDeath(String playerName, int count) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        playerHolder.setDeaths(
                playerHolder.getDeaths() + count
        );
    }

    public void addMobKill(String playerName) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        playerHolder.setMobKills(
                playerHolder.getMobKills() + 1
        );
    }

    public void addBlockBreak(String playerName) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        playerHolder.setBlockBreaks(
                playerHolder.getBlockBreaks() + 1
        );
    }

    public void addBlockPlace(String playerName) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        playerHolder.setBlockPlaced(
                playerHolder.getBlockPlaced() + 1
        );
    }

    public int getClanMobKills(String clanName) {
        int count = 0;

        for (String player : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(player);

            if (playerHolder.getClan().equals(clanName)) {
                count += playerHolder.getMobKills();
            }
        }

        return count;
    }

    public int getClanBlocksBroken(String clanName) {
        int count = 0;

        for (String player : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(player);

            if (playerHolder.getClan().equals(clanName)) {
                count += playerHolder.getBlockBreaks();
            }
        }

        return count;
    }

    public int getClanBlocksPlaced(String clanName) {
        int count = 0;

        for (String player : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(player);

            if (playerHolder.getClan().equals(clanName)) {
                count += playerHolder.getBlockPlaced();
            }
        }

        return count;
    }


    public int getUserKills(String playerName) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        return playerHolder.getKills();
    }

    public int getUserDeaths(String playerName) {
        PlayerHolder playerHolder = getUserPlayerHolder(playerName);

        return playerHolder.getDeaths();
    }

    @Deprecated
    public String getUserClan(String playerName) {
        PlayerHolder holder = getUserPlayerHolder(playerName);
        return holder != null ? holder.getClan() : null;
    }

    @Deprecated
    public String getForceUserClan(String playerName) {
        return getUserClan(playerName);
    }

    public String getClanColorPrefix(String clan) {
        for (String clanName : clanList.keySet()) {
            if (clanName.equals(clan)) {
                return clanList.get(clanName).getPrefixColor();
            }
        }

        return null;
    }

    public String getClanFormattedColorPrefix(String clan) {
        for (String clanName : clanList.keySet()) {
            if (clanName.equals(clan)) {
                return StringUtility.getHexCodeByName(clanList.get(clanName).getPrefixColor());
            }
        }

        return null;
    }


    public void setClanColorPrefix(String clan, String color) {
        for (String clanName : clanList.keySet()) {
            if (clanName.equals(clan)) {
                clanList.get(clanName).setPrefixColor(color);
            }
        }
    }

    public boolean isClanOwner(String playerName) {
        String clanName = getForceUserClan(playerName);
        String owner = getClanOwner(clanName);

        return owner != null && owner.equals(playerName);
    }

    public void leaveUser(String playerName) {
        playerList.remove(playerName);
    }

    public void inviteUser(String playerName, String clanName) {
        playerList.put(
                playerName, new PlayerHolder(clanName, 0, 0, 0,0,0, "none")
        );
    }

    // Clan
    public List<String> getClanMembers(String clanName) {
        List<String> memberList = new ArrayList<>();

        for (String playerName : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(playerName);

            if (playerHolder.getClan().equals(clanName)) {
                memberList.add(playerName);
            }
        }

        if (memberList.isEmpty()) {
            return null;
        } else {
            return memberList;
        }
    }

    public int getClanKills(String clanName) {
        int result = 0;

        for (String playerName : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(playerName);

            if (playerHolder.getClan().equals(clanName)) {
                result += playerHolder.getKills();
            }
        }

        return result;
    }

    public long getClanAdditionalPoints(String clanName) {
        return clanList.get(clanName).getAdditionalPoints();
    }

    public void setClanAdditionalPoints(String clanName, long count) {
        clanList.get(clanName).setAdditionalPoints(count);
    }

    public int getClanDeaths(String clanName) {
        int result = 0;

        for (String playerName : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(playerName);

            if (playerHolder.getClan().equals(clanName)) {
                result += playerHolder.getDeaths();
            }
        }

        return result;
    }

    public int getClanMembersCount(String clanName) {
        int result = 0;

        for (String playerName : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(playerName);

            if (playerHolder.getClan().equals(clanName)) {
                result++;
            }
        }

        return result;
    }

    public void deleteClan(String clanName) {
        clanList.remove(clanName);

        List<String> toRemove = new ArrayList<>();
        for (Map.Entry<String, PlayerHolder> entry : playerList.entrySet()) {
            if (clanName.equals(entry.getValue().getClan())) {
                toRemove.add(entry.getKey());
            }
        }

        for (String playerName : toRemove) {
            playerList.remove(playerName);
        }
    }

    public boolean clanExists(String clanName) {
        return clanList.get(clanName) != null;
    }

    public void setGlowColor(String playerName, String color) {
        PlayerHolder playerHolder = playerList.get(playerName);

        playerHolder.setGlowColor(color);
    }

    public String getGlowColor(String playerName) {
        PlayerHolder playerHolder = playerList.get(playerName);

        String color = playerHolder.getGlowColor();
        return "none".equalsIgnoreCase(color) ? null : color;
    }

    @Deprecated
    public String getForceGlowColor(String playerName) {
        return getGlowColor(playerName);
    }

    public int getUserBlockBreaks(String playerName) {
        PlayerHolder playerHolder = playerList.get(playerName);

        return playerHolder.getBlockBreaks();
    }

    public int getUserBlockPlaced(String playerName) {
        PlayerHolder playerHolder = playerList.get(playerName);

        return playerHolder.getBlockPlaced();
    }

    public int getUserMobKills(String playerName) {
        PlayerHolder playerHolder = playerList.get(playerName);

        return playerHolder.getMobKills();
    }

    public boolean getPvp(String clanName) {
        return clanList.get(clanName).isPvp();
    }

    @Deprecated
    public boolean getForcePvp(String clanName) {
        return getPvp(clanName);
    }

    public void setPvp(String clanName, boolean status) {
        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setPvp(status);
    }

    public void saveClanChest(String clanName, Inventory inventory) {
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

        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setChest(serializedInventory);
    }

    public Inventory getClanChest(String clanName) {
        if (chestInventories.containsKey(clanName)) {
            Inventory inventory = chestInventories.get(clanName);
            PowerClans.getInstance().getLevelManager().handlingClanChest(inventory, clanName);

            return inventory;
        }

        Inventory inventory = Bukkit.createInventory(null,
                PowerClans.getInstance().CHEST_SIZE,
                StringUtility.getMessage(PowerClans.getInstance().CHEST_TITLE));

        ClanHolder clanHolder = clanList.get(clanName);

        String string = clanHolder.getChest();
        InventoryUtility.deserialize(inventory, string);
        PowerClans.getInstance().getLevelManager().handlingClanChest(inventory, clanName);

        chestInventories.put(clanName, inventory);

        return inventory;
    }

    public void setClanBase(String clanName, Location location) {
        String locationFormatted = location.getWorld().getName() + "," + location.getX() + "," + location.getY() + ","
                + location.getZ();

        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setBase(locationFormatted);
    }

    public void delClanBase(String clanName) {
        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setBase(null);
    }

    public Location getClanBase(String clanName) {
        ClanHolder clanHolder = clanList.get(clanName);

        String baseLocation = clanHolder.getBase();

        if (baseLocation == null) {
            return null;
        }

        String[] parts = baseLocation.split(",");
        String worldName = parts[0];
        double x = Double.parseDouble(parts[1]);
        double y = Double.parseDouble(parts[2]);
        double z = Double.parseDouble(parts[3]);

        return new Location(Bukkit.getWorld(worldName), x, y, z);
    }

    public void withdrawClan(String clanName, long amount) {
        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setBalance(
                clanHolder.getBalance() - amount
        );
    }

    public void setClanBalance(String clanName, long balance) {
        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setBalance(balance);
    }

    public void depositClan(String clanName, long amount) {
        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setBalance(
                clanHolder.getBalance() + amount
        );
    }

    public long getClanBalance(String clanName) {
        ClanHolder clanHolder = clanList.get(clanName);

        return clanHolder.getBalance();
    }

    public String getClanOwner(String clanName) {
        ClanHolder clanHolder = clanList.get(clanName);

        return clanHolder.getOwner();
    }

    public String getClanZam(String clanName) {
        ClanHolder clanHolder = clanList.get(clanName);

        if (clanHolder.getZam() == null) {
            return "-";
        }

        return clanHolder.getZam();
    }

    public void setClanZam(String clanName, String zam) {
        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setZam(zam);
    }

    public void setClanOwner(String clanName, String owner) {
        String currentOwner = getClanOwner(clanName);
        String clanZam = getClanZam(clanName);

        if (clanZam != null && clanZam.equals(owner)) {
            setClanZam(clanName, null);
        }

        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setOwner(owner);

        if (currentOwner != null && !currentOwner.equals(owner)) {
            setClanZam(clanName, currentOwner);
        }
    }

    public void removeZam(String clanName) {
        ClanHolder clanHolder = clanList.get(clanName);

        clanHolder.setZam(null);
    }

    @Deprecated
    public List<String> getClans() {
        List<String> clans = new ArrayList<>();

        for (String string : clanList.keySet()) {
            clans.add(string);
        }

        return clans;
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