# Плейсхолдеры (PlaceholderAPI)

Плагин регистрирует expansion `powerclans`.

| Плейсхолдер | Описание |
|---|---|
| `%powerclans_clan_name%` | Название клана игрока |
| `%powerclans_clan_name_colored%` | Название клана с цветным префиксом |
| `%powerclans_clan_chat_name_colored%` | Имя для чата (формат из `config.yml`) |
| `%powerclans_clan_level%` | Уровень клана |
| `%powerclans_clan_points%` | Очки клана |
| `%powerclans_clan_balance%` | Баланс банка клана |
| `%powerclans_clan_kills%` | Убийства клана |
| `%powerclans_clan_deaths%` | Смерти клана |
| `%powerclans_clan_color%` | Цвет префикса клана |
| `%powerclans_pvp_status%` | PvP в клане (`true`/`false`) |
| `%powerclans_top_kills_<1-10>_name%` | Название клана из топа по убийствам |
| `%powerclans_top_kills_<1-10>_count%` | Количество убийств в топе |
| `%powerclans_top_levels_<1-10>_name%` | Название клана из топа по уровню |
| `%powerclans_top_levels_<1-10>_count%` | Уровень в топе |

Если клана нет — возвращается значение из `settings.placeholders.not-found`.

Примеры:

```
%powerclans_clan_name_colored% %player_name%: привет
Топ-1 по убийствам: %powerclans_top_kills_1_name% (%powerclans_top_kills_1_count%)
```
