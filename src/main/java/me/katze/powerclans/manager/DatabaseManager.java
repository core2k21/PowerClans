package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.database.Database;
import me.katze.powerclans.database.SchemaMigrator;
import me.katze.powerclans.holder.ClanHolder;
import me.katze.powerclans.holder.PlayerHolder;
import me.katze.powerclans.utility.StringUtility;
import me.katze.powerclans.utility.InventoryUtility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.sql.*;

import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger("PowerClans");
    private Database database;

    private Map<String, ClanHolder> clanList = new HashMap<>();
    private Map<String, PlayerHolder> playerList = new HashMap<>();
    private Map<String, Inventory> chestInventories = new HashMap<>();
    private Map<String, ItemStack> customItems = new HashMap<>();

    public synchronized void connect() {
        if (database == null) {
            database = new Database(PowerClans.getInstance());
        }
        database.connect();
    }

    public synchronized void disconnect() {
        if (database != null) {
            database.close();
            LOGGER.info("Database connection closed.");
        }
    }

    private synchronized boolean ensureConnection() {
        if (database != null && database.isConnected()) {
            return true;
        }
        LOGGER.warning("Database connection lost, reconnecting...");
        try {
            connect();
            createSchemaInternal();
            return true;
        } catch (Exception e) {
            LOGGER.severe("Could not reconnect to database: " + e.getMessage());
            return false;
        }
    }

    public synchronized void load() {
        if (!ensureConnection()) {
            throw new RuntimeException("Database connection is not available");
        }
        try {
            loadInternal();
        } catch (SQLException e) {
            if (isSchemaError(e)) {
                LOGGER.warning("Database schema is incomplete, recreating tables and retrying load...");
                try {
                    createSchemaInternal();
                    loadInternal();
                    return;
                } catch (SQLException retryError) {
                    throw new RuntimeException("Error loading database: " + retryError.getMessage(), retryError);
                }
            }
            throw new RuntimeException("Error loading database: " + e.getMessage(), e);
        }
    }

    private void loadInternal() throws SQLException {
        clanList.clear();
        playerList.clear();
        customItems.clear();

        try (Connection connection = database.getConnection()) {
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
        }
    }

    public static class DataSnapshot {
        private final Map<String, ClanHolder> clans;
        private final Map<String, PlayerHolder> players;
        private final Map<String, ItemStack> items;

        DataSnapshot(Map<String, ClanHolder> clans, Map<String, PlayerHolder> players, Map<String, ItemStack> items) {
            this.clans = clans;
            this.players = players;
            this.items = items;
        }
    }

    public DataSnapshot snapshot() {
        Map<String, ClanHolder> clans = new HashMap<>();
        for (Map.Entry<String, ClanHolder> entry : clanList.entrySet()) {
            ClanHolder h = entry.getValue();
            clans.put(entry.getKey(), new ClanHolder(h.getOwner(), h.getZam(), h.getBase(), h.getChest(),
                    h.getKills(), h.getDeaths(), h.isPvp(), h.getBalance(), h.getAdditionalPoints(), h.getPrefixColor()));
        }
        Map<String, PlayerHolder> players = new HashMap<>();
        for (Map.Entry<String, PlayerHolder> entry : playerList.entrySet()) {
            PlayerHolder h = entry.getValue();
            players.put(entry.getKey(), new PlayerHolder(h.getClan(), h.getKills(), h.getDeaths(),
                    h.getMobKills(), h.getBlockBreaks(), h.getBlockPlaced(), h.getGlowColor()));
        }
        return new DataSnapshot(clans, players, new HashMap<>(customItems));
    }

    public void save() {
        save(snapshot());
    }

    public synchronized void save(DataSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        if (!ensureConnection()) {
            LOGGER.severe("Could not save data: database connection is not available");
            return;
        }
        try {
            saveInternal(snapshot);
        } catch (SQLException e) {
            if (isSchemaError(e)) {
                LOGGER.warning("Database schema is incomplete, recreating tables and retrying save...");
                try {
                    createSchemaInternal();
                    saveInternal(snapshot);
                    return;
                } catch (SQLException retryError) {
                    LOGGER.severe("Error saving data: " + retryError.getMessage());
                    retryError.printStackTrace();
                    return;
                }
            }
            LOGGER.severe("Error saving data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveInternal(DataSnapshot snapshot) throws SQLException {
        try (Connection connection = database.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            try {
                connection.setAutoCommit(false);

                Map<String, int[]> clanStats = new HashMap<>();
                for (PlayerHolder h : snapshot.players.values()) {
                    if (h.getClan() == null) {
                        continue;
                    }
                    int[] stats = clanStats.computeIfAbsent(h.getClan(), k -> new int[2]);
                    stats[0] += h.getKills();
                    stats[1] += h.getDeaths();
                }

                Set<String> existingClans = getNames(connection, "SELECT name FROM clans;");
                for (Map.Entry<String, ClanHolder> entry : snapshot.clans.entrySet()) {
                    ClanHolder h = entry.getValue();
                    int[] stats = clanStats.get(entry.getKey());
                    int kills = stats != null ? stats[0] : h.getKills();
                    int deaths = stats != null ? stats[1] : h.getDeaths();

                    boolean updated;
                    try (PreparedStatement ps = connection.prepareStatement(
                            "UPDATE clans SET owner = ?, zam = ?, base = ?, chest = ?, kills = ?, deaths = ?, pvp = ?, balance = ?, additional_points = ?, prefix_color = ? WHERE name = ?;")) {
                        ps.setString(1, h.getOwner());
                        ps.setString(2, h.getZam());
                        ps.setString(3, h.getBase());
                        ps.setString(4, h.getChest());
                        ps.setInt(5, kills);
                        ps.setInt(6, deaths);
                        ps.setBoolean(7, h.isPvp());
                        ps.setLong(8, h.getBalance());
                        ps.setLong(9, h.getAdditionalPoints());
                        ps.setString(10, h.getPrefixColor());
                        ps.setString(11, entry.getKey());
                        updated = ps.executeUpdate() > 0;
                    }
                    if (!updated) {
                        try (PreparedStatement ps = connection.prepareStatement(
                                "INSERT INTO clans (name, owner, zam, base, chest, kills, deaths, pvp, balance, additional_points, prefix_color) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);")) {
                            ps.setString(1, entry.getKey());
                            ps.setString(2, h.getOwner());
                            ps.setString(3, h.getZam());
                            ps.setString(4, h.getBase());
                            ps.setString(5, h.getChest());
                            ps.setInt(6, kills);
                            ps.setInt(7, deaths);
                            ps.setBoolean(8, h.isPvp());
                            ps.setLong(9, h.getBalance());
                            ps.setLong(10, h.getAdditionalPoints());
                            ps.setString(11, h.getPrefixColor());
                            ps.executeUpdate();
                        }
                    }
                }

                Map<String, Integer> clanIds = new HashMap<>();
                try (Statement stmt = connection.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT id, name FROM clans;")) {
                    while (rs.next()) {
                        clanIds.put(rs.getString("name"), rs.getInt("id"));
                    }
                }

                Set<String> existingPlayers = getNames(connection, "SELECT name FROM players;");
                for (Map.Entry<String, PlayerHolder> entry : snapshot.players.entrySet()) {
                    PlayerHolder h = entry.getValue();
                    Integer clanId = h.getClan() == null ? null : clanIds.get(h.getClan());

                    boolean updated;
                    try (PreparedStatement ps = connection.prepareStatement(
                            "UPDATE players SET kills = ?, deaths = ?, mob_kills = ?, block_breaks = ?, block_placed = ?, clan_id = ?, glow_color = ? WHERE name = ?;")) {
                        ps.setInt(1, h.getKills());
                        ps.setInt(2, h.getDeaths());
                        ps.setInt(3, h.getMobKills());
                        ps.setInt(4, h.getBlockBreaks());
                        ps.setInt(5, h.getBlockPlaced());
                        if (clanId == null) {
                            ps.setNull(6, Types.INTEGER);
                        } else {
                            ps.setInt(6, clanId);
                        }
                        ps.setString(7, h.getGlowColor());
                        ps.setString(8, entry.getKey());
                        updated = ps.executeUpdate() > 0;
                    }
                    if (!updated) {
                        try (PreparedStatement ps = connection.prepareStatement(
                                "INSERT INTO players (name, kills, deaths, mob_kills, block_breaks, block_placed, clan_id, glow_color) VALUES (?, ?, ?, ?, ?, ?, ?, ?);")) {
                            ps.setString(1, entry.getKey());
                            ps.setInt(2, h.getKills());
                            ps.setInt(3, h.getDeaths());
                            ps.setInt(4, h.getMobKills());
                            ps.setInt(5, h.getBlockBreaks());
                            ps.setInt(6, h.getBlockPlaced());
                            if (clanId == null) {
                                ps.setNull(7, Types.INTEGER);
                            } else {
                                ps.setInt(7, clanId);
                            }
                            ps.setString(8, h.getGlowColor());
                            ps.executeUpdate();
                        }
                    }
                }

                Set<String> existingItems = getNames(connection, "SELECT name FROM items;");
                for (Map.Entry<String, ItemStack> entry : snapshot.items.entrySet()) {
                    String serializedItem = InventoryUtility.serializerItemStack(entry.getValue());
                    if (serializedItem == null || serializedItem.isEmpty()) {
                        LOGGER.warning("Could not serialize item for saving: " + entry.getKey());
                        continue;
                    }
                    boolean updated;
                    try (PreparedStatement ps = connection.prepareStatement("UPDATE items SET item = ? WHERE name = ?;")) {
                        ps.setString(1, serializedItem);
                        ps.setString(2, entry.getKey());
                        updated = ps.executeUpdate() > 0;
                    }
                    if (!updated) {
                        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO items (name, item) VALUES (?, ?);")) {
                            ps.setString(1, entry.getKey());
                            ps.setString(2, serializedItem);
                            ps.executeUpdate();
                        }
                    }
                }

                for (String name : existingPlayers) {
                    if (!snapshot.players.containsKey(name)) {
                        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM players WHERE name = ?;")) {
                            ps.setString(1, name);
                            ps.executeUpdate();
                        }
                    }
                }
                for (String name : existingItems) {
                    if (!snapshot.items.containsKey(name)) {
                        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM items WHERE name = ?;")) {
                            ps.setString(1, name);
                            ps.executeUpdate();
                        }
                    }
                }
                for (String name : existingClans) {
                    if (!snapshot.clans.containsKey(name)) {
                        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM clans WHERE name = ?;")) {
                            ps.setString(1, name);
                            ps.executeUpdate();
                        }
                    }
                }

                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    LOGGER.severe("Database rollback failed: " + rollbackError.getMessage());
                }
                throw e;
            } finally {
                try {
                    connection.setAutoCommit(oldAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private Set<String> getNames(Connection connection, String sql) throws SQLException {
        Set<String> names = new HashSet<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                names.add(rs.getString(1));
            }
        }
        return names;
    }

    private boolean isSchemaError(SQLException e) {
        SQLException current = e;
        while (current != null) {
            int code = current.getErrorCode();
            String state = current.getSQLState();
            if (code == 1146 || code == 1054 || "42S02".equals(state) || "42S22".equals(state)) {
                return true;
            }
            String message = current.getMessage();
            if (message != null) {
                String lower = message.toLowerCase(Locale.ROOT);
                if (lower.contains("no such table") || lower.contains("no such column")
                        || (lower.contains("table") && lower.contains("doesn't exist"))
                        || (lower.contains("column") && lower.contains("unknown"))) {
                    return true;
                }
            }
            current = current.getNextException();
        }
        return false;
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

    public synchronized void createTable() {
        if (!ensureConnection()) {
            throw new RuntimeException("Database connection is not available");
        }
        try {
            createSchemaInternal();
        } catch (SQLException e) {
            throw new RuntimeException("Error creating database tables: " + e.getMessage(), e);
        }
    }

    private void createSchemaInternal() throws SQLException {
        try (Connection connection = database.getConnection()) {
            SchemaMigrator.ensureSchema(connection, database.getDialect());
        }
    }

    @Deprecated
    public void updateColumns() {
        // Schema is migrated automatically by SchemaMigrator.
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

            if (clanName != null && clanName.equals(playerHolder.getClan())) {
                count += playerHolder.getMobKills();
            }
        }

        return count;
    }

    public int getClanBlocksBroken(String clanName) {
        int count = 0;

        for (String player : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(player);

            if (clanName != null && clanName.equals(playerHolder.getClan())) {
                count += playerHolder.getBlockBreaks();
            }
        }

        return count;
    }

    public int getClanBlocksPlaced(String clanName) {
        int count = 0;

        for (String player : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(player);

            if (clanName != null && clanName.equals(playerHolder.getClan())) {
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

            if (clanName != null && clanName.equals(playerHolder.getClan())) {
                memberList.add(playerName);
            }
        }

        return memberList;
    }

    public int getClanKills(String clanName) {
        int result = 0;

        for (String playerName : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(playerName);

            if (clanName != null && clanName.equals(playerHolder.getClan())) {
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

            if (clanName != null && clanName.equals(playerHolder.getClan())) {
                result += playerHolder.getDeaths();
            }
        }

        return result;
    }

    public int getClanMembersCount(String clanName) {
        int result = 0;

        for (String playerName : playerList.keySet()) {
            PlayerHolder playerHolder = playerList.get(playerName);

            if (clanName != null && clanName.equals(playerHolder.getClan())) {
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