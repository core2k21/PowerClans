# Конфигурация

Все файлы лежат в `plugins/PowerClans/`:

- `config.yml` — основные настройки и все сообщения
- `levels.yml` — уровни клана
- `menus.yml` — меню (`/clan menu`, топы, выбор цвета и т.д.)
- `command_lang.yml` — тексты ACF (ошибки аргументов и т.п.)

После правки конфигов: `/clan admin reload`.

## config.yml

### settings

| Ключ | Описание |
|---|---|
| `clan-cost` | Цена создания клана (0 — бесплатно) |
| `save-data-delay` | Как часто сохранять данные в БД, сек |
| `disabled-worlds` | Миры, где не работает прокачка уровня и защита от PvP |
| `broadcast.create` / `broadcast.delete` | Глобальные сообщения о создании/удалении клана |
| `base.cooldown` | Кулдаун `/clan base`, сек |
| `default.pvp` | PvP в клане сразу после создания |
| `clan-name.min` / `max` | Длина названия клана |
| `clan-name.allow-cyrillic` | Разрешить кириллицу в названии |
| `clan-name.bad-words` | Запрещённые слова в названии |
| `setglow.clan` | `true` — цвет брони для всего клана, `false` — для конкретного игрока |
| `clan-chat.enabled` / `symbol` / `cooldown` / `bad-words` | Настройки кланового чата. Если `symbol` пустой — чат только через `/clan chat` |
| `bank.min-action` / `max-action` | Мин/макс сумма пополнения и снятия |
| `bank.multiplying.enabled` / `delay-seconds` | Почасовое умножение баланса клана |
| `chest.title` / `size` / `block-item` / `block-item-type` / `blocked-items` | Клановый сундук: название, размер, вид заблокированного слота и запрещённые предметы |
| `levels.add-kill` / `add-mob-kill` / `add-block-break` / `add-block-place` | Очки за действия (0 — отключить) |
| `levels.notify-cooldown` | Кулдаун уведомлений о повышении уровня (`-1`/`0` — выкл) |
| `levels.block-black-list` | Блоки, за которые не дают очки |
| `levels.protection-kill.enabled` / `cooldown` | Защита от накрутки убийствами одного игрока |
| `placeholders.not-found` | Значение, если клан не найден |
| `placeholders.clan-chat-name.found` / `not-found` | Формат имени клана в чате (`{name}`) |
| `database.type` | `SQLite` или `MySQL` |
| `database.address` | Адрес (можно `host:port`), `database`, `user`, `password` |
| `ranks.player.prefix` / `ranks.zam.prefix` / `ranks.owner.prefix` | Префиксы рангов |
| `ranks.zam.permissions.*` | Что может заместитель: `invite`, `kick`, `pvp-change`, `clan-prefix`, `setglow`, `setbase`, `delbase`, `withdraw` |

Цвета в конфигах: `&` (legacy) и `&#FFFFFF` (HEX).

### messages

Почти весь текст, который видит игрок, лежит в `messages:`. Поддерживаются плейсхолдеры вида `{clan}`, `{player}`, `{level}`, `{balance}`, `{members}` и т.д. — смотрите комментарии прямо в `config.yml`.

## levels.yml

Уровни описаны блоками `level-1`, `level-5`, ... `level-25`. У каждого:

- `need-points` — сколько очков нужно для уровня
- `max-members` — лимит участников
- `multiplying-percent` — процент умножения банка в час
- `max-balance` — максимальный баланс
- `chest-slots` — сколько слотов в клановом сундуке открыто
- `prefix-color` — цвет префикса, который открывается на уровне
- `rewards` — команды от консоли при достижении уровня (`{owner}`, `{clan}`, `{level}`), есть спец-формат `[CUSTOM_ITEM] имя` — выдать кастомный предмет из БД в сундук клана

## menus.yml

Размер, название и предметы каждого меню (главное меню, меню клана, участники, топ, цвета префиксов, подсветка брони). Если нужно текстовое меню вместо GUI — смотрите настройку `use-menus` в `menus.yml`.
