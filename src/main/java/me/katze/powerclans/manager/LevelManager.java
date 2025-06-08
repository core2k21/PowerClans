package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LevelManager {
    public LevelManager() {}

    public int getClanLevel(String clan) {
        if (clan == null) {
            return 1;
        }

        DatabaseManager db = PowerClans.getInstance().getDatabase();
        int kills = db.getClanKills(clan);
        int mobKills = db.getClanMobKills(clan);
        int blockBreaks = db.getClanBlocksBroken(clan);
        int blockPlaced = db.getClanBlocksPlaced(clan);
        long additionalPoints = db.getClanAdditionalPoints(clan);

        // Получаем коэффициенты из конфига
        int addKill = PowerClans.getInstance().getConfig().getInt("settings.levels.add-kill");
        int addMobKill = PowerClans.getInstance().getConfig().getInt("settings.levels.add-mob-kill");
        int addBreak = PowerClans.getInstance().getConfig().getInt("settings.levels.add-block-break");
        int addPlace = PowerClans.getInstance().getConfig().getInt("settings.levels.add-block-place");

        // Рассчитываем общие поинты
        long totalPoints = (kills * addKill) +
                (mobKills * addMobKill) +
                (blockBreaks * addBreak) +
                (blockPlaced * addPlace) +
                additionalPoints;

        int maxLevel = findMaxLevel();

        int level = 1;

        // Проверяем каждый уровень
        for (int i = 1; i <= maxLevel; i++) {
            String levelPath = "settings.levels.level-" + i + ".need-points";

            if (!PowerClans.getInstance().getConfig().contains(levelPath)) {
                continue;
            }

            int neededPoints = PowerClans.getInstance().getConfig().getInt(levelPath);

            if (totalPoints >= neededPoints) {
                level = i;
            } else {
            }
        }

        return level;
    }

    public long getClanPoints(String clan) {
        if (clan == null) return 0;

        DatabaseManager db = PowerClans.getInstance().getDatabase();
        int kills = db.getClanKills(clan);
        int mobKills = db.getClanMobKills(clan);
        int blockBreaks = db.getClanBlocksBroken(clan);
        int blockPlaced = db.getClanBlocksPlaced(clan);
        long additionalPoints = db.getClanAdditionalPoints(clan);

        int addKill = PowerClans.getInstance().getConfig().getInt("settings.levels.add-kill");
        int addMobKill = PowerClans.getInstance().getConfig().getInt("settings.levels.add-mob-kill");
        int addBreak = PowerClans.getInstance().getConfig().getInt("settings.levels.add-block-break");
        int addPlace = PowerClans.getInstance().getConfig().getInt("settings.levels.add-block-place");

        return (kills * addKill) +
                (mobKills * addMobKill) +
                (blockBreaks * addBreak) +
                (blockPlaced * addPlace) +
                additionalPoints;
    }

    public List<String> getClansLevel() {
        List<String> clans = PowerClans.getInstance().getDatabaseManager().getClans();
        Map<String, Integer> clanLevels = new HashMap<>();

        for (String clan : clans) {
            clanLevels.put(clan, getClanLevel(clan));
        }

        clans.sort((clan1, clan2) -> Integer.compare(clanLevels.get(clan2), clanLevels.get(clan1)));
        return clans;
    }

    public void handlingClanChest(Inventory inventory, String clanName) {
        int clanLevel = getClanLevel(clanName);
        int rows = getChestRowsForLevel(clanLevel);
        int rowSize = 9;

        ItemStack barrierItem = new ItemStack(Material.valueOf(
                PowerClans.getInstance().getConfig().getString("settings.chest.block-item-type", "BARRIER").toUpperCase()
        ));
        ItemMeta barrierMeta = barrierItem.getItemMeta();
        barrierMeta.setDisplayName(StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("settings.chest.block-item")));
        barrierItem.setItemMeta(barrierMeta);

        for (int i = rows * rowSize; i < inventory.getSize(); i++) {
            inventory.setItem(i, barrierItem);
        }
    }

    public int getAvailableChestSlots(String clanName) {
        int clanLevel = getClanLevel(clanName);
        return getChestRowsForLevel(clanLevel) * 9;
    }

    public String getClanColor(String clanName) {
        int clanLevel = getClanLevel(clanName);
        int maxLevel = findMaxLevel();

        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "settings.levels.level-" + i + ".prefix-color";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                return PowerClans.getInstance().getConfig().getString(path, "&7");
            }
        }
        return "&7";
    }

    public double getMultiplyingPercent(String clanName) {
        if (!PowerClans.getInstance().getConfig().getBoolean("settings.bank.multiplying.enabled")) {
            return 0;
        }

        int clanLevel = getClanLevel(clanName);
        int maxLevel = findMaxLevel();

        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "settings.levels.level-" + i + ".multiplying-percent";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                return PowerClans.getInstance().getConfig().getDouble(path, 0.0);
            }
        }
        return 0.0;
    }

    public int getMaxBalance(int clanLevel) {
        int maxLevel = findMaxLevel();

        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "settings.levels.level-" + i + ".max-balance";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                return PowerClans.getInstance().getConfig().getInt(path, 0);
            }
        }
        return 0;
    }

    public double getMultiplying(int clanLevel) {
        int maxLevel = findMaxLevel();

        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "settings.bank.levels.level-" + i + ".multiplying-percent";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                return PowerClans.getInstance().getConfig().getDouble(path, 0.0);
            }
        }
        return 0.0;
    }

    public List<String> getLevelRewards(String clanName) {
        int clanLevel = getClanLevel(clanName);
        int maxLevel = findMaxLevel();

        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "settings.levels.level-" + i + ".rewards";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                return PowerClans.getInstance().getConfig().getStringList(path);
            }
        }
        return new ArrayList<>();
    }

    public int getMaxMembers(int clanLevel) {
        int maxLevel = findMaxLevel();

        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "settings.levels.level-" + i + ".max-members";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                return PowerClans.getInstance().getConfig().getInt(path, 0);
            }
        }
        return 0;
    }

    public List<String> getAvailablePrefixColors() {
        List<String> colors = new ArrayList<>();
        int maxLevel = findMaxLevel();

        for (int i = 1; i <= maxLevel; i++) {
            String path = "settings.levels.level-" + i + ".prefix-color";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                String color = PowerClans.getInstance().getConfig().getString(path);
                if (color != null && !colors.contains(color)) {
                    colors.add(color);
                }
            }
        }
        return colors;
    }

    private int findMaxLevel() {
        ConfigurationSection levelsSection = PowerClans.getInstance().getConfig().getConfigurationSection("settings.levels");
        if (levelsSection == null) return 1;

        int maxLevel = 1;
        for (String key : levelsSection.getKeys(false)) {
            if (key.startsWith("level-")) {
                try {
                    int lvl = Integer.parseInt(key.substring(6));
                    if (lvl > maxLevel) maxLevel = lvl;
                } catch (NumberFormatException ignored) {}
            }
        }
        return maxLevel;
    }

    private int getChestRowsForLevel(int clanLevel) {
        int maxLevel = findMaxLevel();

        for (int i = Math.min(clanLevel, maxLevel); i >= 1; i--) {
            String path = "settings.levels.level-" + i + ".chest-rows";
            if (PowerClans.getInstance().getConfig().contains(path)) {
                return PowerClans.getInstance().getConfig().getInt(path, 0);
            }
        }
        return 0;
    }
}