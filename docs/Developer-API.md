# API для разработчиков

Основной класс: `me.katze.powerclans.api.PowerClansAPI`. Экземпляр один:

```java
PowerClansAPI api = PowerClansAPI.getInstance();
```

В зависимости плагина:

```yaml
depend: [PowerClans]     # или softdepend
```

## Методы

### Клан игрока

```java
String clan = api.getPlayerClan("Steve");        // имя клана или null
boolean inClan = api.isPlayerInClan("Steve");
boolean owner = api.isClanOwner("Steve");
boolean same = api.arePlayersInSameClan("Steve", "Alex");
```

Есть перегрузки с `UUID` и `Player`.

### Участники

```java
List<String> members = api.getClanMembers("Steve");   // null, если не в клане
int count = api.getClanMemberCount("ClanName");
```

### Клан

```java
int level = api.getClanLevel("ClanName");
long balance = api.getClanBalance("ClanName");
String owner = api.getClanOwner("ClanName");
List<String> all = api.getAllClans();
int total = api.getTotalClansCount();
```

### По игроку (удобные обёртки)

```java
api.getClanLevelByPlayer("Steve");
api.getClanBalanceByPlayer("Steve");
api.getClanMemberCountByPlayer("Steve");
api.getClanOwnerByPlayer("Steve");
```

## События

Все события наследуют `ClanEvent` (реализует `Cancellable`, есть `getClanName()`).

| Событие | Когда вызывается | Доп. методы |
|---|---|---|
| `ClanCreateEvent` | Создание клана | `getOwner()` |
| `ClanDeleteEvent` | Удаление клана | `getDeleter()` |
| `ClanJoinEvent` | Вступление в клан | `getPlayer()` |
| `ClanLeaveEvent` | Выход из клана | `getPlayer()` |

```java
@EventHandler
public void onCreate(ClanCreateEvent event) {
    if (event.getOwner().getName().equals("BadGuy")) {
        event.setCancelled(true); // можно отменить
    }
}
```

## Важные мелочи

- Методы работают с кешем плагина в памяти, поэтому вызывать их можно без опасений по производительности, но не из async-потоков при изменении данных.
- Если плагин выключен или не загружен — `PowerClansAPI.getInstance()` вернёт объект с `null` внутри, поэтому лучше проверять `Bukkit.getPluginManager().isPluginEnabled("PowerClans")`.
- Пакет API стабилен в рамках 1.x, ломать сигнатуры в минорных обновлениях не планируется.
