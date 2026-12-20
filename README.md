<div align="center">

# PowerClans

**Clan plugin for Minecraft servers.**

[![License: MPL 2.0](https://img.shields.io/badge/License-MPL%202.0-brightgreen.svg)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Paper%20%7C%20Spigot%20%7C%20Purpur-success)
![Java](https://img.shields.io/badge/Java-8%2B-orange)

</div>

---

Clans with levels, bank, chest, base, chat and armor glow. Works on Paper, Spigot and Purpur from 1.16.5 to 26.3.

- Create, invite, kick, transfer leader and appoint a deputy
- 25 clan levels, XP from kills, mobs, broken and placed blocks
- Clan bank with hourly interest, shared clan chest
- Clan base, clan chat, friendly fire toggle
- Teammate armor glow, GUI menus, clan tops
- SQLite / MySQL, Vault, PlaceholderAPI, PacketEvents
- API and events for other plugins

## Installation

1. Drop the jar into `plugins/`.
2. Install Vault and any economy plugin.
3. Start the server and edit `plugins/PowerClans/config.yml` if needed.

**Requirements:** Paper / Spigot / Purpur 1.16.5–26.3, Java 8+ (16+ for 1.16.5, 17+ for 1.20.4, 25+ for 26.3).

## Docs

Commands, placeholders, database and developer API are on the [Wiki](https://github.com/katze225/PowerClans/wiki).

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

The jar is written to `target/`.

## Contact

Telegram [@core2k21](https://t.me/core2k21) · Discord https://discord.gg/3p6kPjezd9

## License

[Mozilla Public License 2.0](LICENSE)
