package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LevelManager {
    public int getClanLevel(String clan) {
        if (clan == null) return 1;

        PowerClans plugin = PowerClans.getInstance();
        DatabaseManager db = plugin.getDatabase();
        FileConfiguration config = plugin.getConfig();

        int kills = db.getClanKills(clan);
        int mobKills = db.getClanMobKills(clan);
        int blockBreaks = db.getClanBlocksBroken(clan);
        int blockPlaced = db.getClanBlocksPlaced(clan);
        long additionalPoints = db.getClanAdditionalPoints(clan);

        int addKill = config.getInt("settings.levels.add-kill");
        int addMobKill = config.getInt("settings.levels.add-mob-kill");
        int addBreak = config.getInt("settings.levels.add-block-break");
        int addPlace = config.getInt("settings.levels.add-block-place");

        long totalPoints = (kills * addKill) +
                (mobKills * addMobKill) +
                (blockBreaks * addBreak) +
                (blockPlaced * addPlace) +
                (additionalPoints);

        int level = 1;
        for (int i = 1; i <= 25; i++) {
            String levelPath = "settings.levels.level-" + i + ".need-points";
            if (!config.contains(levelPath)) continue;

            int neededPoints = config.getInt(levelPath);
            if (totalPoints >= neededPoints) {
                level = i;
            } else {
                break;
            }
        }

        return level;
    }

    public long getClanPoints(String clan) {
        if (clan == null) return 0;

        PowerClans plugin = PowerClans.getInstance();
        DatabaseManager db = plugin.getDatabase();
        FileConfiguration config = plugin.getConfig();

        int kills = db.getClanKills(clan);
        int mobKills = db.getClanMobKills(clan);
        int blockBreaks = db.getClanBlocksBroken(clan);
        int blockPlaced = db.getClanBlocksPlaced(clan);
        long additionalPoints = db.getClanAdditionalPoints(clan);

        int addKill = config.getInt("settings.levels.add-kill");
        int addMobKill = config.getInt("settings.levels.add-mob-kill");
        int addBreak = config.getInt("settings.levels.add-block-break");
        int addPlace = config.getInt("settings.levels.add-block-place");

        return (kills * addKill) +
                (mobKills * addMobKill) +
                (blockBreaks * addBreak) +
                (blockPlaced * addPlace) +
                (additionalPoints);
    }


    public List<String> getClansLevel() {
        List<String> clans = PowerClans.getInstance().getDatabaseManager().getClans();

        Map<String, Integer> clanKillsMap = new HashMap<>();
        for (String clan : clans) {
            clanKillsMap.put(clan, PowerClans.getInstance().getLevelManager().getClanLevel(clan));
        }

        clans.sort((clan1, clan2) -> Integer.compare(clanKillsMap.get(clan2), clanKillsMap.get(clan1)));

        return clans;
    }

    public void handlingClanChest(Inventory inventory, String clanName) {
        int clanLevel = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        int level1 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-1.chest-rows");
        int level5 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-5.chest-rows");
        int level10 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-10.chest-rows");
        int level15 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-15.chest-rows");
        int level20 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-20.chest-rows");
        int level25 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-25.chest-rows");

        int rowsToKeep = 0;
        if (clanLevel >= 25) {
            rowsToKeep = level25;
        } else if (clanLevel >= 20) {
            rowsToKeep = level20;
        } else if (clanLevel >= 15) {
            rowsToKeep = level15;
        } else if (clanLevel >= 10) {
            rowsToKeep = level10;
        } else if (clanLevel >= 5) {
            rowsToKeep = level5;
        } else {
            rowsToKeep = level1;
        }

        int rowSize = 9;

        ItemStack barrierItem = new ItemStack(Material.valueOf(
                PowerClans.getInstance().getConfig().getString("settings.chest.block-item-type", "BARRIER").toUpperCase()
        ));
        ItemMeta barrierMeta = barrierItem.getItemMeta();

        barrierMeta.setDisplayName(
                StringUtility.getMessage(PowerClans.getInstance().getConfig().getString("settings.chest.block-item")));
        barrierItem.setItemMeta(barrierMeta);

        for (int i = rowsToKeep * rowSize; i < inventory.getSize(); i++) {
            inventory.setItem(i, barrierItem);
        }

    }

    public int getAvailableChestSlots(String clanName) {
        int clanLevel = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        int level1 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-1.chest-rows");
        int level5 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-5.chest-rows");
        int level10 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-10.chest-rows");
        int level15 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-15.chest-rows");
        int level20 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-20.chest-rows");
        int level25 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-25.chest-rows");

        int rowsToKeep;
        if (clanLevel >= 25) {
            rowsToKeep = level25;
        } else if (clanLevel >= 20) {
            rowsToKeep = level20;
        } else if (clanLevel >= 15) {
            rowsToKeep = level15;
        } else if (clanLevel >= 10) {
            rowsToKeep = level10;
        } else if (clanLevel >= 5) {
            rowsToKeep = level5;
        } else {
            rowsToKeep = level1;
        }

        return rowsToKeep * 9;
    }

    public String getClanColor(String clanName) {
        int clanLevel = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

        String level1 = PowerClans.getInstance().getConfig()
                .getString("settings.levels.level-1.prefix-color");
        String level5 = PowerClans.getInstance().getConfig()
                .getString("settings.levels.level-5.prefix-color");
        String level10 = PowerClans.getInstance().getConfig()
                .getString("settings.levels.level-10.prefix-color");
        String level15 = PowerClans.getInstance().getConfig()
                .getString("settings.levels.level-15.prefix-color");
        String level20 = PowerClans.getInstance().getConfig()
                .getString("settings.levels.level-20.prefix-color");
        String level25 = PowerClans.getInstance().getConfig()
                .getString("settings.levels.level-25.prefix-color");

        String percent = "&7";
        if (clanLevel >= 25) {
            percent = level25;
        } else if (clanLevel >= 20) {
            percent = level20;
        } else if (clanLevel >= 15) {
            percent = level15;
        } else if (clanLevel >= 10) {
            percent = level10;
        } else if (clanLevel >= 5) {
            percent = level5;
        } else {
            percent = level1;
        }

        return percent;
    }

    public double getMultiplyingPercent(String clanName) {
        if (PowerClans.getInstance().getConfig().getBoolean("settings.bank.multiplying.enabled")) {
            int clanLevel = PowerClans.getInstance().getLevelManager().getClanLevel(clanName);

            double level1 = PowerClans.getInstance().getConfig()
                    .getDouble("settings.levels.level-1.multiplying-percent");
            double level5 = PowerClans.getInstance().getConfig()
                    .getDouble("settings.levels.level-5.multiplying-percent");
            double level10 = PowerClans.getInstance().getConfig()
                    .getDouble("settings.levels.level-10.multiplying-percent");
            double level15 = PowerClans.getInstance().getConfig()
                    .getDouble("settings.levels.level-15.multiplying-percent");
            double level20 = PowerClans.getInstance().getConfig()
                    .getDouble("settings.levels.level-20.multiplying-percent");
            double level25 = PowerClans.getInstance().getConfig()
                    .getDouble("settings.levels.level-25.multiplying-percent");

            double percent = 0;
            if (clanLevel >= 25) {
                percent = level25;
            } else if (clanLevel >= 20) {
                percent = level20;
            } else if (clanLevel >= 15) {
                percent = level15;
            } else if (clanLevel >= 10) {
                percent = level10;
            } else if (clanLevel >= 5) {
                percent = level5;
            } else {
                percent = level1;
            }

            return percent;
        }

        return 0;
    }

    public int getMaxBalance(int clanLevel) {
        int level1 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-1.max-balance");
        int level5 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-5.max-balance");
        int level10 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-10.max-balance");
        int level15 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-15.max-balance");
        int level20 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-20.max-balance");
        int level25 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-25.max-balance");

        if (clanLevel >= 25) {
            return level25;
        } else if (clanLevel >= 20) {
            return level20;
        } else if (clanLevel >= 15) {
            return level15;
        } else if (clanLevel >= 10) {
            return level10;
        } else if (clanLevel >= 5) {
            return level5;
        } else {
            return level1;
        }
    }

    public double getMultiplying(int clanLevel) {
        double level1 = PowerClans.getInstance().getConfig()
                .getDouble("settings.bank.levels.level-1.multiplying-percent");
        double level5 = PowerClans.getInstance().getConfig()
                .getDouble("settings.bank.levels.level-5.multiplying-percent");
        double level10 = PowerClans.getInstance().getConfig()
                .getDouble("settings.bank.levels.level-10.multiplying-percent");
        double level15 = PowerClans.getInstance().getConfig()
                .getDouble("settings.bank.levels.level-15.multiplying-percent");
        double level20 = PowerClans.getInstance().getConfig()
                .getDouble("settings.bank.levels.level-20.multiplying-percent");
        double level25 = PowerClans.getInstance().getConfig()
                .getDouble("settings.bank.levels.level-25.multiplying-percent");

        if (clanLevel >= 25) {
            return level25;
        } else if (clanLevel >= 20) {
            return level20;
        } else if (clanLevel >= 15) {
            return level15;
        } else if (clanLevel >= 10) {
            return level10;
        } else if (clanLevel >= 5) {
            return level5;
        } else {
            return level1;
        }
    }

    public List<String> getLevelRewards(String clanName) {
        int clanLevel = getClanLevel(clanName);
        FileConfiguration config = PowerClans.getInstance().getConfig();

        for (int i = 25; i >= 1; i -= 1) {
            if (clanLevel >= i && config.contains("settings.levels.level-" + i + ".rewards")) {
                return config.getStringList("settings.levels.level-" + i + ".rewards");
            }
        }

        return new ArrayList<>();
    }

    public int getMaxMembers(int clanLevel) {
        int level1 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-1.max-members");
        int level5 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-5.max-members");
        int level10 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-10.max-members");
        int level15 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-15.max-members");
        int level20 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-20.max-members");
        int level25 = PowerClans.getInstance().getConfig().getInt("settings.levels.level-25.max-members");

        if (clanLevel >= 25) {
            return level25;
        } else if (clanLevel >= 20) {
            return level20;
        } else if (clanLevel >= 15) {
            return level15;
        } else if (clanLevel >= 10) {
            return level10;
        } else if (clanLevel >= 5) {
            return level5;
        } else {
            return level1;
        }
    }

    public List<String> getAvailablePrefixColors() {
        FileConfiguration config = PowerClans.getInstance().getConfig();
        List<String> colors = new ArrayList<>();

        for (int i = 1; i <= 25; i++) {
            String path = "settings.levels.level-" + i + ".prefix-color";
            if (!config.contains(path)) continue;

            String color = config.getString(path);
            if (color != null && !colors.contains(color)) {
                colors.add(color);
            }
        }

        return colors;
    }
}
