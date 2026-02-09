# PowerClans API Documentation

PowerClans предоставляет API для интеграции с другими плагинами. Это позволяет получать информацию о кланах, участниках и слушать события.

## Быстрый старт

```java
// Получить экземпляр API
PowerClansAPI api = PowerClansAPI.getInstance();

// Получить список участников клана игрока
List<String> clanMembers = api.getClanMembers("PlayerName");

// Проверить, состоит ли игрок в клане
boolean inClan = api.isPlayerInClan("PlayerName");

// Получить название клана игрока
String clanName = api.getPlayerClan("PlayerName");
```

## Основные методы

### Получение информации об участниках клана

#### `getClanMembers(String playerName)`
Возвращает список всех участников клана по имени игрока.

**Параметры:**
- `playerName` - имя игрока

**Возвращает:**
- `List<String>` - список ников участников клана
- `null` - если игрок не в клане

**Пример:**
```java
PowerClansAPI api = PowerClansAPI.getInstance();
List<String> members = api.getClanMembers("Steve");
if (members != null) {
    System.out.println("Участники клана: " + members);
} else {
    System.out.println("Игрок не в клане");
}
```

#### `getClanMembers(UUID playerUUID)`
Возвращает список всех участников клана по UUID игрока.

#### `getClanMembers(Player player)`
Возвращает список всех участников клана по объекту Player.

### Получение информации о клане

#### `getPlayerClan(String playerName)`
Возвращает название клана игрока.

**Параметры:**
- `playerName` - имя игрока

**Возвращает:**
- `String` - название клана
- `null` - если игрок не в клане

#### `isPlayerInClan(String playerName)`
Проверяет, состоит ли игрок в клане.

**Возвращает:**
- `true` - если игрок в клане
- `false` - если игрок не в клане

#### `isClanOwner(String playerName)`
Проверяет, является ли игрок владельцем клана.

**Возвращает:**
- `true` - если игрок владелец клана
- `false` - если игрок не владелец

### Получение статистики клана

#### `getClanLevel(String clanName)`
Возвращает уровень клана.

#### `getClanBalance(String clanName)`
Возвращает баланс клана.

#### `getClanMemberCount(String clanName)`
Возвращает количество участников клана.

#### `getClanOwner(String clanName)`
Возвращает имя владельца клана.

### Удобные методы

#### `getClanLevelByPlayer(String playerName)`
Получает уровень клана по имени игрока.

#### `getClanBalanceByPlayer(String playerName)`
Получает баланс клана по имени игрока.

#### `getClanMemberCountByPlayer(String playerName)`
Получает количество участников клана по имени игрока.

#### `getClanOwnerByPlayer(String playerName)`
Получает владельца клана по имени игрока.

### Проверка отношений между игроками

#### `arePlayersInSameClan(String player1Name, String player2Name)`
Проверяет, состоят ли два игрока в одном клане.

**Возвращает:**
- `true` - если игроки в одном клане
- `false` - если игроки в разных кланах или не в кланах

### Общая информация

#### `getAllClans()`
Возвращает список всех кланов на сервере.

#### `getTotalClansCount()`
Возвращает общее количество кланов на сервере.

## События (Events)

PowerClans предоставляет события, которые можно слушать в других плагинах.

### ClanCreateEvent
Вызывается при создании клана.

```java
@EventHandler
public void onClanCreate(ClanCreateEvent event) {
    String clanName = event.getClanName();
    Player owner = event.getOwner();
    
    System.out.println("Создан клан: " + clanName + " владельцем: " + owner.getName());
}
```

### ClanDeleteEvent
Вызывается при удалении клана.

### ClanJoinEvent
Вызывается при вступлении игрока в клан.

### ClanLeaveEvent
Вызывается при выходе игрока из клана.

## Примеры использования

### Пример 1: Проверка клана игрока
```java
public class MyPlugin extends JavaPlugin {
    
    @Override
    public void onEnable() {
        PowerClansAPI api = PowerClansAPI.getInstance();
        
        // Проверяем, состоит ли игрок в клане
        if (api.isPlayerInClan("Steve")) {
            String clanName = api.getPlayerClan("Steve");
            List<String> members = api.getClanMembers("Steve");
            
            getLogger().info("Игрок Steve в клане: " + clanName);
            getLogger().info("Участники: " + members);
        } else {
            getLogger().info("Игрок Steve не в клане");
        }
    }
}
```

### Пример 2: Слушание событий
```java
public class MyPlugin extends JavaPlugin {
    
    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new ClanListener(), this);
    }
    
    public class ClanListener implements Listener {
        
        @EventHandler
        public void onClanCreate(ClanCreateEvent event) {
            getLogger().info("Создан клан: " + event.getClanName());
        }
        
        @EventHandler
        public void onClanJoin(ClanJoinEvent event) {
            getLogger().info("Игрок " + event.getPlayer().getName() + 
                           " вступил в клан: " + event.getClanName());
        }
    }
}
```

### Пример 3: Интеграция с другими плагинами
```java
public class EconomyPlugin extends JavaPlugin {
    
    @Override
    public void onEnable() {
        PowerClansAPI api = PowerClansAPI.getInstance();
        
        // Даем бонус всем участникам клана
        if (api.isPlayerInClan("RichPlayer")) {
            String clanName = api.getPlayerClan("RichPlayer");
            List<String> members = api.getClanMembers("RichPlayer");
            
            for (String memberName : members) {
                // Даем бонус каждому участнику клана
                giveBonus(memberName);
            }
        }
    }
    
    private void giveBonus(String playerName) {
        // Логика выдачи бонуса
    }
}
```

## Зависимости

Для использования API PowerClans в вашем плагине, добавьте в `plugin.yml`:

```yaml
depend: [PowerClans]
```

Или если PowerClans не обязателен:

```yaml
softdepend: [PowerClans]
```

## Поддержка

Если у вас есть вопросы по API или нужна помощь с интеграцией, обратитесь к разработчику PowerClans.

## Версии API

- **v1.0** - Базовая функциональность (текущая версия)
- Планируется: дополнительные методы для управления кланами
