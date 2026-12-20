<div align="center">

# PowerClans

**A feature-rich clan and guild management plugin for Minecraft servers.**

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL%202.0-brightgreen.svg)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Paper%20%7C%20Spigot%20%7C%20Purpur-success)
![Java](https://img.shields.io/badge/Java-8%2B-orange)

</div>

---

## Why PowerClans

Teamwork and rivalry make multiplayer servers engaging. PowerClans provides a complete clan system with progressive leveling, economy integration, shared storage, and clan bases — giving your players long-term goals and reasons to cooperate.

- **Clan management**: creation, invites, kicking, leader transfer, and deputy (zam) role delegation.
- **Progression & leveling**: 25 clan levels with customizable XP sources (kills, mob hunting, mining, placing blocks).
- **Shared clan bank**: deposit, withdraw, balance limits, and an hourly balance multiplying (interest) system.
- **Clan chest**: shared multi-slot storage with configurable slot locks and item blacklists.
- **Clan base**: set, delete, and teleport to a shared clan home with a configurable cooldown.
- **Friendly fire toggle**: easily toggle PvP between clan members.
- **Clan chat**: private chat channel with cooldowns and word filters.
- **Custom glowing**: teammate glowing effects with customizable armor and prefix colors.
- **GUI & Menus**: intuitive interactive inventory menus for managing clans and browsing tops.
- **Statistics & leaderboards**: track clan kills, deaths, levels, and view rankings.
- **Database support**: SQLite and MySQL support out of the box.
- **Integrations**: full support for **Vault** economy, **PlaceholderAPI**, and **PacketEvents**.
- **Developer API**: clean events and static API methods for third-party plugin integration.

## Installation

1. Download or build the JAR (see [Building](#building)).
2. Put it into your server's `plugins/` folder (ensure **Vault** is installed).
3. Start the server and edit `plugins/PowerClans/config.yml` if needed.

**Requirements:** Paper / Spigot / Purpur 1.16.5–26.3+ and Java 8+ (Java 16+ for 1.16.5, Java 17+ for 1.20.4, Java 25+ for 26.3).

## Commands & permissions

| Command | Description | Permission |
|---------|-------------|------------|
| `/clan help` | Show clan commands list | `powerclans.help` |
| `/clan menu` | Open the interactive clan GUI menu | `powerclans.menu` |
| `/clan create <name>` | Create a new clan | `powerclans.create` |
| `/clan invite <player>` | Invite a player to your clan | `powerclans.invite` |
| `/clan accept <clan>` | Accept a clan invitation | `powerclans.accept` |
| `/clan leave` | Leave your current clan | `powerclans.leave` |
| `/clan kick <player>` | Kick a member from the clan | `powerclans.kick` |
| `/clan delete` | Disband the clan | `powerclans.delete` |
| `/clan info [clan]` | View clan information | `powerclans.info` |
| `/clan member [player]` | View player's clan statistics | `powerclans.member` |
| `/clan members` | List clan members | `powerclans.members` |
| `/clan pvp` | Toggle friendly fire PvP | `powerclans.pvp` |
| `/clan chat <message>` | Send a message to clan chat | `powerclans.chat` |
| `/clan base` | Teleport to the clan base | `powerclans.base` |
| `/clan setbase` | Set the clan base location | `powerclans.setbase` |
| `/clan delbase` | Delete the clan base location | `powerclans.delbase` |
| `/clan chest` | Open the shared clan chest | `powerclans.chest` |
| `/clan balance` | Check clan bank balance | `powerclans.balance` |
| `/clan deposit <amount>` | Deposit coins into clan bank | `powerclans.deposit` |
| `/clan withdraw <amount>` | Withdraw coins from clan bank | `powerclans.withdraw` |
| `/clan setZam <player>` | Appoint a clan deputy | `powerclans.setZam` |
| `/clan removeZam` | Remove the clan deputy | `powerclans.removeZam` |
| `/clan setLeader <player>` | Transfer clan ownership | `powerclans.setLeader` |
| `/clan setglow <color>` | Change teammate armor glow color | `powerclans.setglow` |
| `/clan prefixColor` | Choose clan prefix color | `powerclans.prefixColor` |
| `/clan top` | View top clans leaderboard | `powerclans.top` |
| `/clan admin <subcommand>` | Administrative clan management | `powerclans.admin` |

## Placeholders (PlaceholderAPI)

| Placeholder | Description |
|-------------|-------------|
| `%powerclans_clan_name%` | Player's clan name |
| `%powerclans_clan_name_colored%` | Colored clan name with formatted prefix |
| `%powerclans_clan_chat_name_colored%` | Formatted clan name for chat integration |
| `%powerclans_clan_level%` | Current clan level |
| `%powerclans_clan_points%` | Current clan experience points |
| `%powerclans_clan_balance%` | Clan bank balance |
| `%powerclans_clan_kills%` | Total clan kills count |
| `%powerclans_clan_deaths%` | Total clan deaths count |
| `%powerclans_clan_color%` | Formatted clan prefix color |
| `%powerclans_pvp_status%` | Friendly fire PvP status (`true`/`false`) |
| `%powerclans_top_kills_<1-10>_name%` | Top clan name by kills |
| `%powerclans_top_kills_<1-10>_count%` | Top clan kills count |
| `%powerclans_top_levels_<1-10>_name%` | Top clan name by level |
| `%powerclans_top_levels_<1-10>_count%` | Top clan level |

## Documentation

Full documentation is in the [Wiki](https://github.com/katze225/PowerClans/wiki): commands, configuration, placeholders, database and developer API.

## Screenshots

<p align="center">
  <img src="img/info.png" width="48%" alt="Clan info">
  <img src="img/help.png" width="48%" alt="Clan help">
</p>
<p align="center">
  <img src="img/chest.png" width="48%" alt="Clan chest">
  <img src="img/bank.png" width="48%" alt="Clan bank">
</p>

## Building

```bash
mvn clean package
```

The JAR is written to `target/`.

## Support & contact

- Telegram: [@core2k21](https://t.me/core2k21)
- Discord: https://discord.gg/3p6kPjezd9

## Author

Developed by **katze225** ([@core2k21](https://t.me/core2k21)).

## License

Released under the [Mozilla Public License 2.0](LICENSE).
