# Команды и права

Основная команда: `/clan` (алиасы: `/clans`, `/powerclans`).

## Игроку

| Команда | Что делает | Право |
|---|---|---|
| `/clan help` | Список команд | `powerclans.help` |
| `/clan menu` | Открыть меню клана | `powerclans.menu` |
| `/clan create <имя>` | Создать клан | `powerclans.create` |
| `/clan invite <игрок>` | Пригласить игрока | `powerclans.invite` |
| `/clan accept <клан>` | Принять приглашение | `powerclans.accept` |
| `/clan leave` | Покинуть клан | `powerclans.leave` |
| `/clan kick <игрок>` | Кикнуть игрока | `powerclans.kick` |
| `/clan delete` | Удалить клан (`/clan delete accept`) | `powerclans.delete` |
| `/clan info [клан]` | Информация о клане | `powerclans.info` |
| `/clan member [игрок]` | Информация об игроке | `powerclans.member` |
| `/clan members` | Список участников | `powerclans.members` |
| `/clan pvp` | Вкл/выкл PvP в клане | `powerclans.pvp` |
| `/clan chat <сообщение>` | Написать в клановый чат | `powerclans.chat` |
| `/clan base` | Телепорт на базу клана | `powerclans.base` |
| `/clan setbase` | Поставить базу | `powerclans.setbase` |
| `/clan delbase` | Удалить базу | `powerclans.delbase` |
| `/clan chest` | Открыть клановый сундук | `powerclans.chest` |
| `/clan balance` | Баланс банка клана | `powerclans.balance` |
| `/clan deposit <сумма>` | Положить деньги в банк | `powerclans.deposit` |
| `/clan withdraw <сумма>` | Снять деньги с банка | `powerclans.withdraw` |
| `/clan setZam <игрок>` | Назначить заместителя | `powerclans.setZam` |
| `/clan removeZam` | Снять заместителя | `powerclans.removeZam` |
| `/clan setLeader <игрок>` | Передать клан | `powerclans.setLeader` |
| `/clan setglow <цвет>` | Цвет брони тиммейтов | `powerclans.setglow` |
| `/clan prefixColor` | Выбрать цвет префикса | `powerclans.prefixColor` |
| `/clan top [kills\|level]` | Топ кланов | `powerclans.top` |

Часть команд доступна заместителю — это настраивается в `config.yml` в `settings.ranks.zam.permissions`.

## Админские команды

Право: `powerclans.admin`

| Команда | Что делает |
|---|---|
| `/clan admin reload` | Перезагрузить конфиги |
| `/clan admin chest <клан>` | Открыть сундук клана |
| `/clan admin delete <клан>` | Удалить клан |
| `/clan admin balance <клан>` | Показать баланс клана |
| `/clan admin base <клан>` | Телепорт на базу клана |
| `/clan admin withdraw <клан> <сумма>` | Снять с банка клана |
| `/clan admin deposit <клан> <сумма>` | Положить в банк клана |
| `/clan admin addPoints <клан> <кол-во>` | Добавить очки клану |
| `/clan admin addCustomItem <имя>` | Добавить предмет из руки в базу кастомных предметов |
| `/clan admin removeCustomItem <имя>` | Удалить кастомный предмет |
| `/clan admin customItemList` | Список кастомных предметов |
| `/clan admin getCustomItem <имя>` | Выдать кастомный предмет себе |
