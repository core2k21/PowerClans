package me.katze.powerclans.database;

import java.io.File;
import java.util.Locale;

public enum DatabaseDialect {
    SQLITE("SQLite", "org.sqlite.JDBC", 0),
    MYSQL("MySQL", "com.mysql.cj.jdbc.Driver", 3306),
    MARIADB("MariaDB", "org.mariadb.jdbc.Driver", 3306),
    POSTGRESQL("PostgreSQL", "org.postgresql.Driver", 5432),
    H2("H2", "org.h2.Driver", 0);

    private final String displayName;
    private final String driverClass;
    private final int defaultPort;

    DatabaseDialect(String displayName, String driverClass, int defaultPort) {
        this.displayName = displayName;
        this.driverClass = driverClass;
        this.defaultPort = defaultPort;
    }

    public static DatabaseDialect fromConfig(String value) {
        if (value == null) {
            return SQLITE;
        }
        switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "sqlite":
            case "sqlite3":
                return SQLITE;
            case "mysql":
                return MYSQL;
            case "mariadb":
            case "maria":
                return MARIADB;
            case "postgres":
            case "postgresql":
            case "pg":
                return POSTGRESQL;
            case "h2":
                return H2;
            default:
                throw new IllegalArgumentException("Unknown database type: " + value
                        + " (supported: SQLite, MySQL, MariaDB, PostgreSQL, H2)");
        }
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDriverClass() {
        return driverClass;
    }

    public int getDefaultPort() {
        return defaultPort;
    }

    public boolean isEmbedded() {
        return this == SQLITE || this == H2;
    }

    public boolean isMysqlFamily() {
        return this == MYSQL || this == MARIADB;
    }

    public boolean hadLegacyTriggers() {
        return this == SQLITE || this == MYSQL || this == MARIADB;
    }

    public String buildUrl(String address, String database, File dataFolder) {
        if (this == SQLITE) {
            ensureFolder(dataFolder);
            return "jdbc:sqlite:" + new File(dataFolder, "database.db").getAbsolutePath();
        }
        if (this == H2) {
            ensureFolder(dataFolder);
            return "jdbc:h2:file:" + new File(dataFolder, "database").getAbsolutePath();
        }

        String host = address == null || address.trim().isEmpty() ? "localhost" : address.trim();
        String port = String.valueOf(defaultPort);
        int firstColon = host.indexOf(':');
        if (firstColon > 0 && firstColon == host.lastIndexOf(':') && firstColon < host.length() - 1) {
            port = host.substring(firstColon + 1).trim();
            host = host.substring(0, firstColon).trim();
        }
        if (host.isEmpty()) {
            host = "localhost";
        }

        String db = database == null || database.trim().isEmpty() ? "powerclans" : database.trim();

        if (this == MYSQL) {
            return "jdbc:mysql://" + host + ":" + port + "/" + db
                    + "?useSSL=false&allowPublicKeyRetrieval=true&autoReconnect=true"
                    + "&createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8"
                    + "&connectTimeout=5000&socketTimeout=30000";
        }
        if (this == MARIADB) {
            return "jdbc:mariadb://" + host + ":" + port + "/" + db
                    + "?useSSL=false&createDatabaseIfNotExist=true"
                    + "&connectTimeout=5000&socketTimeout=30000";
        }
        if (this == POSTGRESQL) {
            return "jdbc:postgresql://" + host + ":" + port + "/" + db
                    + "?connectTimeout=5&socketTimeout=30";
        }
        throw new IllegalStateException("Unsupported database type: " + this);
    }

    private void ensureFolder(File dataFolder) {
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            throw new IllegalStateException("Could not create plugin data folder: " + dataFolder);
        }
    }

    public String primaryKeyColumn() {
        switch (this) {
            case MYSQL:
            case MARIADB:
                return "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY";
            case POSTGRESQL:
                return "id SERIAL PRIMARY KEY";
            case H2:
                return "id INT AUTO_INCREMENT PRIMARY KEY";
            default:
                return "id INTEGER PRIMARY KEY AUTOINCREMENT";
        }
    }

    public String nameType() {
        return this == SQLITE ? "TEXT" : "VARCHAR(64)";
    }

    public String keyType() {
        if (this == SQLITE) {
            return "TEXT";
        }
        if (this == MYSQL || this == MARIADB) {
            return "VARCHAR(191)";
        }
        return "VARCHAR(255)";
    }

    public String shortTextType() {
        return this == SQLITE ? "TEXT" : "VARCHAR(255)";
    }

    public String longTextType() {
        if (this == MYSQL || this == MARIADB) {
            return "LONGTEXT";
        }
        if (this == H2) {
            return "CLOB";
        }
        return "TEXT";
    }

    public String colorType() {
        return this == SQLITE ? "TEXT" : "VARCHAR(32)";
    }

    public String colorColumnDefinition() {
        return this == SQLITE ? "TEXT DEFAULT 'GRAY'" : "VARCHAR(32) DEFAULT 'GRAY'";
    }
}
