# Сборка

Нужен Maven и JDK 17+ (сборка идёт с `--release 8`, так что байткод совместим с Java 8+).

```bash
mvn clean package
```

Готовый jar: `target/PowerClans-1.7.0.jar`.

Что зашивается в jar (shade):
- PacketEvents
- bStats
- item-nbt-api
- Gson
- SQLite JDBC и MySQL Connector/J
- Adventure 4.26.1 (для совместимости PacketEvents с новыми серверами)

Не зашиваются (берутся с сервера): Paper API, Vault, PlaceholderAPI, ACF.
