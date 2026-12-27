package me.katze.powerclans.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

public class SchemaMigrator {
    private static final Logger LOGGER = Logger.getLogger("PowerClans");
    private static final String[] LEGACY_TRIGGERS = {
            "update_kills_insert", "update_deaths_insert", "update_kills_update", "update_deaths_update"
    };

    public static void ensureSchema(Connection connection, DatabaseDialect dialect) throws SQLException {
        ensureTable(connection, "clans", createClansSql(dialect), clanColumns(dialect));
        ensureTable(connection, "players", createPlayersSql(dialect), playerColumns(dialect));
        ensureTable(connection, "items", createItemsSql(dialect), itemColumns(dialect));
        dropLegacyTriggers(connection, dialect);
        if (dialect.isMysqlFamily()) {
            upgradeMysqlTypes(connection);
        }
    }

    private static String createClansSql(DatabaseDialect d) {
        return "CREATE TABLE IF NOT EXISTS clans ("
                + d.primaryKeyColumn() + ", "
                + "name " + d.nameType() + " NOT NULL, "
                + "owner " + d.nameType() + " NOT NULL, "
                + "zam " + d.nameType() + ", "
                + "base " + d.shortTextType() + ", "
                + "chest " + d.longTextType() + ", "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "pvp BOOLEAN NOT NULL DEFAULT TRUE, "
                + "balance BIGINT NOT NULL DEFAULT 0, "
                + "additional_points BIGINT NOT NULL DEFAULT 0, "
                + "prefix_color " + d.colorColumnDefinition()
                + ");";
    }

    private static String createPlayersSql(DatabaseDialect d) {
        return "CREATE TABLE IF NOT EXISTS players ("
                + d.primaryKeyColumn() + ", "
                + "name " + d.nameType() + " NOT NULL, "
                + "kills INTEGER NOT NULL DEFAULT 0, "
                + "deaths INTEGER NOT NULL DEFAULT 0, "
                + "mob_kills INTEGER NOT NULL DEFAULT 0, "
                + "block_breaks INTEGER NOT NULL DEFAULT 0, "
                + "block_placed INTEGER NOT NULL DEFAULT 0, "
                + "glow_color " + d.colorType() + ", "
                + "clan_id INTEGER, "
                + "FOREIGN KEY (clan_id) REFERENCES clans(id)"
                + ");";
    }

    private static String createItemsSql(DatabaseDialect d) {
        return "CREATE TABLE IF NOT EXISTS items ("
                + "name " + d.keyType() + " PRIMARY KEY NOT NULL, "
                + "item " + d.longTextType() + " NOT NULL"
                + ");";
    }

    private static Map<String, String> clanColumns(DatabaseDialect d) {
        Map<String, String> columns = new LinkedHashMap<>();
        columns.put("name", d.nameType() + " NOT NULL DEFAULT ''");
        columns.put("owner", d.nameType() + " NOT NULL DEFAULT ''");
        columns.put("zam", d.nameType());
        columns.put("base", d.shortTextType());
        columns.put("chest", d.longTextType());
        columns.put("kills", "INTEGER NOT NULL DEFAULT 0");
        columns.put("deaths", "INTEGER NOT NULL DEFAULT 0");
        columns.put("pvp", "BOOLEAN NOT NULL DEFAULT TRUE");
        columns.put("balance", "BIGINT NOT NULL DEFAULT 0");
        columns.put("additional_points", "BIGINT NOT NULL DEFAULT 0");
        columns.put("prefix_color", d.colorColumnDefinition());
        return columns;
    }

    private static Map<String, String> playerColumns(DatabaseDialect d) {
        Map<String, String> columns = new LinkedHashMap<>();
        columns.put("name", d.nameType() + " NOT NULL DEFAULT ''");
        columns.put("kills", "INTEGER NOT NULL DEFAULT 0");
        columns.put("deaths", "INTEGER NOT NULL DEFAULT 0");
        columns.put("mob_kills", "INTEGER NOT NULL DEFAULT 0");
        columns.put("block_breaks", "INTEGER NOT NULL DEFAULT 0");
        columns.put("block_placed", "INTEGER NOT NULL DEFAULT 0");
        columns.put("glow_color", d.colorType());
        columns.put("clan_id", "INTEGER");
        return columns;
    }

    private static Map<String, String> itemColumns(DatabaseDialect d) {
        Map<String, String> columns = new LinkedHashMap<>();
        columns.put("name", d.keyType() + " NOT NULL DEFAULT ''");
        columns.put("item", d.longTextType());
        return columns;
    }

    private static void ensureTable(Connection connection, String table, String createSql, Map<String, String> columns)
            throws SQLException {
        if (!tableExists(connection, table)) {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(createSql);
                LOGGER.info("Created database table: " + table);
            }
            return;
        }

        Set<String> existing = getColumns(connection, table);
        for (Map.Entry<String, String> entry : columns.entrySet()) {
            if (existing.contains(entry.getKey().toLowerCase(Locale.ROOT))) {
                continue;
            }
            String sql = "ALTER TABLE " + table + " ADD COLUMN " + entry.getKey() + " " + entry.getValue() + ";";
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(sql);
                LOGGER.info("Added missing column " + table + "." + entry.getKey());
            }
        }
    }

    private static boolean tableExists(Connection connection, String table) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, "%", null)) {
            while (rs.next()) {
                String name = rs.getString("TABLE_NAME");
                if (name != null && name.equalsIgnoreCase(table)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Set<String> getColumns(Connection connection, String table) throws SQLException {
        Set<String> columns = new HashSet<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM " + table + " WHERE 1 = 0")) {
            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                columns.add(meta.getColumnName(i).toLowerCase(Locale.ROOT));
            }
        }
        return columns;
    }

    private static void dropLegacyTriggers(Connection connection, DatabaseDialect dialect) {
        if (!dialect.hadLegacyTriggers()) {
            return;
        }
        try (Statement stmt = connection.createStatement()) {
            for (String trigger : LEGACY_TRIGGERS) {
                try {
                    stmt.execute("DROP TRIGGER IF EXISTS " + trigger + ";");
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            LOGGER.warning("Could not drop legacy triggers: " + e.getMessage());
        }
    }

    private static void upgradeMysqlTypes(Connection connection) {
        String[] statements = {
                "ALTER TABLE clans MODIFY COLUMN balance BIGINT NOT NULL DEFAULT 0",
                "ALTER TABLE clans MODIFY COLUMN chest LONGTEXT",
                "ALTER TABLE clans MODIFY COLUMN prefix_color VARCHAR(32) DEFAULT 'GRAY'",
                "ALTER TABLE clans MODIFY COLUMN additional_points BIGINT NOT NULL DEFAULT 0",
                "ALTER TABLE players MODIFY COLUMN glow_color VARCHAR(32)",
                "ALTER TABLE items MODIFY COLUMN item LONGTEXT"
        };
        for (String sql : statements) {
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            } catch (SQLException e) {
                LOGGER.fine("MySQL type upgrade skipped: " + e.getMessage());
            }
        }
    }
}
