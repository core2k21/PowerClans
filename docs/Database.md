# База данных

Плагин поддерживает SQLite (по умолчанию) и MySQL. Настройка в `config.yml`:

```yaml
settings:
  database:
    type: SQLite   # или MySQL
    address: 0.0.0.0        # для MySQL, можно указать порт: 127.0.0.1:3306
    database: "my_database"
    user: "root"
    password: "123qwerty"
```

## SQLite

Файл лежит в `plugins/PowerClans/database.db`. Ничего дополнительно ставить не нужно.

## MySQL

- Драйвер MySQL Connector/J зашит в jar, отдельно его класть не нужно.
- Нужен MySQL 5.7+ / 8+ и созданная база (`CREATE DATABASE ... CHARACTER SET utf8mb4`).
- В URL подключения уже стоит `allowPublicKeyRetrieval=true` — на MySQL 8 с `caching_sha2_password` проблем не будет.
- У пользователя должны быть права на создание таблиц и триггеров. Если права на `TRIGGER` нет — плагин не упадёт, но напишет предупреждение в лог (счётчики клана в БД обновляться не будут).

## Схема

Таблицы создаются автоматически при первом запуске:

- `clans` — id, name, owner, zam, base, chest, kills, deaths, pvp, balance, additional_points, prefix_color
- `players` — id, name, kills, deaths, mob_kills, block_breaks, block_placed, glow_color, clan_id
- `items` — кастомные предметы (name, item) для наград уровней и `/clan admin addCustomItem`

Синтаксис таблиц и триггеров генерируется отдельно под SQLite и MySQL, так что переключение типа БД ничего не ломает.

## Сохранение

- Данные сохраняются в файл/БД по таймеру (`settings.save-data-delay`) и при выключении плагина.
- При старте всё загружается обратно из `clans`, `players`, `items`.

## Перенос между SQLite и MySQL

Прямого импорта нет. Обычно проще держать одну БД и не менять тип на живом сервере. Если переносите вручную — нужно перелить все три таблицы.
