package me.katze.powerclans.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import me.katze.powerclans.PowerClans;
import org.bukkit.configuration.file.FileConfiguration;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

public class Database {
    private static final Logger LOGGER = Logger.getLogger("PowerClans");

    private final PowerClans plugin;
    private DatabaseDialect dialect;
    private HikariDataSource dataSource;

    public Database(PowerClans plugin) {
        this.plugin = plugin;
    }

    public synchronized void connect() {
        FileConfiguration config = plugin.getConfig();
        DatabaseDialect newDialect = DatabaseDialect.fromConfig(config.getString("settings.database.type", "SQLite"));
        String address = config.getString("settings.database.address", "localhost");
        String database = config.getString("settings.database.database", "powerclans");
        String user = config.getString("settings.database.user", "");
        String password = config.getString("settings.database.password", "");

        close();

        try {
            Class.forName(newDialect.getDriverClass());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC driver not found for " + newDialect.getDisplayName()
                    + ": " + newDialect.getDriverClass(), e);
        }

        String url = newDialect.buildUrl(address, database, plugin.getDataFolder());

        HikariConfig hikari = new HikariConfig();
        hikari.setPoolName("PowerClans");
        hikari.setDriverClassName(newDialect.getDriverClass());
        hikari.setJdbcUrl(url);
        hikari.setConnectionTimeout(5000);
        hikari.setValidationTimeout(3000);
        hikari.setInitializationFailTimeout(5000);

        if (newDialect == DatabaseDialect.SQLITE) {
            hikari.setMaximumPoolSize(1);
            hikari.setMinimumIdle(1);
            hikari.setConnectionInitSql("PRAGMA busy_timeout = 5000");
            hikari.setConnectionTestQuery("SELECT 1");
        } else if (newDialect == DatabaseDialect.H2) {
            hikari.setMaximumPoolSize(1);
            hikari.setMinimumIdle(1);
            hikari.setUsername(user == null || user.isEmpty() ? "sa" : user);
            hikari.setPassword(password == null ? "" : password);
            hikari.setConnectionTestQuery("SELECT 1");
        } else {
            hikari.setMaximumPoolSize(4);
            hikari.setMinimumIdle(1);
            hikari.setUsername(user);
            hikari.setPassword(password == null ? "" : password);
            hikari.setMaxLifetime(1800000);
        }

        this.dialect = newDialect;
        try {
            this.dataSource = new HikariDataSource(hikari);
        } catch (Exception e) {
            this.dataSource = null;
            this.dialect = null;
            throw new RuntimeException("Database connection failed: " + e.getMessage(), e);
        }

        if (newDialect == DatabaseDialect.SQLITE) {
            configureSqlite();
        }

        LOGGER.info("Connected to " + newDialect.getDisplayName() + " database: " + url);
    }

    private void configureSqlite() {
        try (Connection connection = getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA journal_mode = WAL;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
            stmt.execute("PRAGMA foreign_keys = OFF;");
        } catch (SQLException e) {
            LOGGER.warning("Could not configure SQLite: " + e.getMessage());
        }
    }

    public Connection getConnection() throws SQLException {
        HikariDataSource current = dataSource;
        if (current == null || current.isClosed()) {
            throw new SQLException("Database is not connected");
        }
        return current.getConnection();
    }

    public DatabaseDialect getDialect() {
        return dialect;
    }

    public synchronized boolean isConnected() {
        return dataSource != null && !dataSource.isClosed() && dialect != null;
    }

    public synchronized void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
        dialect = null;
    }
}
